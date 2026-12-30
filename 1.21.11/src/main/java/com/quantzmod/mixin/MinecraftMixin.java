package com.quantzmod.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.quantzmod.client.YarnGame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(MinecraftClient.class)
public class MinecraftMixin {
	@Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true, require = 0)
	private void quantzmod$hook(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		Core core = QuantzModClient.core;
		if (core == null) return;
		Core.glowHookRan = true;
		if (entity != MinecraftClient.getInstance().player && core.glows(YarnGame.kind(entity), entity.getName().getString())) cir.setReturnValue(true);
	}
}
