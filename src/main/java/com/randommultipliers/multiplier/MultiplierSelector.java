package com.randommultipliers.multiplier;

import com.randommultipliers.config.ModConfig;

import java.util.Map;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** Взвешенный выбор множителя. Веса нормализуются по их сумме; нулевые и некорректные веса исключают множитель. */
public final class MultiplierSelector {
	private final Multiplier[] values = Multiplier.values();
	private final double[] weights = new double[values.length];
	private final double[] cumulative = new double[values.length];
	private final double total;

	public MultiplierSelector(Map<Multiplier, Double> weightMap) {
		double sum = 0.0;
		for (int i = 0; i < values.length; i++) {
			Double w = weightMap.get(values[i]);
			double weight = (w == null || w.isNaN() || w.isInfinite() || w < 0) ? 0.0 : w;
			weights[i] = weight;
			sum += weight;
			cumulative[i] = sum;
		}
		this.total = sum;
	}

	public static MultiplierSelector fromConfig(ModConfig config) {
		Map<Multiplier, Double> map = new java.util.EnumMap<>(Multiplier.class);
		for (Multiplier m : Multiplier.values()) {
			map.put(m, config.weightOf(m));
		}
		return new MultiplierSelector(map);
	}

	/** Пусто, если все веса равны нулю. */
	public Optional<Multiplier> pick(RandomGenerator rng) {
		if (total <= 0.0) {
			return Optional.empty();
		}
		double r = rng.nextDouble() * total;
		for (int i = 0; i < values.length; i++) {
			if (weights[i] > 0.0 && r < cumulative[i]) {
				return Optional.of(values[i]);
			}
		}
		// Защита от ошибок округления: последний множитель с положительным весом.
		for (int i = values.length - 1; i >= 0; i--) {
			if (weights[i] > 0.0) {
				return Optional.of(values[i]);
			}
		}
		return Optional.empty();
	}

	/** Нормализованная вероятность множителя (0..1). */
	public double probability(Multiplier m) {
		return total <= 0.0 ? 0.0 : weights[m.ordinal()] / total;
	}
}
