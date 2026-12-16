package dev.bedrockflight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Configuracao em config/bedrockflight.json (criada automaticamente, editavel no jogo). */
public final class FlightConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bedrockflight.json");

	/** Liga/desliga todo o mod. */
	public boolean enabled = true;

	/** Encostar no chao enquanto voa NAO cancela o voo. Pule 2x para parar de voar. */
	public boolean keepFlyingOnGround = true;

	/**
	 * Fatores aplicados a cada tick quando nao ha tecla pressionada naquele eixo.
	 * 0.0 = para na hora; 1.0 = Java puro (desliza).
	 */
	public double horizontalIdleFactor = 0.50;
	public double ascendIdleFactor = 0.50;
	public double descendIdleFactor = 0.50;

	/** Multiplicador da velocidade de subida/descida (1.0 = igual ao Java). */
	public double verticalSpeedMultiplier = 1.0;

	private static FlightConfig instance;

	public static FlightConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static FlightConfig load() {
		if (Files.exists(FILE)) {
			try {
				FlightConfig cfg = GSON.fromJson(Files.readString(FILE), FlightConfig.class);
				if (cfg != null) {
					cfg.clamp();
					return cfg;
				}
			} catch (Exception e) {
				BedrockFlightClient.LOGGER.warn("Config invalida, usando padrao", e);
			}
		}
		FlightConfig cfg = new FlightConfig();
		cfg.save();
		return cfg;
	}

	/** Restaura todos os valores padrao. */
	public void resetToDefaults() {
		FlightConfig d = new FlightConfig();
		enabled = d.enabled;
		keepFlyingOnGround = d.keepFlyingOnGround;
		horizontalIdleFactor = d.horizontalIdleFactor;
		ascendIdleFactor = d.ascendIdleFactor;
		descendIdleFactor = d.descendIdleFactor;
		verticalSpeedMultiplier = d.verticalSpeedMultiplier;
	}

	private void clamp() {
		horizontalIdleFactor = Math.clamp(horizontalIdleFactor, 0.0, 1.0);
		ascendIdleFactor = Math.clamp(ascendIdleFactor, 0.0, 1.0);
		descendIdleFactor = Math.clamp(descendIdleFactor, 0.0, 1.0);
		verticalSpeedMultiplier = Math.clamp(verticalSpeedMultiplier, 0.1, 5.0);
	}

	public void save() {
		clamp();
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException e) {
			BedrockFlightClient.LOGGER.warn("Nao foi possivel salvar a config", e);
		}
	}
}
