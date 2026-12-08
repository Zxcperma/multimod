package com.randommultipliers.util;

import com.randommultipliers.multiplier.ActionType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Защита от повторного срабатывания: рекурсия событий и спам одним и тем же действием. */
public final class EventProtection {
	private static final ThreadLocal<Boolean> PROCESSING = ThreadLocal.withInitial(() -> Boolean.FALSE);
	private static final Map<Key, Long> LAST_TRIGGER = new HashMap<>();
	private static final int PRUNE_THRESHOLD = 2048;

	private record Key(UUID player, ActionType action, long target) {
	}

	private EventProtection() {
	}

	/** Входит в обработку события. false — мы уже внутри обработки (рекурсия), событие нужно пропустить. */
	public static boolean enter() {
		if (PROCESSING.get()) {
			return false;
		}
		PROCESSING.set(Boolean.TRUE);
		return true;
	}

	public static void exit() {
		PROCESSING.set(Boolean.FALSE);
	}

	/**
	 * true — бросок разрешён и время запомнено; false — то же действие над той же целью было менее cooldownTicks назад.
	 * target — позиция блока (BlockPos.asLong()) или id сущности.
	 */
	public static synchronized boolean tryAcquire(UUID player, ActionType action, long target, long nowTick, int cooldownTicks) {
		Key key = new Key(player, action, target);
		Long last = LAST_TRIGGER.get(key);
		if (last != null && nowTick >= last && nowTick - last < cooldownTicks) {
			return false;
		}
		if (LAST_TRIGGER.size() >= PRUNE_THRESHOLD) {
			LAST_TRIGGER.entrySet().removeIf(e -> nowTick < e.getValue() || nowTick - e.getValue() >= cooldownTicks);
		}
		LAST_TRIGGER.put(key, nowTick);
		return true;
	}

	public static synchronized void clear() {
		LAST_TRIGGER.clear();
	}
}
