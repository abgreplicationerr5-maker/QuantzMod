package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Anti Knockback: scales or drops server velocity packets aimed at the local player.
 * Velocity % keeps that share of the horizontal knockback and 100% of the vertical knockback,
 * so the Grim knockback prediction does not rubberband. 0% drops the packet.
 * 26.4+ sends explosion knock back (End Crystals, TNT, wind charges) as an added impulse in
 * ClientboundAddEntityMotionPacket, while mob hits and other pushes use ClientboundSetEntityMotionPacket.
 */
@Mixin(ClientPacketListener.class)
public class AntiKnockbackMixin {
	@Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
	private void quantzmod$antiKnockback(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		Minecraft mc = Minecraft.getInstance();
		if (core == null || mc.player == null || !core.on(Module.ANTI_KB) || packet.id() != mc.player.getId()) return;
		Vec3 v = packet.movement();
		// Strict: the packet stays untouched; the movement keys counter the impulse (Grim accepts vanilla input).
		if (core.counterKnockback(v.x, v.z)) return;
		double[] keep = core.scaleKnockback(v.x, v.y, v.z);
		if (keep == null) {
			ci.cancel();
			return;
		}
		if (keep[0] != v.x || keep[2] != v.z) {
			ci.cancel();
			mc.player.setDeltaMovement(keep[0], keep[1], keep[2]);
		}
	}

	@Inject(method = "handleAddEntityMotion", at = @At("HEAD"), cancellable = true)
	private void quantzmod$antiKnockbackExplosion(ClientboundAddEntityMotionPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		Minecraft mc = Minecraft.getInstance();
		if (core == null || mc.player == null || !core.on(Module.ANTI_KB) || packet.id() != mc.player.getId()) return;
		Vec3 impulse = packet.impulse();
		// Strict: the packet stays untouched; the movement keys counter the impulse (Grim accepts vanilla input).
		if (core.counterKnockback(impulse.x, impulse.z)) return;
		double[] keep = core.scaleKnockback(impulse.x, impulse.y, impulse.z);
		if (keep == null) {
			ci.cancel();
			return;
		}
		if (keep[0] != impulse.x || keep[2] != impulse.z) {
			ci.cancel();
			mc.player.lerpMotion(mc.player.getDeltaMovement().add(keep[0], keep[1], keep[2]));
		}
	}
}
