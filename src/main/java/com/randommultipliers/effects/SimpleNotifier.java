package com.randommultipliers.effects;

import com.randommultipliers.config.ConfigManager;
import com.randommultipliers.multiplier.Multiplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Временные уведомления через action bar и чат (экранные уведомления с анимацией — этап 6). */
public final class SimpleNotifier {
	private SimpleNotifier() {
	}

	public static void send(ServerPlayer player, Multiplier multiplier, String effectName, String reward) {
		if (!ConfigManager.get().visualNotifications) {
			return;
		}
		String titleText = multiplier.isJackpot() ? "JACKPOT! 100x" : multiplier.value() + "x MULTIPLIER!";
		int color = multiplier.colorRgb();
		Component title = Component.literal(titleText).withStyle(style -> style.withColor(color).withBold(true));
		Component detail = Component.literal(effectName + " - " + reward).withStyle(style -> style.withColor(color));
		player.sendSystemMessage(title, true);
		player.sendSystemMessage(detail);
	}
}
