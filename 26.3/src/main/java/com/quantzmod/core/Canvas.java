package com.quantzmod.core;

public interface Canvas {
	void fill(int x1, int y1, int x2, int y2, int argb);
	void text(String text, int x, int y, int argb);
	int width(String text);
	int screenWidth();
	int screenHeight();
}
