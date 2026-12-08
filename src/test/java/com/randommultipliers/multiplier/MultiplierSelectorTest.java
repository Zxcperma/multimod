package com.randommultipliers.multiplier;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MultiplierSelectorTest {
	private static Map<Multiplier, Double> defaultWeights(double scale) {
		Map<Multiplier, Double> map = new EnumMap<>(Multiplier.class);
		for (Multiplier m : Multiplier.values()) {
			map.put(m, m.defaultWeight() * scale);
		}
		return map;
	}

	private static void assertDistribution(MultiplierSelector selector, long seed) {
		final int n = 1_000_000;
		int[] counts = new int[Multiplier.values().length];
		Random rng = new Random(seed);
		for (int i = 0; i < n; i++) {
			counts[selector.pick(rng).orElseThrow().ordinal()]++;
		}
		for (Multiplier m : Multiplier.values()) {
			double expected = selector.probability(m);
			double observed = counts[m.ordinal()] / (double) n;
			double tolerance = 5.0 * Math.sqrt(expected * (1 - expected) / n); // 5 сигм
			assertEquals(expected, observed, tolerance, "Распределение для " + m.id());
		}
	}

	@Test
	void defaultDistributionMatchesWeights() {
		assertDistribution(new MultiplierSelector(defaultWeights(1.0)), 12345L);
	}

	@Test
	void weightsAreNormalized() {
		MultiplierSelector doubled = new MultiplierSelector(defaultWeights(2.0));
		MultiplierSelector normal = new MultiplierSelector(defaultWeights(1.0));
		for (Multiplier m : Multiplier.values()) {
			assertEquals(normal.probability(m), doubled.probability(m), 1e-12);
		}
		assertDistribution(doubled, 777L);
	}

	@Test
	void probabilitiesSumToOne() {
		MultiplierSelector selector = new MultiplierSelector(defaultWeights(3.7));
		double sum = 0;
		for (Multiplier m : Multiplier.values()) {
			sum += selector.probability(m);
		}
		assertEquals(1.0, sum, 1e-12);
	}

	@Test
	void zeroWeightNeverPicked() {
		Map<Multiplier, Double> weights = defaultWeights(1.0);
		weights.put(Multiplier.X100, 0.0);
		MultiplierSelector selector = new MultiplierSelector(weights);
		Random rng = new Random(1L);
		for (int i = 0; i < 200_000; i++) {
			assertNotEquals(Multiplier.X100, selector.pick(rng).orElseThrow());
		}
	}

	@Test
	void invalidWeightsAreIgnored() {
		Map<Multiplier, Double> weights = defaultWeights(1.0);
		weights.put(Multiplier.X2, Double.NaN);
		weights.put(Multiplier.X4, -5.0);
		weights.put(Multiplier.X5, Double.POSITIVE_INFINITY);
		MultiplierSelector selector = new MultiplierSelector(weights);
		assertEquals(0.0, selector.probability(Multiplier.X2));
		assertEquals(0.0, selector.probability(Multiplier.X4));
		assertEquals(0.0, selector.probability(Multiplier.X5));
		assertTrue(selector.pick(new Random(2L)).isPresent());
	}

	@Test
	void allZeroWeightsGiveEmpty() {
		Map<Multiplier, Double> weights = new EnumMap<>(Multiplier.class);
		for (Multiplier m : Multiplier.values()) {
			weights.put(m, 0.0);
		}
		MultiplierSelector selector = new MultiplierSelector(weights);
		assertEquals(Optional.empty(), selector.pick(new Random(3L)));
	}

	@Test
	void singleWeightAlwaysPicksThatMultiplier() {
		Map<Multiplier, Double> weights = new EnumMap<>(Multiplier.class);
		weights.put(Multiplier.X20, 1.0);
		MultiplierSelector selector = new MultiplierSelector(weights);
		Random rng = new Random(4L);
		for (int i = 0; i < 10_000; i++) {
			assertEquals(Multiplier.X20, selector.pick(rng).orElseThrow());
		}
	}
}
