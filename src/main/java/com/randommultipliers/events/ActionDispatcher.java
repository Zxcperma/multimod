package com.randommultipliers.events;

import com.randommultipliers.RandomMultipliers;
import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.config.ModConfig;
import com.randommultipliers.multiplier.ActionType;
import com.randommultipliers.multiplier.Multiplier;
import com.randommultipliers.multiplier.MultiplierManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/** Единая точка броска множителя для действия игрока (только серверная сторона). */
public final class ActionDispatcher {
	private ActionDispatcher() {
	}

	public static Optional<Multiplier> roll(ServerPlayer player, ActionType action) {
		ModConfig config = ConfigManager.get();
		if (!config.enabled || player.isSpectator()) {
			return Optional.empty();
		}
		Optional<Multiplier> result = MultiplierManager.get().roll(action);
		if (result.isPresent() && config.debugLogging) {
			RandomMultipliers.LOGGER.info("[{}] {} -> {}x", player.getName().getString(), action.id(), result.get().value());
		}
		return result;
	}
}
