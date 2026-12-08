package com.randommultipliers.events;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.multiplier.ActionType;
import com.randommultipliers.util.EventProtection;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Использование блоков: сундуки, бочки, печи, двери и люки.
 * На этом этапе событие только определяется и логируется; эффекты для этих действий добавляются на этапе 4.
 */
public final class UseBlockHandler {
	private UseBlockHandler() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (hand != InteractionHand.MAIN_HAND || player.isSpectator()
					|| !(level instanceof ServerLevel) || !(player instanceof ServerPlayer serverPlayer)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hitResult.getBlockPos();
			ActionType action = classify(level.getBlockState(pos));
			if (action == null) {
				return InteractionResult.PASS;
			}
			if (!EventProtection.tryAcquire(serverPlayer.getUUID(), action, pos.asLong(), level.getGameTime(),
					ConfigManager.get().useActionCooldownTicks)) {
				return InteractionResult.PASS;
			}
			ActionDispatcher.roll(serverPlayer, action);
			return InteractionResult.PASS;
		});
	}

	static ActionType classify(BlockState state) {
		if (state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)) {
			return ActionType.CHEST_OPEN;
		}
		if (state.is(Blocks.BARREL)) {
			return ActionType.BARREL_OPEN;
		}
		if (state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)) {
			return ActionType.FURNACE_USE;
		}
		if (state.is(BlockTags.DOORS) || state.is(BlockTags.TRAPDOORS)) {
			return ActionType.DOOR_INTERACT;
		}
		return null;
	}
}
