package com.quantzmod.mixin;

import com.quantzmod.client.MojCanvas;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Auto Reconnect: draws the countdown on the disconnect screen. */
@Mixin(Screen.class)
public class ReconnectMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void quantzmod$reconnectText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !((Object) this instanceof DisconnectedScreen) || core.reconnectSeconds() < 0) return;
		MojCanvas c = new MojCanvas(graphics);
		String text = core.reconnectText();
		c.text(text, c.screenWidth() / 2 - c.width(text) / 2, c.screenHeight() - 70, 0xFFFFD166);
	}
}
