package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anti Knockback: drops server velocity packets aimed at the local player. */
@Mixin(ClientPlayNetworkHandler.class)
public class AntiKnockbackMixin {
	@Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
	private void quantzmod$antiKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (core != null && mc.player != null && core.on(Module.ANTI_KB) && packet.getEntityId() == mc.player.getId()) ci.cancel();
	}
}
