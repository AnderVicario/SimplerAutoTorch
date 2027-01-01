package com.avicario.simplerautotorch.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

public class AutoTorchScreen extends Screen {
	private static final int WIDGET_WIDTH = 220;
	private static final int WIDGET_HEIGHT = 20;

	private final Screen parent;
	private final AutoTorchConfig config;

	public AutoTorchScreen(Screen parent, AutoTorchConfig config) {
		super(Component.translatable("screen.simplerautotorch.title"));
		this.parent = parent;
		this.config = config;
	}

	@Override
	protected void init() {
		int x = (this.width - WIDGET_WIDTH) / 2;
		int startY = this.height / 2 - 74;

		this.addRenderableWidget(
			CycleButton.onOffBuilder(this.config.enabled)
				.create(
					x,
					startY,
					WIDGET_WIDTH,
					WIDGET_HEIGHT,
					Component.translatable("option.simplerautotorch.enabled"),
					(button, value) -> this.config.enabled = value
				)
		);

		this.addRenderableWidget(
			CycleButton.onOffBuilder(this.config.allowOffHand)
				.create(
					x,
					startY + 24,
					WIDGET_WIDTH,
					WIDGET_HEIGHT,
					Component.translatable("option.simplerautotorch.allow_off_hand"),
					(button, value) -> this.config.allowOffHand = value
				)
		);

		this.addRenderableWidget(
			CycleButton.onOffBuilder(this.config.allowMainHand)
				.create(
					x,
					startY + 48,
					WIDGET_WIDTH,
					WIDGET_HEIGHT,
					Component.translatable("option.simplerautotorch.allow_main_hand"),
					(button, value) -> this.config.allowMainHand = value
				)
		);

		this.addRenderableWidget(
			CycleButton.builder(AutoTorchConfig.PlacementMode::label, this.config.placementMode)
				.withValues(AutoTorchConfig.PlacementMode.values())
				.create(
					x,
					startY + 72,
					WIDGET_WIDTH,
					WIDGET_HEIGHT,
					Component.translatable("option.simplerautotorch.placement_mode"),
					(button, value) -> this.config.placementMode = value
				)
		);

		this.addRenderableWidget(
			CycleButton.booleanBuilder(
					Component.translatable("option.simplerautotorch.light_mode.block"),
					Component.translatable("option.simplerautotorch.light_mode.total"),
					this.config.blockLightOnly
				)
				.create(
					x,
					startY + 96,
					WIDGET_WIDTH,
					WIDGET_HEIGHT,
					Component.translatable("option.simplerautotorch.light_mode"),
					(button, value) -> this.config.blockLightOnly = value
				)
		);

		this.addRenderableWidget(new LightThresholdSlider(x, startY + 120, WIDGET_WIDTH, WIDGET_HEIGHT, this.config));

		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(x, startY + 150, WIDGET_WIDTH, WIDGET_HEIGHT)
				.build()
		);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 94, CommonColors.WHITE);
	}

	@Override
	public void onClose() {
		this.config.save();
		this.minecraft.gui.setScreen(this.parent);
	}

	private static final class LightThresholdSlider extends AbstractSliderButton {
		private final AutoTorchConfig config;

		private LightThresholdSlider(int x, int y, int width, int height, AutoTorchConfig config) {
			super(x, y, width, height, labelFor(config.lightThreshold), toSliderValue(config.lightThreshold));
			this.config = config;
		}

		@Override
		protected void updateMessage() {
			this.setMessage(labelFor(toLightLevel(this.value)));
		}

		@Override
		protected void applyValue() {
			this.config.lightThreshold = toLightLevel(this.value);
		}

		private static Component labelFor(int lightLevel) {
			return Component.translatable("option.simplerautotorch.light_threshold", lightLevel);
		}

		private static double toSliderValue(int lightLevel) {
			return (double) (lightLevel - AutoTorchConfig.MIN_LIGHT)
				/ (AutoTorchConfig.MAX_LIGHT - AutoTorchConfig.MIN_LIGHT);
		}

		private static int toLightLevel(double value) {
			int range = AutoTorchConfig.MAX_LIGHT - AutoTorchConfig.MIN_LIGHT;
			return Math.clamp(
				(int) Math.round(value * range) + AutoTorchConfig.MIN_LIGHT,
				AutoTorchConfig.MIN_LIGHT,
				AutoTorchConfig.MAX_LIGHT
			);
		}
	}
}
