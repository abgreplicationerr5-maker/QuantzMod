package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tick-spaced criticals mini-hop for 26.3+ servers, which kick on a second position packet in one tick.
 * While Core.critHopActive() is true the normal movement packet carries the hop offset (0.0625, 0.04, 0.0)
 * instead, so the server still receives exactly one position packet per tick.
 */
@Mixin(LocalPlayer.class)
public class CriticalsSendMixin {
	@Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
	private void quantzmod$critHop(CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.critHopActive()) return;
		LocalPlayer self = (LocalPlayer) (Object) this;
		var conn = Minecraft.getInstance().getConnection();
		if (conn == null) return;
		Vec3 pos = self.position();
		conn.send(new ServerboundMovePlayerPacket.PosRot(pos.x, pos.y + core.critHopOffset(), pos.z,
				self.getYRot(), self.getXRot(), core.critHopOnGround(self.onGround()), self.horizontalCollision));
		ci.cancel();
	}
}
