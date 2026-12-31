package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ping Spoof: holds the keep-alive reply for the configured delay. The server measures the ping from the
 * time between its keep-alive and the reply, so the tab list shows the spoofed ping. The reply is sent
 * later from the client tick.
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public class PingSpoofMixin {
	@Inject(method = "handleKeepAlive", at = @At("HEAD"), cancellable = true)
	private void quantzmod$pingSpoof(ClientboundKeepAlivePacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core != null && core.on(Module.PING_SPOOF) && core.queueKeepAlive(packet.getId())) ci.cancel();
	}
}
