package com.randommultipliers.client;

import com.randommultipliers.RandomMultipliers;
import net.fabricmc.api.ClientModInitializer;

public class ClientInitializer implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		RandomMultipliers.LOGGER.info("Random Multipliers: клиентская часть загружена");
	}
}
