package com.quantzmod.mixin;

import com.quantzmod.client.MojGame;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Strict-mode silent aim without extra packets. The regular movement packet of this tick carries the aim
 * rotation (computed from the current eye position); the queued action (block use, attack) goes out at the
 * start of the next tick, right before that tick's movement packet. One movement packet per tick and the
 * vanilla packet order, so the 26.3+ single position packet rule and Grim's timer, packet order and
 * rotation place checks stay quiet.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerAimMixin {
	@Shadow private double xLast;
	@Shadow private double yLast;
	@Shadow private double zLast;
	@Shadow private float yRotLast;
	@Shadow private float xRotLast;
	@Shadow private int positionReminder;
	@Shadow private boolean lastOnGround;
	@Shadow private boolean lastHorizontalCollision;
	@Shadow private boolean autoJumpEnabled;
	@Shadow private void sendIsSprintingIfNeeded() { }

	@Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
	private void quantzmod$sendAim(CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !(core.game instanceof MojGame game)) return;
		LocalPlayer self = (LocalPlayer) (Object) this;
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (self.connection == null || mc.getCameraEntity() != self || !game.inWorld()) return;
		boolean live;
		float yaw, pitch;
		MojGame.Aim aim = game.peekAim();
		if (aim != null) {
			double ex = self.getX(), ey = self.getEyeY(), ez = self.getZ();
			double dx = aim.x - ex, dy = aim.y - ey, dz = aim.z - ez;
			double hlen = Math.hypot(dx, dz);
			yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			pitch = (float) -Math.toDegrees(Math.atan2(dy, hlen));
			pitch = Math.max(-90f, Math.min(90f, pitch));
			// Grim predicts the movement input along the movement packet yaw. While the player moves, the packet
			// yaw must be the camera yaw (the yaw the client's movement uses). A steep look down (block under the
			// feet) still lands on the clicked face from the camera yaw, because the ray only drifts hlen sideways.
			if (hlen < 0.45 && Math.abs(dy) > 1.0) {
				float camYaw = self.getYRot();
				double fx = -Math.sin(Math.toRadians(camYaw)), fz = Math.cos(Math.toRadians(camYaw));
				if (Math.abs(ex + hlen * fx - aim.x) <= 0.45 && Math.abs(ez + hlen * fz - aim.z) <= 0.45) yaw = camYaw;
			}
			live = true;
		} else {
			// The tick after the action: repeat the aim rotation once, so the rotation follows the Use Item packet
			// exactly like a vanilla click and movement packet in one tick (Grim BadPacketsJ).
			float[] held = game.heldAim();
			if (held == null) return;
			yaw = held[0];
			pitch = held[1];
			live = false;
			game.clearHeldAim();
		}
		ci.cancel();
		sendIsSprintingIfNeeded();
		double mx = self.getX() - xLast, my = self.getY() - yLast, mz = self.getZ() - zLast;
		positionReminder++;
		boolean hasPos = mx * mx + my * my + mz * mz > 4.0E-8 || positionReminder >= 20 || !live;
		boolean hasRot = yaw != yRotLast || pitch != xRotLast;
		boolean onGround = self.onGround(), collision = self.horizontalCollision;
		if (hasPos && hasRot) self.connection.send(new ServerboundMovePlayerPacket.PosRot(self.position(), yaw, pitch, onGround, collision));
		else if (hasPos) self.connection.send(new ServerboundMovePlayerPacket.Pos(self.position(), onGround, collision));
		else if (hasRot) self.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, pitch, onGround, collision));
		com.quantzmod.core.Log.debug("aim packet yaw=" + yaw + " pitch=" + pitch + " pos=" + hasPos + " rot=" + hasRot + " held=" + !live);
		if (hasPos) {
			xLast = self.getX();
			yLast = self.getY();
			zLast = self.getZ();
			positionReminder = 0;
		}
		// What was really sent, so the next tick sends the real look again.
		if (hasRot) {
			yRotLast = yaw;
			xRotLast = pitch;
		}
		lastOnGround = onGround;
		lastHorizontalCollision = collision;
		autoJumpEnabled = mc.options.autoJump().get();
		if (live) game.armAim(yaw, pitch);
	}

	// The queued action goes out right before the movement packet of this tick, like a vanilla click:
	// the server already has the aim rotation from the previous tick's movement packet.
	@Inject(method = "sendChanges", at = @At("HEAD"))
	private void quantzmod$runAim(CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !(core.game instanceof MojGame game)) return;
		if (net.minecraft.client.Minecraft.getInstance().player == null) return;
		game.runAim();
	}
}
