package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anti Knockback: drops server velocity packets aimed at the local player. */
@Mixin(ClientPacketListener.class)
public class AntiKnockbackMixin {
	@Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
	private void quantzmod$antiKnockback(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		Minecraft mc = Minecraft.getInstance();
		if (core != null && mc.player != null && core.on(Module.ANTI_KB) && packet.id() == mc.player.getId()) ci.cancel();
	}
}
