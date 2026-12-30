package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Render: hides fire, pumpkin blur, spyglass, portal and nausea overlays. */
@Mixin(Gui.class)
public class NoRenderHudMixin {
	private static boolean quantzmod$noRender() {
		Core core = QuantzModClient.core;
		return core != null && core.on(Module.NO_RENDER);
	}

	@Inject(method = "extractCameraOverlays", at = @At("HEAD"), cancellable = true)
	private void quantzmod$cameraOverlays(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}

	@Inject(method = "extractPortalOverlay", at = @At("HEAD"), cancellable = true)
	private void quantzmod$portal(GuiGraphicsExtractor graphics, float alpha, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}

	@Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
	private void quantzmod$confusion(GuiGraphicsExtractor graphics, float alpha, CallbackInfo ci) {
		if (quantzmod$noRender()) ci.cancel();
	}
}
