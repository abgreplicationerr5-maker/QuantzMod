package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Render: hides fire, pumpkin blur, spyglass, vignette, portal and nausea overlays. */
@Mixin(InGameHud.class)
public class NoRenderHudMixin {
	private static boolean quantzmod$noRender() {
		Core core = QuantzModClient.core;
		return core != null && core.on(Module.NO_RENDER);
	}

	@Inject(method = "renderMiscOverlays", at = @At("HEAD"), cancellable = true)
	private void quantzmod$miscOverlays(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}

	@Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
	private void quantzmod$portal(DrawContext context, float alpha, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}

	@Inject(method = "renderNauseaOverlay", at = @At("HEAD"), cancellable = true)
	private void quantzmod$nausea(DrawContext context, float alpha, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}
}
