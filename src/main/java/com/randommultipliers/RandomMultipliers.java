package com.randommultipliers;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.events.BlockBreakHandler;
import com.randommultipliers.events.EntityKillHandler;
import com.randommultipliers.events.UseBlockHandler;
import com.randommultipliers.events.UseEntityHandler;
import com.randommultipliers.multiplier.Multiplier;
import com.randommultipliers.multiplier.MultiplierManager;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class RandomMultipliers implements ModInitializer {
	public static final String MOD_ID = "randommultipliers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ConfigManager.load();
		MultiplierManager.reload();

		BlockBreakHandler.register();
		UseBlockHandler.register();
		UseEntityHandler.register();
		EntityKillHandler.register();

		StringBuilder sb = new StringBuilder();
		for (Multiplier m : Multiplier.values()) {
			double p = MultiplierManager.get().selector().probability(m) * 100.0;
			sb.append(String.format(Locale.ROOT, "%s=%.2f%% ", m.id(), p));
		}
		LOGGER.info("Random Multipliers загружен. Нормализованные вероятности множителей: {}", sb.toString().trim());
	}
}
