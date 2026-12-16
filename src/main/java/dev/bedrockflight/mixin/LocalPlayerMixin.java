package dev.bedrockflight.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bedrockflight.FlightConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * No Java, LocalPlayer#aiStep contem algo como:
 *   if (this.onGround() && abilities.flying && !gameMode.isAlwaysFlying()) { flying = false; ... }
 * Aqui fazemos onGround() parecer false dentro de aiStep enquanto voando, para que
 * encostar no chao (ex.: agachando ate um bloco) NAO cancele o voo, como no Bedrock.
 * Para parar de voar: pule duas vezes (como no Bedrock).
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@WrapOperation(
		method = "aiStep",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z")
	)
	private boolean bedrockflight$keepFlyingOnGround(LocalPlayer self, Operation<Boolean> original) {
		boolean onGround = original.call(self);
		FlightConfig cfg = FlightConfig.get();
		if (onGround && cfg.enabled && cfg.keepFlyingOnGround
			&& self.getAbilities().flying && !self.isSpectator()) {
			return false;
		}
		return onGround;
	}
}
