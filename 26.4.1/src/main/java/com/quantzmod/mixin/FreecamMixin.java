package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: while it scouts, no player position packets leave the client. */
@Mixin(LocalPlayer.class)
public class FreecamMixin {
	@Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
	private void quantzmod$freecam(CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.freecamActive) ci.cancel();
	}
}
