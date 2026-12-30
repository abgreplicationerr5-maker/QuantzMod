package com.quantzmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.client.YarnGame;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Draws highlighted entities even where terrain isn't built yet. */
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@ModifyExpressionValue(method = "fillEntityRenderStates", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/WorldRenderer;isRenderingReady(Lnet/minecraft/util/math/BlockPos;)Z"))
	private boolean quantzmod$unbuilt(boolean ready, @Local Entity e) {
		return ready || (QuantzModClient.core != null && QuantzModClient.core.glows(YarnGame.kind(e), e.getName().getString()));
	}
}
