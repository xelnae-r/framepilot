package dev.framepilot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Stored in config/framepilot.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("framepilot.json");

	public boolean enabled = true;
	/** Lower the limits below while the game runs slower than targetFps. */
	public boolean adaptive = true;
	public int targetFps = 60;
	/** Lowest factor the adaptive mode may apply to the limits. */
	public double minQuality = 0.35;

	/** Only the nearest N are drawn. */
	public int maxEntities = 400;
	public int maxBlockEntities = 300;
	/** Dropped items and mobs drawn per block, for item piles and mob farms. */
	public int itemsPerBlock = 6;
	public int mobsPerBlock = 12;
	public int maxParticles = 3000;

	public static Config load() {
		Config config = new Config();
		if (Files.exists(PATH)) {
			try {
				Config read = GSON.fromJson(Files.readString(PATH), Config.class);
				if (read != null) {
					config = read;
				}
			} catch (IOException | JsonParseException e) {
				// Keep the broken file so the user can repair it.
				FramePilot.LOGGER.error("Could not read {}, using defaults", PATH, e);
				return config;
			}
		}
		config.clamp();
		config.save();
		return config;
	}

	private void clamp() {
		targetFps = Math.clamp(targetFps, 10, 1000);
		minQuality = Double.isFinite(minQuality) ? Math.clamp(minQuality, 0.1, 1.0) : 0.35;
		maxEntities = Math.max(maxEntities, 20);
		maxBlockEntities = Math.max(maxBlockEntities, 20);
		itemsPerBlock = Math.max(itemsPerBlock, 1);
		mobsPerBlock = Math.max(mobsPerBlock, 1);
		maxParticles = Math.max(maxParticles, 0);
	}

	public void save() {
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(this));
		} catch (IOException e) {
			FramePilot.LOGGER.error("Could not save {}", PATH, e);
		}
	}
}
