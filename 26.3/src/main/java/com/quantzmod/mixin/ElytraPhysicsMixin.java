package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elytra Fly: while the module steers a gliding player, the vanilla glide physics (look-direction
 * acceleration and gravity) is skipped. The core moves the player by the key-driven step itself, so no key
 * held is an exact hover and the camera look direction does not pull the player.
 */
@Mixin(LivingEntity.class)
public class ElytraPhysicsMixin {
	@Inject(method = "travelFallFlying", at = @At("HEAD"), cancellable = true)
	private void quantzmod$elytraControl(Vec3 input, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.elytraControl) ci.cancel();
	}
}
