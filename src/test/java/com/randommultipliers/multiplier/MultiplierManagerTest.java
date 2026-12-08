package com.randommultipliers.multiplier;

import com.randommultipliers.config.ModConfig;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MultiplierManagerTest {
	@Test
	void disabledModNeverActivates() {
		ModConfig config = ModConfig.defaults();
		config.enabled = false;
		config.globalActivationChance = 1.0;
		config.actionChances.put(ActionType.BLOCK_BREAK.id(), 1.0);
		MultiplierManager manager = new MultiplierManager(config);
		Random rng = new Random(1L);
		for (int i = 0; i < 1000; i++) {
			assertTrue(manager.roll(ActionType.BLOCK_BREAK, rng).isEmpty());
		}
	}

	@Test
	void disabledActionNeverActivates() {
		ModConfig config = ModConfig.defaults();
		config.actionChances.put(ActionType.MOB_KILL.id(), 1.0);
		config.actionEnabled.put(ActionType.MOB_KILL.id(), false);
		MultiplierManager manager = new MultiplierManager(config);
		assertEquals(0.0, manager.activationChance(ActionType.MOB_KILL));
		assertTrue(manager.roll(ActionType.MOB_KILL, new Random(2L)).isEmpty());
	}

	@Test
	void zeroAndFullChance() {
		ModConfig config = ModConfig.defaults();
		config.actionChances.put(ActionType.FISHING.id(), 0.0);
		config.actionChances.put(ActionType.ORE_MINE.id(), 1.0);
		MultiplierManager manager = new MultiplierManager(config);
		Random rng = new Random(3L);
		for (int i = 0; i < 1000; i++) {
			assertTrue(manager.roll(ActionType.FISHING, rng).isEmpty());
			assertTrue(manager.roll(ActionType.ORE_MINE, rng).isPresent());
		}
	}

	@Test
	void activationChanceIsGlobalTimesAction() {
		ModConfig config = ModConfig.defaults();
		config.globalActivationChance = 0.5;
		config.actionChances.put(ActionType.CROP_HARVEST.id(), 0.2);
		MultiplierManager manager = new MultiplierManager(config);
		assertEquals(0.1, manager.activationChance(ActionType.CROP_HARVEST), 1e-12);
	}

	@Test
	void observedActivationRateMatchesConfig() {
		ModConfig config = ModConfig.defaults();
		config.actionChances.put(ActionType.BLOCK_BREAK.id(), 0.25);
		MultiplierManager manager = new MultiplierManager(config);
		final int n = 400_000;
		int hits = 0;
		Random rng = new Random(99L);
		for (int i = 0; i < n; i++) {
			if (manager.roll(ActionType.BLOCK_BREAK, rng).isPresent()) {
				hits++;
			}
		}
		double tolerance = 5.0 * Math.sqrt(0.25 * 0.75 / n);
		assertEquals(0.25, hits / (double) n, tolerance);
	}

	@Test
	void validateFixesBrokenConfig() {
		ModConfig config = new ModConfig();
		config.globalActivationChance = 7.0;
		config.maxExtraItems = -3;
		config.multiplierWeights.put("x2", -1.0);
		config.actionChances.put("block_break", Double.NaN);
		config.validate();
		assertEquals(1.0, config.globalActivationChance);
		assertEquals(1, config.maxExtraItems);
		assertEquals(Multiplier.X2.defaultWeight(), config.weightOf(Multiplier.X2));
		assertEquals(0.0, config.actionChance(ActionType.BLOCK_BREAK));
		for (ActionType a : ActionType.values()) {
			assertTrue(config.actionChances.containsKey(a.id()));
			assertTrue(config.isActionEnabled(a));
		}
	}
}
