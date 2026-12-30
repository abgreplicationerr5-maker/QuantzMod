package com.quantzmod.client;

import com.quantzmod.core.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public record MojCanvas(GuiGraphicsExtractor g) implements Canvas {
	public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
	public void text(String s, int x, int y, int argb) { g.text(Minecraft.getInstance().font, s, x, y, argb, true); }
	public int width(String s) { return Minecraft.getInstance().font.width(s); }
	public int screenWidth() { return g.guiWidth(); }
	public int screenHeight() { return g.guiHeight(); }
}
