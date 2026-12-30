package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Criticals packet mini-hop right before a melee attack lands.
 * Strict: Grim-compatible 0.0625 -> 0.04 -> 0.0 Y offsets. Relaxed: 0.0625 -> 0.0.
 * On 26.3+ servers core.critHopMode() is true: those servers kick on a second position packet in one tick, so
 * the burst is skipped here and the core sends the same offsets across three ticks through CriticalsSendMixin.
 */
@Mixin(MultiPlayerGameMode.class)
public class CriticalsMixin {
	@Inject(method = "attack", at = @At("HEAD"))
	private void quantzmod$criticals(Player player, Entity target, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !(player instanceof LocalPlayer) || player == target || !core.criticalsReady() || core.critHopMode()) return;
		var conn = Minecraft.getInstance().getConnection();
		if (conn == null) return;
		conn.send(new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY() + 0.0625, player.getZ(), false, player.horizontalCollision));
		if (core.strict()) {
			conn.send(new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY() + 0.04, player.getZ(), false, player.horizontalCollision));
		}
		conn.send(new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY(), player.getZ(), false, player.horizontalCollision));
	}
}
