package com.randommultipliers.multiplier;

/** Редкость множителя. Влияет на визуальную интенсивность уведомлений и набор допустимых эффектов. */
public enum MultiplierRarity {
	COMMON("Обычный", 0),
	UNCOMMON("Необычный", 1),
	RARE("Редкий", 2),
	VERY_RARE("Очень редкий", 3),
	EPIC("Эпический", 4),
	LEGENDARY("Легендарный", 5);

	private final String displayName;
	private final int tier;

	MultiplierRarity(String displayName, int tier) {
		this.displayName = displayName;
		this.tier = tier;
	}

	public String displayName() {
		return displayName;
	}

	/** 0 (обычный) … 5 (легендарный). */
	public int tier() {
		return tier;
	}
}
