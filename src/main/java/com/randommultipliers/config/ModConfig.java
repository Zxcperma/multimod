package com.randommultipliers.config;

import com.randommultipliers.multiplier.ActionType;
import com.randommultipliers.multiplier.Multiplier;
import com.randommultipliers.util.RandomUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Настройки мода (файл config/randommultipliers.json). Все значения имеют разумные значения по умолчанию;
 * отсутствующие в файле поля сохраняют значения по умолчанию, некорректные исправляются в {@link #validate()}.
 */
public class ModConfig {
	/** Главный выключатель мода. */
	public boolean enabled = true;

	/** Общий множитель шанса: итоговый шанс события = globalActivationChance * шанс действия (0..1). */
	public double globalActivationChance = 1.0;

	/** Относительные веса множителей ("x2".."x100"); при выборе нормализуются, сумма не обязана быть 100. */
	public Map<String, Double> multiplierWeights = new LinkedHashMap<>();

	/** Шанс активации для каждого действия (0..1), ключи — {@link ActionType#id()}. */
	public Map<String, Double> actionChances = new LinkedHashMap<>();

	/** Включение/отключение отдельных типов действий. */
	public Map<String, Boolean> actionEnabled = new LinkedHashMap<>();

	/** Максимум дополнительных предметов за одно событие (защита от лагов и переполнения). */
	public int maxExtraItems = 512;

	/** Шанс выпадения Ока Эндера при ломании листвы (0..1). */
	public double enderEyeLeafChance = 0.003;

	/** Писать срабатывания множителей в лог сервера. */
	public boolean debugLogging = true;

	/** Защита от спама: повторное использование того же блока/моба тем же игроком не даёт нового броска столько тиков. */
	public int useActionCooldownTicks = 100;

	public boolean structureEventsEnabled = true;
	public boolean mobEventsEnabled = true;
	public boolean jackpotEnabled = true;
	public boolean visualNotifications = true;
	public boolean soundNotifications = true;

	/** Если список не пуст — разрешены только перечисленные эффекты (по id). */
	public List<String> allowedEffects = new ArrayList<>();

	/** Запрещённые эффекты (по id); запрет сильнее разрешения. */
	public List<String> blockedEffects = new ArrayList<>();

	public static ModConfig defaults() {
		ModConfig config = new ModConfig();
		config.validate();
		return config;
	}

	/** Заполняет пропущенные значения и исправляет некорректные (NaN, отрицательные, вне диапазона). */
	public void validate() {
		globalActivationChance = RandomUtils.clampProbability(globalActivationChance);
		enderEyeLeafChance = RandomUtils.clampProbability(enderEyeLeafChance);
		if (maxExtraItems < 1) {
			maxExtraItems = 1;
		}
		if (useActionCooldownTicks < 0) {
			useActionCooldownTicks = 0;
		}

		if (multiplierWeights == null) {
			multiplierWeights = new LinkedHashMap<>();
		}
		for (Multiplier m : Multiplier.values()) {
			Double w = multiplierWeights.get(m.id());
			if (w == null || w.isNaN() || w.isInfinite() || w < 0) {
				multiplierWeights.put(m.id(), m.defaultWeight());
			}
		}

		if (actionChances == null) {
			actionChances = new LinkedHashMap<>();
		}
		if (actionEnabled == null) {
			actionEnabled = new LinkedHashMap<>();
		}
		for (ActionType a : ActionType.values()) {
			Double c = actionChances.get(a.id());
			actionChances.put(a.id(), c == null ? a.defaultChance() : RandomUtils.clampProbability(c));
			actionEnabled.putIfAbsent(a.id(), Boolean.TRUE);
		}

		if (allowedEffects == null) {
			allowedEffects = new ArrayList<>();
		}
		if (blockedEffects == null) {
			blockedEffects = new ArrayList<>();
		}
	}

	public double weightOf(Multiplier m) {
		Double w = multiplierWeights.get(m.id());
		return w == null ? m.defaultWeight() : w;
	}

	public double actionChance(ActionType a) {
		Double c = actionChances.get(a.id());
		return c == null ? a.defaultChance() : c;
	}

	public boolean isActionEnabled(ActionType a) {
		Boolean e = actionEnabled.get(a.id());
		return e == null || e;
	}
}
