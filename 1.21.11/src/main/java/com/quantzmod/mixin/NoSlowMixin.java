package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No Slow: using an item (eating, blocking with a shield, drawing a bow) does not slow movement input. */
@Mixin(ClientPlayerEntity.class)
public class NoSlowMixin {
	@Inject(method = "getActiveItemSpeedMultiplier", at = @At("HEAD"), cancellable = true)
	private void quantzmod$noSlow(CallbackInfoReturnable<Float> cir) {
		Core core = QuantzModClient.core;
		if (core != null && core.on(Module.NO_SLOW)) cir.setReturnValue(1.0F);
	}
}
