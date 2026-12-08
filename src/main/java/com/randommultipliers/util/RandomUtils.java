package com.randommultipliers.util;

import java.util.random.RandomGenerator;

public final class RandomUtils {
	private RandomUtils() {
	}

	/** Приводит вероятность к диапазону [0, 1]; NaN считается нулём. */
	public static double clampProbability(double p) {
		if (Double.isNaN(p)) {
			return 0.0;
		}
		return Math.max(0.0, Math.min(1.0, p));
	}

	/** true с вероятностью p. При p <= 0 всегда false, при p >= 1 всегда true. */
	public static boolean chance(RandomGenerator rng, double p) {
		double clamped = clampProbability(p);
		if (clamped <= 0.0) {
			return false;
		}
		if (clamped >= 1.0) {
			return true;
		}
		return rng.nextDouble() < clamped;
	}
}
