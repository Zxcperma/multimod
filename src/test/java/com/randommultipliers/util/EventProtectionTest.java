package com.randommultipliers.util;

import com.randommultipliers.multiplier.ActionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EventProtectionTest {
	@BeforeEach
	void reset() {
		EventProtection.clear();
		EventProtection.exit();
	}

	@Test
	void reentrancyIsBlocked() {
		assertTrue(EventProtection.enter());
		assertFalse(EventProtection.enter());
		EventProtection.exit();
		assertTrue(EventProtection.enter());
		EventProtection.exit();
	}

	@Test
	void cooldownBlocksRepeatsOnSameTarget() {
		UUID p = UUID.randomUUID();
		assertTrue(EventProtection.tryAcquire(p, ActionType.CHEST_OPEN, 5L, 1000, 100));
		assertFalse(EventProtection.tryAcquire(p, ActionType.CHEST_OPEN, 5L, 1050, 100));
		assertTrue(EventProtection.tryAcquire(p, ActionType.CHEST_OPEN, 5L, 1100, 100));
	}

	@Test
	void differentTargetPlayerOrActionAreIndependent() {
		UUID p = UUID.randomUUID();
		assertTrue(EventProtection.tryAcquire(p, ActionType.CHEST_OPEN, 5L, 1000, 100));
		assertTrue(EventProtection.tryAcquire(p, ActionType.CHEST_OPEN, 6L, 1001, 100));
		assertTrue(EventProtection.tryAcquire(p, ActionType.BARREL_OPEN, 5L, 1001, 100));
		assertTrue(EventProtection.tryAcquire(UUID.randomUUID(), ActionType.CHEST_OPEN, 5L, 1001, 100));
	}

	@Test
	void zeroCooldownAlwaysAllows() {
		UUID p = UUID.randomUUID();
		for (int i = 0; i < 5; i++) {
			assertTrue(EventProtection.tryAcquire(p, ActionType.MOB_INTERACT, 1L, 500, 0));
		}
	}
}
