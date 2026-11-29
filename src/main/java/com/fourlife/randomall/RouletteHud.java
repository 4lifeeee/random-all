package com.fourlife.randomall;

import java.util.LinkedHashMap;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class RouletteHud {
	private static final int FIRST_CENTER_INDEX = 3;
	private static final int SLOT_WIDTH = 24;
	private static final int PANEL_HEIGHT = 32;
	private static final int RESULT_TICKS = 14;
	private static final int MAX_VISIBLE_SPINS = 3;
	private static final int ARROW_HEIGHT = 7;
	private static final int ARROW_FILL = 0xFFFF4593;
	private static final int ARROW_OUTLINE = 0xFFFFAFD1;
	private final LinkedHashMap<Integer, Spin> spins = new LinkedHashMap<>();

	void start(RouletteStartPayload payload) {
		spins.put(payload.spinId(), new Spin(payload.items().stream().map(Item::getDefaultInstance).toList()));
	}

	void finish(int spinId) {
		Spin spin = spins.get(spinId);
		if (spin != null) {
			spin.resultAge = 0;
		}
	}

	void tick(Minecraft client) {
		if (client.level == null) {
			spins.clear();
		} else if (!client.isPaused()) {
			spins.values().removeIf(Spin::tickAndExpired);
		}
	}

	void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (spins.isEmpty() || client.level == null || client.options.hideGui || client.screen != null) {
			return;
		}

		int centerX = graphics.guiWidth() / 2;
		int panelWidth = Math.min(176, graphics.guiWidth() - 12);
		int panelY = Math.max(6, graphics.guiHeight() - 104);
		int visible = 0;
		float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
		for (Spin spin : spins.reversed().values()) {
			renderSpin(graphics, spin, centerX, panelY, panelWidth, partialTick);
			panelY -= PANEL_HEIGHT + 5;
			if (++visible == MAX_VISIBLE_SPINS || panelY < 6) {
				break;
			}
		}
	}

	private static void renderSpin(GuiGraphics graphics, Spin spin, int centerX, int y, int width, float partialTick) {
		int left = centerX - width / 2;
		int right = left + width;
		boolean settled = spin.resultAge >= 0;
		graphics.fill(left, y, right, y + PANEL_HEIGHT, 0xE1201726);
		graphics.fill(left, y + 2, right, y + PANEL_HEIGHT - 2, 0xE12D2134);
		graphics.fill(centerX - 12, y + 2, centerX + 12, y + PANEL_HEIGHT - 2, settled ? 0xFF754555 : 0xFF51354C);
		drawArrow(graphics, centerX, y, 1);
		drawArrow(graphics, centerX, y + PANEL_HEIGHT - 1, -1);

		float index = settled ? RouletteStartPayload.WINNER_INDEX : scrollIndex(spin.age + partialTick);
		graphics.enableScissor(left + 3, y + 4, right - 3, y + PANEL_HEIGHT - 4);
		for (int i = 0; i < spin.items.size(); i++) {
			int x = Math.round(centerX + (i - index) * SLOT_WIDTH) - 8;
			if (x < right && x + 16 > left) {
				graphics.renderItem(spin.items.get(i), x, y + 8, i);
			}
		}
		graphics.disableScissor();
	}

	private static void drawArrow(GuiGraphics graphics, int centerX, int baseY, int direction) {
		for (int row = 0; row < ARROW_HEIGHT; row++) {
			int halfWidth = ARROW_HEIGHT - row;
			int y = baseY + direction * row;
			// Both sides use the exact slot axis between the two pixels at the tip.
			graphics.fill(centerX - halfWidth, y, centerX + halfWidth, y + 1, ARROW_OUTLINE);
			if (row > 0 && halfWidth > 1) {
				graphics.fill(centerX - halfWidth + 1, y, centerX + halfWidth - 1, y + 1, ARROW_FILL);
			}
		}
	}

	static float scrollIndex(float age) {
		float remaining = 1.0F - Mth.clamp(age / RouletteStartPayload.DURATION_TICKS, 0.0F, 1.0F);
		float progress = 1.0F - remaining * remaining * remaining;
		return Mth.lerp(progress, FIRST_CENTER_INDEX, RouletteStartPayload.WINNER_INDEX);
	}

	private static final class Spin {
		private final List<ItemStack> items;
		private int age;
		private int resultAge = -1;

		private Spin(List<ItemStack> items) {
			this.items = items;
		}

		private boolean tickAndExpired() {
			age++;
			return resultAge >= 0 ? ++resultAge >= RESULT_TICKS : age >= RouletteStartPayload.DURATION_TICKS + 200;
		}
	}
}
