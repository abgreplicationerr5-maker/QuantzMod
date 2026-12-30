package com.quantzmod.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.quantzmod.client.MojGame;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
	private void quantzmod$hook(Entity entity, Frustum frustum, double x, double y, double z, float partialTick, CallbackInfoReturnable<Boolean> cir) {
		Core core = QuantzModClient.core;
		if (core != null && core.glows(MojGame.kind(entity), entity.getName().getString())) cir.setReturnValue(true);
	}
}
