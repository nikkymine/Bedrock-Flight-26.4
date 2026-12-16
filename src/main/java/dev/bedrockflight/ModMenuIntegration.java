package dev.bedrockflight;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Faz o botao "Configurar" do Mod Menu abrir a tela do Bedrock Flight. */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return FlightConfigScreen::new;
	}
}
