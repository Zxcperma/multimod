package com.randommultipliers.events;

import com.randommultipliers.multiplier.ActionType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** Убийство мобов игроком. Эффекты (дроп, опыт, изменение мобов) — этап 4. */
public final class EntityKillHandler {
	private EntityKillHandler() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			Entity attacker = damageSource.getEntity();
			if (attacker instanceof ServerPlayer player && entity instanceof Mob) {
				ActionDispatcher.roll(player, ActionType.MOB_KILL);
			}
		});
	}
}
