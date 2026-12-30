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

/** Criticals: tiny 0.0625 + 0.0 Y offset position packets right before a melee attack lands. */
@Mixin(MultiPlayerGameMode.class)
public class CriticalsMixin {
	@Inject(method = "attack", at = @At("HEAD"))
	private void quantzmod$criticals(Player player, Entity target, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !(player instanceof LocalPlayer) || player == target || !core.criticalsReady()) return;
		var conn = Minecraft.getInstance().getConnection();
		if (conn == null) return;
		conn.send(new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY() + 0.0625, player.getZ(), false, player.horizontalCollision));
		conn.send(new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY(), player.getZ(), false, player.horizontalCollision));
	}
}
