package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Criticals: tiny 0.0625 + 0.0 Y offset position packets right before a melee attack lands. */
@Mixin(ClientPlayerInteractionManager.class)
public class CriticalsMixin {
	@Inject(method = "attackEntity", at = @At("HEAD"))
	private void quantzmod$criticals(PlayerEntity player, Entity target, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || player != MinecraftClient.getInstance().player || player == target || !core.criticalsReady()) return;
		var net = MinecraftClient.getInstance().getNetworkHandler();
		if (net == null) return;
		net.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(player.getX(), player.getY() + 0.0625, player.getZ(), false, player.horizontalCollision));
		net.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(player.getX(), player.getY(), player.getZ(), false, player.horizontalCollision));
	}
}
