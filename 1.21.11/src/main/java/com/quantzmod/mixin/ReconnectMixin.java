package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.client.YarnCanvas;
import com.quantzmod.core.Core;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Auto Reconnect: draws the countdown on the disconnect screen. */
@Mixin(Screen.class)
public class ReconnectMixin {
	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
	private void quantzmod$reconnectText(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !((Object) this instanceof DisconnectedScreen) || core.reconnectSeconds() < 0) return;
		YarnCanvas c = new YarnCanvas(context);
		String text = core.reconnectText();
		c.text(text, c.screenWidth() / 2 - c.width(text) / 2, c.screenHeight() - 70, 0xFFFFD166);
	}
}
