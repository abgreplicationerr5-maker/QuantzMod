package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Anti Knockback: scales or drops server velocity packets aimed at the local player.
 * Velocity % keeps that share of the horizontal knockback and 100% of the vertical knockback,
 * so the Grim knockback prediction does not rubberband. 0% drops the packet.
 */
@Mixin(ClientPlayNetworkHandler.class)
public class AntiKnockbackMixin {
	@Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
	private void quantzmod$antiKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (core == null || mc.player == null || !core.on(Module.ANTI_KB) || packet.getEntityId() != mc.player.getId()) return;
		Vec3d v = packet.getVelocity();
		double[] keep = core.scaleKnockback(v.x, v.y, v.z);
		if (keep == null) {
			ci.cancel();
			return;
		}
		if (keep[0] != v.x || keep[2] != v.z) {
			ci.cancel();
			mc.player.setVelocity(keep[0], keep[1], keep[2]);
		}
	}
}
