package dev.bedrockflight;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * Tela de configuracao. Usa so widgets do jogo (sem Cloth Config) e nao sobrescreve
 * o metodo de desenho, para depender o minimo possivel da API de render do Minecraft.
 */
public class FlightConfigScreen extends Screen {
	private static final int W = 220;
	private static final int H = 20;
	private static final int GAP = 24;

	private final Screen parent;
	private final FlightConfig cfg = FlightConfig.get();

	public FlightConfigScreen(Screen parent) {
		super(Component.translatable("bedrockflight.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - W / 2;
		int y = this.height / 6 - 10;

		addRenderableWidget(new StringWidget(x, y, W, 12, this.title, this.font));
		y += 14;
		addRenderableWidget(new StringWidget(x, y, W, 12, Component.translatable("bedrockflight.config.hint"), this.font));
		y += 20;

		addRenderableWidget(toggle(x, y, "bedrockflight.config.enabled", () -> cfg.enabled, v -> cfg.enabled = v));
		y += GAP;
		addRenderableWidget(toggle(x, y, "bedrockflight.config.keep_flying", () -> cfg.keepFlyingOnGround, v -> cfg.keepFlyingOnGround = v));
		y += GAP;
		addRenderableWidget(new ValueSlider(x, y, "bedrockflight.config.horizontal", 0.0, 1.0, () -> cfg.horizontalIdleFactor, v -> cfg.horizontalIdleFactor = v));
		y += GAP;
		addRenderableWidget(new ValueSlider(x, y, "bedrockflight.config.ascend", 0.0, 1.0, () -> cfg.ascendIdleFactor, v -> cfg.ascendIdleFactor = v));
		y += GAP;
		addRenderableWidget(new ValueSlider(x, y, "bedrockflight.config.descend", 0.0, 1.0, () -> cfg.descendIdleFactor, v -> cfg.descendIdleFactor = v));
		y += GAP;
		addRenderableWidget(new ValueSlider(x, y, "bedrockflight.config.speed", 0.1, 5.0, () -> cfg.verticalSpeedMultiplier, v -> cfg.verticalSpeedMultiplier = v));
		y += GAP + 8;

		addRenderableWidget(Button.builder(Component.translatable("bedrockflight.config.reset"), b -> {
			cfg.resetToDefaults();
			this.rebuildWidgets();
		}).bounds(x, y, W / 2 - 2, H).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
			.bounds(x + W / 2 + 2, y, W / 2 - 2, H).build());
	}

	@Override
	public void onClose() {
		cfg.save();
		this.minecraft.gui.setScreen(parent);
	}

	private static Button toggle(int x, int y, String key, BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
		return Button.builder(toggleText(key, get.getAsBoolean()), b -> {
			boolean now = !get.getAsBoolean();
			set.accept(now);
			b.setMessage(toggleText(key, now));
		}).bounds(x, y, W, H).build();
	}

	private static Component toggleText(String key, boolean on) {
		return Component.translatable(key, Component.translatable(on ? "bedrockflight.config.on" : "bedrockflight.config.off"));
	}

	/** Slider que mapeia 0..1 do widget para [min, max]. */
	private static final class ValueSlider extends AbstractSliderButton {
		private final String key;
		private final double min;
		private final double max;
		private final DoubleConsumer set;

		ValueSlider(int x, int y, String key, double min, double max, DoubleSupplier get, DoubleConsumer set) {
			super(x, y, W, H, Component.empty(), (get.getAsDouble() - min) / (max - min));
			this.key = key;
			this.min = min;
			this.max = max;
			this.set = set;
			updateMessage();
		}

		private double current() {
			return min + this.value * (max - min);
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.translatable(key, String.format(Locale.ROOT, "%.2f", current())));
		}

		@Override
		protected void applyValue() {
			// arredonda para 0.05 para facilitar valores "redondos" como 0.50
			double v = Math.round(current() * 20.0) / 20.0;
			set.accept(Math.clamp(v, min, max));
		}
	}
}
