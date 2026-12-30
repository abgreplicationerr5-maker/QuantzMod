package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Render: drops explosion, weather and thick smoke particles before they spawn. */
@Mixin(ClientLevel.class)
public class NoRenderParticlesMixin {
	@Inject(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", at = @At("HEAD"), cancellable = true)
	private void quantzmod$particles(ParticleOptions options, double x, double y, double z, double vx, double vy, double vz, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.NO_RENDER) || options == null) return;
		var key = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
		if (key != null && Core.spamParticle(key.toString())) ci.cancel();
	}
}
