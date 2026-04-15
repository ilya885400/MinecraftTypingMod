package ilya.pest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

public class CommandHandler {

    public static void execute(String input, Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;

        String[] parts = input.split(" ", 2);
        String cmd = parts[0];

        switch (cmd) {
            case "inventory" -> client.execute(() ->
                    client.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(player))
            );
            case "jump" -> client.execute(player::jumpFromGround);
            case "attack" -> client.execute(() -> {
                if (client.crosshairPickEntity != null) {
                    client.gameMode.attack(player, client.crosshairPickEntity);
                    player.swing(InteractionHand.MAIN_HAND);
                }
            });
            case "use" -> client.execute(() ->
                    client.gameMode.useItem(player, InteractionHand.MAIN_HAND)
            );
            case "say" -> {
                if (parts.length > 1) {
                    String msg = parts[1];
                    client.execute(() -> player.connection.sendChat(msg));
                }
            }
            default -> client.execute(() ->
                    player.sendSystemMessage(
                            net.minecraft.network.chat.Component.literal("Unknown command: " + cmd)
                    )
            );
        }
    }
}