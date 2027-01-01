package com.avicario.simplerautotorch.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AutoTorchConfig {
	public static final int MIN_LIGHT = 1;
	public static final int MAX_LIGHT = 15;
	public static final int DEFAULT_LIGHT = 7;

	private static final Logger LOGGER = LoggerFactory.getLogger(SimplerAutoTorchClient.MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
		.getConfigDir()
		.resolve(SimplerAutoTorchClient.MOD_ID + ".json");

	public boolean enabled = true;
	public boolean allowOffHand = true;
	public boolean allowMainHand = false;
	public PlacementMode placementMode = PlacementMode.FLOOR;
	public boolean blockLightOnly = false;
	public int lightThreshold = DEFAULT_LIGHT;

	public enum PlacementMode {
		FLOOR("option.simplerautotorch.placement_mode.floor"),
		WALL("option.simplerautotorch.placement_mode.wall"),
		BOTH("option.simplerautotorch.placement_mode.both");

		private final String translationKey;

		PlacementMode(String translationKey) {
			this.translationKey = translationKey;
		}

		public Component label() {
			return Component.translatable(this.translationKey);
		}

		public boolean allowsFloor() {
			return this == FLOOR || this == BOTH;
		}

		public boolean allowsWall() {
			return this == WALL || this == BOTH;
		}
	}

	public static AutoTorchConfig load() {
		if (!Files.exists(CONFIG_PATH)) {
			AutoTorchConfig config = new AutoTorchConfig();
			config.save();
			return config;
		}

		try {
			String json = Files.readString(CONFIG_PATH);
			AutoTorchConfig config = GSON.fromJson(json, AutoTorchConfig.class);
			if (config == null) {
				return new AutoTorchConfig();
			}
			config.normalize();
			return config;
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Failed to load config from {}, using defaults.", CONFIG_PATH, e);
			return new AutoTorchConfig();
		}
	}

	public void save() {
		normalize();
		try {
			Path parent = CONFIG_PATH.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Files.writeString(CONFIG_PATH, GSON.toJson(this));
		} catch (IOException e) {
			LOGGER.error("Failed to save config to {}.", CONFIG_PATH, e);
		}
	}

	private void normalize() {
		this.lightThreshold = Math.clamp(this.lightThreshold, MIN_LIGHT, MAX_LIGHT);
		if (this.placementMode == null) {
			this.placementMode = PlacementMode.FLOOR;
		}
	}
}
