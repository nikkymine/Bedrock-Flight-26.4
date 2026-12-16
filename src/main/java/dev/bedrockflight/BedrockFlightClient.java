package dev.bedrockflight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Aproxima o voo do criativo Java ao do Bedrock.
 *
 * O voo no criativo e decidido pelo cliente (o servidor so concede "mayfly"),
 * entao um mod somente-cliente funciona em qualquer servidor, inclusive vanilla.
 *
 * Diferencas tratadas:
 *  - Java: ao soltar as teclas voce continua deslizando. Bedrock: para quase na hora.
 *  - Java: subir/descer tem inercia. Bedrock: movimento vertical seco e previsivel.
 */
public class BedrockFlightClient implements ClientModInitializer {
	public static final String MOD_ID = "bedrockflight";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		FlightConfig.get(); // garante criacao do arquivo
		ClientTickEvents.END_CLIENT_TICK.register(BedrockFlightClient::tick);
	}

	private static void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.isPaused()) return;

		FlightConfig cfg = FlightConfig.get();
		if (!cfg.enabled) return;

		Abilities abilities = player.getAbilities();
		if (!abilities.flying || player.isSpectator()) return;

		Input keys = player.input.keyPresses;
		boolean horizontalInput = keys.forward() || keys.backward() || keys.left() || keys.right();
		boolean up = keys.jump();
		boolean down = keys.shift();

		Vec3 v = player.getDeltaMovement();
		double x = v.x;
		double y = v.y;
		double z = v.z;

		// Parada horizontal estilo Bedrock
		if (!horizontalInput) {
			x *= cfg.horizontalIdleFactor;
			z *= cfg.horizontalIdleFactor;
		}

		// Controle vertical estilo Bedrock
		if (up != down) {
			// Vanilla soma flySpeed*3 por tick; aqui so escalamos a diferenca.
			double extra = (cfg.verticalSpeedMultiplier - 1.0) * abilities.getFlyingSpeed() * 3.0;
			y += up ? extra : -extra;
		} else {
			// Sem tecla vertical: usa o fator de subida ou de descida conforme o sentido atual
			y *= (y > 0) ? cfg.ascendIdleFactor : cfg.descendIdleFactor;
		}

		player.setDeltaMovement(x, y, z);
	}
}
