package com.quantzmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.quantzmod.core.Menu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private final Menu menu;

	public MenuScreen(Menu menu) {
		super(Component.literal("QuantzMod"));
		this.menu = menu;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		menu.mouseX = mouseX;
		menu.mouseY = mouseY;
		menu.draw(new MojCanvas(graphics));
	}

	@Override
	public void added() {
		super.added();
		Minecraft.getInstance().textInputManager().startTextInput(this);
	}

	@Override
	public void removed() {
		Minecraft.getInstance().textInputManager().stopTextInput(this);
		super.removed();
	}

	@Override
	public void mouseMoved(double x, double y) {
		menu.mouseX = x;
		menu.mouseY = y;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubled);
		menu.click(width, height, event.x(), event.y());
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		menu.mouseX = mouseX;
		menu.mouseY = mouseY;
		if (menu.scroll(vertical)) return true;
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		int cp = event.codepoint();
		if (cp >= 0 && cp <= 0xFFFF && menu.typeChar((char) cp)) return true;
		return super.charTyped(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (QuantzModClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		if (event.key() == InputConstants.KEY_BACKSPACE && menu.backspace()) return true;
		if (event.key() == InputConstants.KEY_ESCAPE && menu.escape()) return true;
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
