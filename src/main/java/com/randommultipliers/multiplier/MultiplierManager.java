package com.randommultipliers.multiplier;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.config.ModConfig;
import com.randommultipliers.util.RandomUtils;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Решает, сработает ли множитель на действие игрока, и какой именно.
 * Шаги: мод включён -> тип действия включён -> бросок шанса (глобальный * шанс действия) -> взвешенный выбор множителя.
 */
public final class MultiplierManager {
	private static volatile MultiplierManager instance;

	private final ModConfig config;
	private final MultiplierSelector selector;

	public MultiplierManager(ModConfig config) {
		this.config = config;
		this.selector = MultiplierSelector.fromConfig(config);
	}

	public static MultiplierManager get() {
		MultiplierManager current = instance;
		if (current == null) {
			reload();
			current = instance;
		}
		return current;
	}

	/** Пересоздаёт менеджер из текущего конфига (вызывать после ConfigManager.load()). */
	public static synchronized void reload() {
		instance = new MultiplierManager(ConfigManager.get());
	}

	public MultiplierSelector selector() {
		return selector;
	}

	/** Итоговая вероятность активации для действия (0..1). */
	public double activationChance(ActionType action) {
		if (!config.enabled || !config.isActionEnabled(action)) {
			return 0.0;
		}
		return RandomUtils.clampProbability(
				RandomUtils.clampProbability(config.globalActivationChance) * RandomUtils.clampProbability(config.actionChance(action)));
	}

	public Optional<Multiplier> roll(ActionType action) {
		return roll(action, ThreadLocalRandom.current());
	}

	public Optional<Multiplier> roll(ActionType action, RandomGenerator rng) {
		if (!RandomUtils.chance(rng, activationChance(action))) {
			return Optional.empty();
		}
		return selector.pick(rng);
	}
}
