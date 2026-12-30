package com.quantzmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Server blacklist bypass. Mojang's blocked-server list (for example play.6b6t.org) is ignored,
 * so direct connections work without other mods. Always on.
 */
@Mixin(targets = "net.minecraft.client.network.BlockListChecker$1")
public class BlacklistBypassMixin {
	@Inject(method = "isAllowed*", at = @At("HEAD"), cancellable = true)
	private void quantzmod$allowAll(CallbackInfoReturnable<Boolean> cir) {
		// Always allow: true means "not on the block list".
		cir.setReturnValue(true);
	}
}
