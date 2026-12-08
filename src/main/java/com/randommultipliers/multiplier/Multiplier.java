package com.randommultipliers.multiplier;

import java.util.Locale;
import java.util.Optional;

/** Семь множителей мода: значение, редкость, цвет уведомления (RGB) и вес по умолчанию. */
public enum Multiplier {
	X2(2, MultiplierRarity.COMMON, 0xFFFFFF, 35.0),     // белый
	X4(4, MultiplierRarity.UNCOMMON, 0x55FF55, 25.0),   // зелёный
	X5(5, MultiplierRarity.UNCOMMON, 0x55FFFF, 18.0),   // голубой
	X10(10, MultiplierRarity.RARE, 0x5555FF, 12.0),     // синий
	X20(20, MultiplierRarity.VERY_RARE, 0xAA00FF, 6.0), // фиолетовый
	X50(50, MultiplierRarity.EPIC, 0xFFAA00, 3.0),      // оранжевый
	X100(100, MultiplierRarity.LEGENDARY, 0xFFD700, 1.0); // золотой

	private final int value;
	private final MultiplierRarity rarity;
	private final int colorRgb;
	private final double defaultWeight;

	Multiplier(int value, MultiplierRarity rarity, int colorRgb, double defaultWeight) {
		this.value = value;
		this.rarity = rarity;
		this.colorRgb = colorRgb;
		this.defaultWeight = defaultWeight;
	}

	public int value() {
		return value;
	}

	public MultiplierRarity rarity() {
		return rarity;
	}

	public int colorRgb() {
		return colorRgb;
	}

	/** Относительный вес (не обязательно сумма 100: при выборе веса нормализуются). */
	public double defaultWeight() {
		return defaultWeight;
	}

	public boolean isJackpot() {
		return this == X100;
	}

	/** Ключ в конфигурации: "x2", "x4", … */
	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Optional<Multiplier> fromId(String id) {
		if (id == null) {
			return Optional.empty();
		}
		String normalized = id.trim().toLowerCase(Locale.ROOT);
		for (Multiplier m : values()) {
			if (m.id().equals(normalized)) {
				return Optional.of(m);
			}
		}
		return Optional.empty();
	}
}
