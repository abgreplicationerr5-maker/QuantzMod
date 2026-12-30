package com.quantzmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Render: removes the hurt camera shake. */
@Mixin(GameRenderer.class)
public class NoRenderRendererMixin {
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void quantzmod$hurtShake(CameraRenderState state, PoseStack pose, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.on(Module.NO_RENDER)) ci.cancel();
	}
}
