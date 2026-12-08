package com.randommultipliers.multiplier;

import java.util.Locale;

/** Игровые действия, на которые может сработать множитель, и их шанс активации по умолчанию (0..1). */
public enum ActionType {
	// Мир
	BLOCK_BREAK(0.02),
	BLOCK_PLACE(0.01),
	LEAVES_BREAK(0.02),
	ORE_MINE(0.08),
	CHEST_OPEN(0.05),
	BARREL_OPEN(0.05),
	FURNACE_USE(0.05),
	DOOR_INTERACT(0.005),
	// Животные и мобы
	MOB_KILL(0.06),
	ANIMAL_BREED(0.10),
	ANIMAL_TAME(0.15),
	SHEEP_SHEAR(0.10),
	MOB_INTERACT(0.005),
	// Сельское хозяйство
	CROP_PLANT(0.01),
	CROP_HARVEST(0.04),
	SUGAR_CANE_HARVEST(0.04),
	BERRY_HARVEST(0.05),
	MUSHROOM_HARVEST(0.05),
	// Прочее
	FISHING(0.10),
	ITEM_CRAFT(0.03),
	ITEM_PICKUP(0.005),
	ITEM_USE(0.01);

	private final double defaultChance;

	ActionType(double defaultChance) {
		this.defaultChance = defaultChance;
	}

	public double defaultChance() {
		return defaultChance;
	}

	/** Ключ в конфигурации: "block_break", "ore_mine", … */
	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}
}
