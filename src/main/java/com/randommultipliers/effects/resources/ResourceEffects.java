package com.randommultipliers.effects.resources;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.multiplier.Multiplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Эффекты категории «Увеличение ресурсов». */
public final class ResourceEffects {
	private ResourceEffects() {
	}

	/**
	 * Умножает дроп сломанного блока: делает (множитель - 1) дополнительных бросков таблицы добычи с тем же инструментом.
	 * Fortune и Silk Touch учитываются в каждом броске отдельно и не накладываются повторно на уже выпавшее.
	 * Не работает в творческом режиме и если инструмент не подходит для добычи (как и ванильный дроп).
	 *
	 * @return сколько предметов добавлено (не больше maxExtraItems из конфига)
	 */
	public static int multiplyBlockDrops(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
			BlockEntity blockEntity, Multiplier multiplier) {
		if (player.isCreative() || !player.hasCorrectToolForDrops(state)) {
			return 0;
		}
		ItemStack tool = player.getMainHandItem();
		int cap = ConfigManager.get().maxExtraItems;
		int spawned = 0;

		for (int roll = 1; roll < multiplier.value() && spawned < cap; roll++) {
			for (ItemStack drop : Block.getDrops(state, level, pos, blockEntity, player, tool)) {
				if (drop.isEmpty()) {
					continue;
				}
				int remaining = cap - spawned;
				if (remaining <= 0) {
					break;
				}
				ItemStack extra = drop.copy();
				if (extra.getCount() > remaining) {
					extra.setCount(remaining);
				}
				spawned += extra.getCount();
				Block.popResource(level, pos, extra);
			}
		}
		return spawned;
	}
}
