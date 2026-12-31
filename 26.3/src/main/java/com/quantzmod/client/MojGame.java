package com.quantzmod.client;

import com.quantzmod.core.Game;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class MojGame implements Game {
	private final Minecraft mc = Minecraft.getInstance();

	private LocalPlayer me() { return mc.player; }

	public static Kind kind(Entity e) {
		if (e instanceof Player) return Kind.PLAYER;
		if (e instanceof Enemy) return Kind.HOSTILE;
		if (e instanceof Animal) return Kind.PASSIVE;
		if (e instanceof ItemEntity) return Kind.ITEM;
		return Kind.OTHER;
	}

	public boolean inWorld() {
		if (mc.player == null) {
			aims.clear();
			armed = null;
		}
		return mc.player != null && mc.level != null;
	}
	public boolean screenOpen() { return mc.gui.screen() != null; }
	public double x() { return me().getX(); }
	public double y() { return me().getY(); }
	public double z() { return me().getZ(); }
	public float yaw() { return me().getYRot(); }
	public void setYaw(float yaw) { me().setYRot(yaw); }
	public float pitch() { return me().getXRot(); }
	public void setPitch(float pitch) { me().setXRot(pitch); }
	public String dimension() { return mc.level.dimension().identifier().getPath(); }
	public long worldTime() { return mc.level.getGameTime(); }
	public float health() { return me().getHealth(); }
	public int food() { return me().getFoodData().getFoodLevel(); }
	public boolean invulnerable() { return me().getAbilities().instabuild || me().isSpectator(); }
	public int fps() { return mc.getFps(); }

	public int ping() {
		var info = mc.getConnection().getPlayerInfo(me().getUUID());
		return info == null ? 0 : info.getLatency();
	}

	public List<Ent> entities() {
		List<Ent> out = new ArrayList<>();
		for (Entity e : mc.level.entitiesForRendering()) {
			if (e == me()) continue;
			String name = e instanceof ItemEntity item
					? item.getItem().getCount() + "x " + item.getItem().getHoverName().getString()
					: e.getName().getString();
			out.add(new Ent(e.getId(), e.getStringUUID(), name, BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(),
					kind(e), e.getX(), e.getY(), e.getZ()));
		}
		return out;
	}

	public List<Block> blockEntities(int radius) {
		List<Block> out = new ArrayList<>();
		int cx = me().blockPosition().getX() >> 4, cz = me().blockPosition().getZ() >> 4;
		for (int x = cx - radius; x <= cx + radius; x++) {
			for (int z = cz - radius; z <= cz + radius; z++) {
				LevelChunk chunk = mc.level.getChunkSource().getChunkNow(x, z);
				if (chunk == null) continue;
				for (BlockEntity b : chunk.getBlockEntities().values()) {
					var p = b.getBlockPos();
					out.add(new Block(BuiltInRegistries.BLOCK.getKey(b.getBlockState().getBlock()).toString(), p.getX(), p.getY(), p.getZ()));
				}
			}
		}
		return out;
	}

	public String blockAt(int x, int y, int z) {
		return BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(new BlockPos(x, y, z)).getBlock()).toString();
	}

	public int renderDistance() { return mc.options.renderDistance().get(); }

	public Item item(int slot) {
		ItemStack s = me().getInventory().getItem(slot);
		if (s.isEmpty()) return Item.EMPTY;
		return new Item(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(),
				s.getMaxDamage() - s.getDamageValue(), s.getMaxDamage(), s.has(DataComponents.FOOD));
	}

	public int selectedSlot() { return me().getInventory().getSelectedSlot(); }
	public void selectSlot(int slot) { me().getInventory().setSelectedSlot(slot); }

	public void swap(int from, int to) {
		mc.gameMode.handleContainerInput(me().inventoryMenu.containerId, from < 9 ? from + 36 : from, to, ContainerInput.SWAP, me());
	}

	private KeyMapping mapping(Key key) {
		return switch (key) {
			case FORWARD -> mc.options.keyUp;
			case BACK -> mc.options.keyDown;
			case LEFT -> mc.options.keyLeft;
			case RIGHT -> mc.options.keyRight;
			case JUMP -> mc.options.keyJump;
			case SNEAK -> mc.options.keyShift;
			case SPRINT -> mc.options.keySprint;
			case ATTACK -> mc.options.keyAttack;
			case USE -> mc.options.keyUse;
		};
	}

	public boolean isDown(Key key) { return mapping(key).isDown(); }
	public void setDown(Key key, boolean down) { mapping(key).setDown(down); }

	public void message(String text, boolean actionBar) {
		if (actionBar) me().sendOverlayMessage(Component.literal(text));
		else me().sendSystemMessage(Component.literal(text));
	}

	public void disconnect(String reason) { mc.getConnection().getConnection().disconnect(Component.literal(reason)); }
	public void respawn() { me().respawn(); }
	public boolean attackReady() { return me().getAttackStrengthScale(0) >= 1; }

	public void attack(int id) {
		Entity target = mc.level.getEntity(id);
		if (target == null) return;
		mc.gameMode.attack(me(), target);
		me().swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
		sendSwingPacket(false);
	}

	public double attackRange() { return me().entityInteractionRange(); }
	public double blockRange() { return me().blockInteractionRange(); }

	public void useOn(int bx, int by, int bz, Face face, boolean offhand) {
		Direction dir = switch (face) {
			case DOWN -> Direction.DOWN;
			case UP -> Direction.UP;
			case NORTH -> Direction.NORTH;
			case SOUTH -> Direction.SOUTH;
			case WEST -> Direction.WEST;
			case EAST -> Direction.EAST;
		};
		BlockHitResult hit = new BlockHitResult(new Vec3(bx + 0.5 + dir.getStepX() * 0.5, by + 0.5 + dir.getStepY() * 0.5,
				bz + 0.5 + dir.getStepZ() * 0.5), dir, new BlockPos(bx, by, bz), false);
		mc.gameMode.useItemOn(me(), offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, hit);
	}

	public boolean onGround() { return me().onGround(); }
	public boolean fallFlying() { return me().isFallFlying(); }
	public void setVelocity(double x, double y, double z) { me().setDeltaMovement(x, y, z); }
	public void setNoGravity(boolean noGravity) { me().setNoGravity(noGravity); }

	public boolean canSee(int entityId) {
		Entity target = mc.level.getEntity(entityId);
		return target != null && me().hasLineOfSight(target);
	}

	public boolean alive(int entityId) {
		Entity target = mc.level.getEntity(entityId);
		return target != null && target.isAlive();
	}

	public boolean crystalSpaceFree(int x, int y, int z) {
		return mc.level.getEntities((Entity) null, new AABB(x, y + 1, z, x + 1, y + 3, z + 1)).isEmpty();
	}

	public void nightVision(boolean on) {
		MobEffectInstance now = me().getEffect(MobEffects.NIGHT_VISION);
		if (on && now == null) {
			me().addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
		} else if (!on && now != null && now.isInfiniteDuration() && !now.showIcon()) {
			me().removeEffect(MobEffects.NIGHT_VISION);
		}
	}

	public int fov() { return mc.options.fov().get(); }
	public void setFov(int fov) { mc.options.fov().set(fov); }

	// ---------------------------------------------------------------- batch 2 hooks

	public double[] toScreen(double wx, double wy, double wz) {
		Entity camEnt = mc.getCameraEntity() != null ? mc.getCameraEntity() : me();
		Vec3 cam = camEnt.getEyePosition();
		double dx = wx - cam.x, dy = wy - cam.y, dz = wz - cam.z;
		double yaw = Math.toRadians(me().getYRot()), pitch = Math.toRadians(me().getXRot());
		double sin = Math.sin(yaw), cos = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		double depth = dx * (-sin * cp) + dy * (-sp) + dz * (cos * cp);
		if (depth <= 0.05) return null;
		double right = dx * (-cos) + dz * (-sin);
		double up = dx * (-sin * sp) + dy * cp + dz * (cos * sp);
		double gh = mc.getWindow().getGuiScaledHeight(), gw = mc.getWindow().getGuiScaledWidth();
		double focal = (gh / 2.0) / Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
		return new double[]{gw / 2.0 + right / depth * focal, gh / 2.0 - up / depth * focal, depth};
	}

	public float fallDistance() { return (float) me().fallDistance; }

	public void statusOnly() {
		if (mc.getConnection() != null) mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly(true, me().horizontalCollision));
		me().resetFallDistance();
	}

	public double[] velocity() {
		Vec3 v = me().getDeltaMovement();
		return new double[]{v.x, v.y, v.z};
	}

	public float stepHeight() { return (float) me().getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT); }

	public void setStepHeight(float h) {
		var inst = me().getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
		if (inst != null) inst.setBaseValue(h);
	}

	public boolean blockItem(int slot) {
		ItemStack s = me().getInventory().getItem(Math.max(0, Math.min(35, slot)));
		return !s.isEmpty() && s.getItem() instanceof net.minecraft.world.item.BlockItem;
	}

	public int[] targetBlock() {
		if (mc.hitResult instanceof BlockHitResult b && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
			BlockPos p = b.getBlockPos();
			return new int[]{p.getX(), p.getY(), p.getZ()};
		}
		return null;
	}

	public double breakSpeed(int slot, int x, int y, int z) {
		var inv = me().getInventory();
		int old = inv.getSelectedSlot();
		inv.setSelectedSlot(Math.max(0, Math.min(8, slot)));
		float sp = me().getDestroySpeed(mc.level.getBlockState(new BlockPos(x, y, z)));
		inv.setSelectedSlot(old);
		return sp;
	}

	public boolean disconnectScreen() { return mc.gui.screen() instanceof net.minecraft.client.gui.screens.DisconnectedScreen; }

	public boolean reconnect() {
		if (QuantzModClient.lastAddress == null) return false;
		net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.gui.screen(), mc, QuantzModClient.lastAddress, QuantzModClient.lastServer, false, null);
		return true;
	}

	public void setNoClip(boolean on) { me().noPhysics = on; }

	public void teleportLocal(double x, double y, double z) {
		me().setPos(x, y, z);
		me().setDeltaMovement(0, 0, 0);
	}

	// ---------------------------------------------------------------- batch 3 hooks (anti-cheat bypass)

	public double eyeHeight() { return me().getEyeHeight(); }

	/** One silent-aim action that waits for the next regular movement packet. */
	public static final class Aim {
		public final double x, y, z;
		final Runnable action;
		float yaw, pitch;

		Aim(double x, double y, double z, Runnable action) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.action = action;
		}
	}

	private final java.util.ArrayDeque<Aim> aims = new java.util.ArrayDeque<>();
	private Aim armed;
	private float heldYaw, heldPitch;
	private boolean heldAim;

	/** The aim rotation of the action that ran this tick: this tick's movement packet must repeat it (BadPacketsJ). */
	public float[] heldAim() { return heldAim ? new float[]{heldYaw, heldPitch} : null; }

	public void clearHeldAim() { heldAim = false; }

	public boolean aimTogether() { return true; }

	/** Queues an action; its aim rotation goes out with the movement packet of the next tick. */
	public void silentUse(double x, double y, double z, Runnable action) {
		// The same target is already waiting (the module asks again before the action ran): keep one.
		for (Aim a : aims) if (a.x == x && a.y == y && a.z == z) return;
		if (armed != null && armed.x == x && armed.y == y && armed.z == z) return;
		if (aims.size() < 4) aims.add(new Aim(x, y, z, action));
	}

	/** The queued action whose movement packet with the aim rotation is sent this tick. */
	public Aim peekAim() { return aims.peek(); }

	/** Marks the aim rotation as sent; the action runs right before the movement packet of the next tick. */
	public void armAim(float yaw, float pitch) {
		Aim a = aims.peek();
		if (a != null) {
			a.yaw = yaw;
			a.pitch = pitch;
		}
		armed = aims.poll();
	}

	public void runAim() {
		Aim a = armed;
		armed = null;
		if (a == null) return;
		LocalPlayer p = mc.player;
		float oy = p.getYRot(), op = p.getXRot();
		// A Use Item packet carries the player rotation and the server snaps the player to it before the raycast:
		// put the aim rotation (the one the server already got last tick) on the player for the action.
		p.setYRot(a.yaw);
		p.setXRot(a.pitch);
		heldYaw = a.yaw;
		heldPitch = a.pitch;
		heldAim = true;
		try {
			a.action.run();
		} catch (Throwable t) {
			com.quantzmod.core.Log.error("aim", t);
		} finally {
			p.setYRot(oy);
			p.setXRot(op);
		}
	}

	public void silentRotate(float yaw, float pitch) {
		if (mc.getConnection() == null) return;
		mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(
				yaw, pitch, me().onGround(), me().horizontalCollision));
	}

	private void sendSwingPacket(boolean offhand) {
		if (mc.getConnection() == null) return;
		mc.getConnection().send(net.minecraft.network.protocol.game.ServerboundPunchPacket.INSTANCE);
	}

	public void swingHand(boolean offhand) {
		InteractionHand hand = offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		me().swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
		sendSwingPacket(offhand);
	}

	public void useItem(boolean offhand) {
		mc.gameMode.useItem(me(), offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
	}

	public void useItemAt(float yaw, float pitch, boolean offhand) {
		LocalPlayer p = me();
		float oy = p.getYRot(), op = p.getXRot();
		p.setYRot(yaw);
		p.setXRot(pitch);
		try {
			useItem(offhand);
		} finally {
			p.setYRot(oy);
			p.setXRot(op);
		}
		com.quantzmod.core.Log.debug("use item at yaw=" + yaw + " pitch=" + pitch + " item=" + item(selectedSlot()).id());
	}

	public void startFallFlying() {
		if (mc.getConnection() == null) return;
		mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(
				me(), net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
	}

	public boolean lineOfSight(double x, double y, double z) {
		Vec3 eye = me().getEyePosition();
		Vec3 to = new Vec3(x, y, z);
		BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(eye, to,
				net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, me()));
		return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS
				|| hit.getLocation().distanceToSqr(eye) >= eye.distanceToSqr(to) - 1.0e-3;
	}

	public boolean lineOfSight(double x, double y, double z, int bx, int by, int bz) {
		Vec3 eye = me().getEyePosition();
		Vec3 to = new Vec3(x, y, z);
		BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(eye, to,
				net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, me()));
		if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return true;
		net.minecraft.core.BlockPos p = hit.getBlockPos();
		// Hitting the clicked block on another face is fine: the clicked face is reachable from this eye.
		if (p.getX() == bx && p.getY() == by && p.getZ() == bz) return true;
		return hit.getLocation().distanceToSqr(eye) >= eye.distanceToSqr(to) - 1.25e-3;
	}

	/** 26.3+ servers kick when a second position packet arrives in the same tick, so criticals hop across ticks. */
	public boolean singlePositionPacket() { return true; }

	public double groundDistance(double maxDist) {
		Vec3 feet = new Vec3(me().getX(), me().getY(), me().getZ());
		Vec3 to = new Vec3(feet.x, feet.y - maxDist, feet.z);
		BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(feet, to,
				net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, me()));
		return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? -1 : feet.y - hit.getLocation().y;
	}

	// ---------------------------------------------------------------- batch 4 hooks

	public void reloadChunks() {
		if (mc.level != null) mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, mc.gameRenderer.mainCamera(), mc.getBlockColors());
	}

	public void sendKeepAlive(long id) {
		if (mc.getConnection() != null) mc.getConnection().send(new net.minecraft.network.protocol.common.ServerboundKeepAlivePacket(id));
	}

	public void fastPlace() { ((com.quantzmod.mixin.MinecraftAccessor) mc).quantzmod$setRightClickDelay(0); }

	public boolean usingItem() { return me().isUsingItem(); }

	public int stealFromContainer(int max) {
		if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen)) return -1;
		if (screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen) return -1;
		net.minecraft.world.inventory.AbstractContainerMenu menu = screen.getMenu();
		var inv = me().getInventory();
		int moved = 0;
		for (int i = 0; i < menu.slots.size() && moved < max; i++) {
			net.minecraft.world.inventory.Slot slot = menu.slots.get(i);
			if (slot.container == inv) continue; // player's own inventory slots
			ItemStack st = slot.getItem();
			if (st.isEmpty()) continue;
			boolean room = inv.getFreeSlot() >= 0;
			for (int k = 0; k < 36 && !room; k++) {
				ItemStack p = inv.getItem(k);
				if (!p.isEmpty() && ItemStack.isSameItemSameComponents(p, st) && p.getCount() < p.getMaxStackSize()) room = true;
			}
			if (!room) break;
			mc.gameMode.handleContainerInput(menu.containerId, i, 0, ContainerInput.QUICK_MOVE, me());
			moved++;
		}
		return moved;
	}

	// ---------------------------------------------------------------- batch 5 hooks

	public boolean breakBlock(int x, int y, int z) {
		if (mc.level == null || mc.gameMode == null || mc.player == null) return false;
		net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
		if (mc.level.getBlockState(pos).isAir()) return false;
		mc.gameMode.continueDestroyBlock(pos, net.minecraft.core.Direction.UP);
		mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
		return true;
	}

	public void stopBreaking() {
		if (mc.gameMode != null && mc.gameMode.isDestroying()) mc.gameMode.stopDestroyBlock();
	}

	public int useTicks() { return me().getTicksUsingItem(); }

	public void releaseUse() {
		if (mc.gameMode != null) mc.gameMode.releaseUsingItem(me());
	}
}
