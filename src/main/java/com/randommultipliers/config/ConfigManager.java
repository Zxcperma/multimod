package com.randommultipliers.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.randommultipliers.RandomMultipliers;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Загрузка и сохранение config/randommultipliers.json. */
public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile ModConfig config = ModConfig.defaults();

	private ConfigManager() {
	}

	public static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve("randommultipliers.json");
	}

	public static ModConfig get() {
		return config;
	}

	/**
	 * Читает конфиг с диска. Если файла нет — создаёт его со значениями по умолчанию.
	 * Если файл повреждён — переименовывает его в .broken (данные пользователя не теряются) и использует значения по умолчанию.
	 */
	public static synchronized void load() {
		Path path = configPath();
		ModConfig loaded = null;

		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				loaded = GSON.fromJson(reader, ModConfig.class);
			} catch (IOException | JsonParseException e) {
				RandomMultipliers.LOGGER.error("Не удалось прочитать {}: {}. Используются значения по умолчанию.", path, e.getMessage());
				backupBrokenFile(path);
			}
		}

		if (loaded == null) {
			loaded = ModConfig.defaults();
		}
		loaded.validate();
		config = loaded;
		save();
	}

	public static synchronized void save() {
		Path path = configPath();
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
		} catch (IOException e) {
			RandomMultipliers.LOGGER.error("Не удалось сохранить {}: {}", path, e.getMessage());
		}
	}

	private static void backupBrokenFile(Path path) {
		try {
			Files.move(path, path.resolveSibling(path.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			RandomMultipliers.LOGGER.error("Не удалось переименовать повреждённый конфиг: {}", e.getMessage());
		}
	}
}
