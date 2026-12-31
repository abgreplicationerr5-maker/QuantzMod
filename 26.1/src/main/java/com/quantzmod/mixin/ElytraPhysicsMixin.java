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
 * Elytra Fly: while the module steers a player, the vanilla travel movement is skipped for both the glide
 * branch (look-direction acceleration and gravity) and the normal air branch (ground and air without the
 * elytra open). The core moves the player by the key-driven step itself, so no key held is an exact hover,
 * the camera look direction does not pull the player and the module works on the ground too.
 */
@Mixin(LivingEntity.class)
public class ElytraPhysicsMixin {
	@Inject(method = "travelFallFlying", at = @At("HEAD"), cancellable = true)
	private void quantzmod$elytraGlide(Vec3 input, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.elytraControl) ci.cancel();
	}

	@Inject(method = "travelInAir", at = @At("HEAD"), cancellable = true)
	private void quantzmod$elytraAir(Vec3 input, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.elytraControl) ci.cancel();
	}
}
