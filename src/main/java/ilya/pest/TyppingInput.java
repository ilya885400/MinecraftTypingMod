package ilya.pest;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TyppingInput implements ModInitializer {
	public static final String MOD_ID = "typpinginput";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private Vec3 targetPos = null;
	private ServerPlayer movingPlayer = null;

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(
					LiteralArgumentBuilder.<CommandSourceStack>literal("movefront")
							.executes(this::movePlayerForward)
			);
			dispatcher.register(
					LiteralArgumentBuilder.<CommandSourceStack>literal("facenorth")
							.executes(ctx -> faceDirection(ctx, 180f))
			);
			dispatcher.register(
					LiteralArgumentBuilder.<CommandSourceStack>literal("facesouth")
							.executes(ctx -> faceDirection(ctx, 0f))
			);
			dispatcher.register(
					LiteralArgumentBuilder.<CommandSourceStack>literal("facewest")
							.executes(ctx -> faceDirection(ctx, 90f))
			);
			dispatcher.register(
					LiteralArgumentBuilder.<CommandSourceStack>literal("faceeast")
							.executes(ctx -> faceDirection(ctx, -90f))
			);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (movingPlayer == null || targetPos == null) return;

			Vec3 current = movingPlayer.position();
			Vec3 delta = targetPos.subtract(current);

			if (delta.horizontalDistance() < 0.1) {
				movingPlayer.setPos(targetPos.x, current.y, targetPos.z);
				movingPlayer.setDeltaMovement(0, movingPlayer.getDeltaMovement().y, 0);
				movingPlayer.hurtMarked = true;
				movingPlayer = null;
				targetPos = null;
				return;
			}

			movingPlayer.setDeltaMovement(delta.x * 0.5, movingPlayer.getDeltaMovement().y, delta.z * 0.5);
			movingPlayer.hurtMarked = true;
		});
	}

	private int faceDirection(CommandContext<CommandSourceStack> context, float yaw) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			source.sendFailure(Component.literal("Только для игроков!"));
			return 0;
		}
		player.forceSetRotation(yaw, false, 0f, false);
		return 1;
	}


	private int movePlayerForward(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			source.sendFailure(Component.literal("Только для игроков!"));
			return 0;
		}
		moveForwardOneBlock(player);
		return 1;
	}

	private void moveForwardOneBlock(ServerPlayer player) {
		Vec3 startPos = player.position();
		BlockPos targetBlock = player.blockPosition().relative(player.getDirection());
		Vec3 target = Vec3.atCenterOf(targetBlock).with(Direction.Axis.Y, startPos.y);
		Vec3 delta = target.subtract(startPos);
		player.setDeltaMovement(delta.x * 0.5, player.getDeltaMovement().y, delta.z * 0.5);
		player.hurtMarked = true;
	}
}