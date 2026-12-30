package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Render: drops explosion, weather and thick smoke particles before they spawn. */
@Mixin(ClientWorld.class)
public class NoRenderParticlesMixin {
	@Inject(method = "addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V", at = @At("HEAD"), cancellable = true)
	private void quantzmod$particles(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.NO_RENDER) || effect == null) return;
		var id = Registries.PARTICLE_TYPE.getId(effect.getType());
		if (id != null && Core.spamParticle(id.toString())) ci.cancel();
	}
}
