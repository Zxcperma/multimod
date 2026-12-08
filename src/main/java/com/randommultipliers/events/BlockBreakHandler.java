package com.randommultipliers.events;

import com.randommultipliers.effects.SimpleNotifier;
import com.randommultipliers.effects.resources.ResourceEffects;
import com.randommultipliers.multiplier.ActionType;
import com.randommultipliers.multiplier.Multiplier;
import com.randommultipliers.util.EventProtection;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/** Ломание блоков игроком: руды, листва, урожай, тростник, грибы и обычные блоки. */
public final class BlockBreakHandler {
	private BlockBreakHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register(BlockBreakHandler::onBlockBroken);
	}

	static ActionType classify(BlockState state) {
		if (state.is(BlockTags.LEAVES)) {
			return ActionType.LEAVES_BREAK;
		}
		if (state.is(ConventionalBlockTags.ORES)) {
			return ActionType.ORE_MINE;
		}
		if (state.is(BlockTags.CROPS)) {
			return ActionType.CROP_HARVEST;
		}
		if (state.is(Blocks.SUGAR_CANE)) {
			return ActionType.SUGAR_CANE_HARVEST;
		}
		if (state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM)) {
			return ActionType.MUSHROOM_HARVEST;
		}
		if (state.is(Blocks.SWEET_BERRY_BUSH)) {
			return ActionType.BERRY_HARVEST;
		}
		return ActionType.BLOCK_BREAK;
	}

	private static String effectName(BlockState state, ActionType action) {
		if (state.is(ConventionalBlockTags.DIAMOND_ORES)) {
			return "DIAMOND BONUS";
		}
		if (state.is(ConventionalBlockTags.EMERALD_ORES)) {
			return "EMERALD BONUS";
		}
		if (state.is(BlockTags.GOLD_ORES)) {
			return "GOLD BONUS";
		}
		if (state.is(BlockTags.IRON_ORES)) {
			return "IRON BONUS";
		}
		return switch (action) {
			case ORE_MINE -> "ORE BONUS";
			case CROP_HARVEST, SUGAR_CANE_HARVEST, BERRY_HARVEST, MUSHROOM_HARVEST -> "HARVEST BONUS";
			case LEAVES_BREAK -> "LEAF BONUS";
			default -> "RESOURCE BONUS";
		};
	}

	private static void onBlockBroken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return;
		}
		if (!EventProtection.enter()) {
			return;
		}
		try {
			ActionType action = classify(state);
			Optional<Multiplier> multiplier = ActionDispatcher.roll(serverPlayer, action);
			if (multiplier.isEmpty()) {
				return;
			}
			int extra = ResourceEffects.multiplyBlockDrops(serverLevel, serverPlayer, pos, state, blockEntity, multiplier.get());
			if (extra > 0) {
				SimpleNotifier.send(serverPlayer, multiplier.get(), effectName(state, action), "+" + extra + " items");
			}
		} finally {
			EventProtection.exit();
		}
	}
}
