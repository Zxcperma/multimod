package com.randommultipliers.events;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.multiplier.ActionType;
import com.randommultipliers.util.EventProtection;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;

/** Взаимодействие с мобами: стрижка овец и прочие взаимодействия. Эффекты — этап 4. */
public final class UseEntityHandler {
	private UseEntityHandler() {
	}

	public static void register() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (hand != InteractionHand.MAIN_HAND || player.isSpectator()
					|| !(level instanceof ServerLevel) || !(player instanceof ServerPlayer serverPlayer)
					|| !(entity instanceof Mob)) {
				return InteractionResult.PASS;
			}
			ActionType action = ("minecraft:sheep".equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString())
					&& player.getItemInHand(hand).is(Items.SHEARS))
					? ActionType.SHEEP_SHEAR
					: ActionType.MOB_INTERACT;
			if (!EventProtection.tryAcquire(serverPlayer.getUUID(), action, entity.getId(), level.getGameTime(),
					ConfigManager.get().useActionCooldownTicks)) {
				return InteractionResult.PASS;
			}
			ActionDispatcher.roll(serverPlayer, action);
			return InteractionResult.PASS;
		});
	}
}
