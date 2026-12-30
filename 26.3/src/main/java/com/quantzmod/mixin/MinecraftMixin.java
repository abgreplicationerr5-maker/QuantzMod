package com.quantzmod.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.quantzmod.client.MojGame;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true, require = 0)
	private void quantzmod$hook(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		Core core = QuantzModClient.core;
		if (core == null) return;
		Core.glowHookRan = true;
		if (entity != Minecraft.getInstance().player && core.glows(MojGame.kind(entity), entity.getName().getString())) cir.setReturnValue(true);
	}
}
