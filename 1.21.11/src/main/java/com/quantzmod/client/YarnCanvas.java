package com.quantzmod.client;

import com.quantzmod.core.Canvas;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public record YarnCanvas(DrawContext g) implements Canvas {
	public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
	public void text(String s, int x, int y, int argb) { g.drawText(MinecraftClient.getInstance().textRenderer, s, x, y, argb, true); }
	public int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(s); }
	public int screenWidth() { return g.getScaledWindowWidth(); }
	public int screenHeight() { return g.getScaledWindowHeight(); }
}
