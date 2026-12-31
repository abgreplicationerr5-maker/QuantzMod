package com.quantzmod.client;

import com.quantzmod.core.Game;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.List;

public class YarnGame implements Game {
	private final MinecraftClient mc = MinecraftClient.getInstance();

	private ClientPlayerEntity me() { return mc.player; }

	public static Kind kind(Entity e) {
		if (e instanceof PlayerEntity) return Kind.PLAYER;
		if (e instanceof Monster) return Kind.HOSTILE;
		if (e instanceof AnimalEntity) return Kind.PASSIVE;
		if (e instanceof ItemEntity) return Kind.ITEM;
		return Kind.OTHER;
	}

	public boolean inWorld() { return mc.player != null && mc.world != null; }
	public boolean screenOpen() { return mc.currentScreen != null; }
	public double x() { return me().getX(); }
	public double y() { return me().getY(); }
	public double z() { return me().getZ(); }
	public float yaw() { return me().getYaw(); }
	public void setYaw(float yaw) { me().setYaw(yaw); }
	public float pitch() { return me().getPitch(); }
	public void setPitch(float pitch) { me().setPitch(pitch); }
	public String dimension() { return mc.world.getRegistryKey().getValue().getPath(); }
	public long worldTime() { return mc.world.getTime(); }
	public float health() { return me().getHealth(); }
	public int food() { return me().getHungerManager().getFoodLevel(); }
	public boolean invulnerable() { return me().isCreative() || me().isSpectator(); }
	public int fps() { return mc.getCurrentFps(); }

	public int ping() {
		var info = mc.getNetworkHandler().getPlayerListEntry(me().getUuid());
		return info == null ? 0 : info.getLatency();
	}

	public List<Ent> entities() {
		List<Ent> out = new ArrayList<>();
		for (Entity e : mc.world.getEntities()) {
			if (e == me()) continue;
			String name = e instanceof ItemEntity item
					? item.getStack().getCount() + "x " + item.getStack().getName().getString()
					: e.getName().getString();
			out.add(new Ent(e.getId(), e.getUuidAsString(), name, Registries.ENTITY_TYPE.getId(e.getType()).toString(),
					kind(e), e.getX(), e.getY(), e.getZ()));
		}
		return out;
	}

	public List<Block> blockEntities(int radius) {
		List<Block> out = new ArrayList<>();
		int cx = me().getBlockPos().getX() >> 4, cz = me().getBlockPos().getZ() >> 4;
		for (int x = cx - radius; x <= cx + radius; x++) {
			for (int z = cz - radius; z <= cz + radius; z++) {
				WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(x, z);
				if (chunk == null) continue;
				for (BlockEntity b : chunk.getBlockEntities().values()) {
					var p = b.getPos();
					out.add(new Block(Registries.BLOCK.getId(b.getCachedState().getBlock()).toString(), p.getX(), p.getY(), p.getZ()));
				}
			}
		}
		return out;
	}

	public String blockAt(int x, int y, int z) {
		return Registries.BLOCK.getId(mc.world.getBlockState(new BlockPos(x, y, z)).getBlock()).toString();
	}

	public int renderDistance() { return mc.options.getViewDistance().getValue(); }

	public Item item(int slot) {
		ItemStack s = me().getInventory().getStack(slot);
		if (s.isEmpty()) return Item.EMPTY;
		return new Item(Registries.ITEM.getId(s.getItem()).toString(), s.getCount(),
				s.getMaxDamage() - s.getDamage(), s.getMaxDamage(), s.contains(DataComponentTypes.FOOD));
	}

	public int selectedSlot() { return me().getInventory().getSelectedSlot(); }
	public void selectSlot(int slot) { me().getInventory().setSelectedSlot(slot); }

	public void swap(int from, int to) {
		mc.interactionManager.clickSlot(me().playerScreenHandler.syncId, from < 9 ? from + 36 : from, to, SlotActionType.SWAP, me());
	}

	private KeyBinding mapping(Key key) {
		return switch (key) {
			case FORWARD -> mc.options.forwardKey;
			case BACK -> mc.options.backKey;
			case LEFT -> mc.options.leftKey;
			case RIGHT -> mc.options.rightKey;
			case JUMP -> mc.options.jumpKey;
			case SNEAK -> mc.options.sneakKey;
			case SPRINT -> mc.options.sprintKey;
			case ATTACK -> mc.options.attackKey;
			case USE -> mc.options.useKey;
		};
	}

	public boolean isDown(Key key) { return mapping(key).isPressed(); }
	public void setDown(Key key, boolean down) { mapping(key).setPressed(down); }

	public void message(String text, boolean actionBar) {
		if (actionBar) me().sendMessage(Text.literal(text), true);
		else me().sendMessage(Text.literal(text), false);
	}

	public void disconnect(String reason) { mc.getNetworkHandler().getConnection().disconnect(Text.literal(reason)); }
	public void respawn() { me().requestRespawn(); }
	public boolean attackReady() { return me().getAttackCooldownProgress(0) >= 1; }

	public void attack(int id) {
		Entity target = mc.world.getEntityById(id);
		if (target == null) return;
		mc.interactionManager.attackEntity(me(), target);
		me().swingHand(net.minecraft.util.Hand.MAIN_HAND);
	}

	public double attackRange() { return me().getEntityInteractionRange(); }
	public double blockRange() { return me().getBlockInteractionRange(); }

	public void useOn(int bx, int by, int bz, Face face, boolean offhand) {
		Direction dir = switch (face) {
			case DOWN -> Direction.DOWN;
			case UP -> Direction.UP;
			case NORTH -> Direction.NORTH;
			case SOUTH -> Direction.SOUTH;
			case WEST -> Direction.WEST;
			case EAST -> Direction.EAST;
		};
		BlockHitResult hit = new BlockHitResult(new Vec3d(bx + 0.5 + dir.getOffsetX() * 0.5, by + 0.5 + dir.getOffsetY() * 0.5,
				bz + 0.5 + dir.getOffsetZ() * 0.5), dir, new BlockPos(bx, by, bz), false);
		mc.interactionManager.interactBlock(me(), offhand ? Hand.OFF_HAND : Hand.MAIN_HAND, hit);
	}

	public boolean onGround() { return me().isOnGround(); }
	public boolean fallFlying() { return me().isGliding(); }
	public void setVelocity(double x, double y, double z) { me().setVelocity(x, y, z); }
	public void setNoGravity(boolean noGravity) { me().setNoGravity(noGravity); }

	public boolean canSee(int entityId) {
		Entity target = mc.world.getEntityById(entityId);
		return target != null && me().canSee(target);
	}

	public boolean alive(int entityId) {
		Entity target = mc.world.getEntityById(entityId);
		return target != null && target.isAlive();
	}

	public boolean crystalSpaceFree(int x, int y, int z) {
		return mc.world.getOtherEntities(null, new Box(x, y + 1, z, x + 1, y + 3, z + 1)).isEmpty();
	}

	public void nightVision(boolean on) {
		StatusEffectInstance now = me().getStatusEffect(StatusEffects.NIGHT_VISION);
		if (on && now == null) {
			me().addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, StatusEffectInstance.INFINITE, 0, false, false, false));
		} else if (!on && now != null && now.isInfinite() && !now.shouldShowIcon()) {
			me().removeStatusEffect(StatusEffects.NIGHT_VISION);
		}
	}

	public int fov() { return mc.options.getFov().getValue(); }
	public void setFov(int fov) { mc.options.getFov().setValue(fov); }

	// ---------------------------------------------------------------- batch 2 hooks

	public double[] toScreen(double wx, double wy, double wz) {
		Entity camEnt = mc.getCameraEntity() != null ? mc.getCameraEntity() : me();
		Vec3d cam = camEnt.getEyePos();
		double dx = wx - cam.x, dy = wy - cam.y, dz = wz - cam.z;
		double yaw = Math.toRadians(me().getYaw()), pitch = Math.toRadians(me().getPitch());
		double sin = Math.sin(yaw), cos = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		double depth = dx * (-sin * cp) + dy * (-sp) + dz * (cos * cp);
		if (depth <= 0.05) return null;
		double right = dx * (-cos) + dz * (-sin);
		double up = dx * (-sin * sp) + dy * cp + dz * (cos * sp);
		double gh = mc.getWindow().getScaledHeight(), gw = mc.getWindow().getScaledWidth();
		double focal = (gh / 2.0) / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);
		return new double[]{gw / 2.0 + right / depth * focal, gh / 2.0 - up / depth * focal, depth};
	}

	public float fallDistance() { return (float) me().fallDistance; }

	public void statusOnly() {
		if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly(true, me().horizontalCollision));
		me().fallDistance = 0;
	}

	public double[] velocity() {
		Vec3d v = me().getVelocity();
		return new double[]{v.x, v.y, v.z};
	}

	public float stepHeight() { return (float) me().getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT); }

	public void setStepHeight(float h) {
		var inst = me().getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT);
		if (inst != null) inst.setBaseValue(h);
	}

	public boolean blockItem(int slot) {
		ItemStack s = me().getInventory().getStack(Math.max(0, Math.min(35, slot)));
		return !s.isEmpty() && s.getItem() instanceof net.minecraft.item.BlockItem;
	}

	public int[] targetBlock() {
		if (mc.crosshairTarget instanceof BlockHitResult b && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
			BlockPos p = b.getBlockPos();
			return new int[]{p.getX(), p.getY(), p.getZ()};
		}
		return null;
	}

	public double breakSpeed(int slot, int x, int y, int z) {
		var inv = me().getInventory();
		int old = inv.getSelectedSlot();
		inv.setSelectedSlot(Math.max(0, Math.min(8, slot)));
		float sp = me().getBlockBreakingSpeed(mc.world.getBlockState(new BlockPos(x, y, z)));
		inv.setSelectedSlot(old);
		return sp;
	}

	public boolean disconnectScreen() { return mc.currentScreen instanceof net.minecraft.client.gui.screen.DisconnectedScreen; }

	public boolean reconnect() {
		if (QuantzModClient.lastAddress == null) return false;
		net.minecraft.client.gui.screen.multiplayer.ConnectScreen.connect(mc.currentScreen, mc, QuantzModClient.lastAddress, QuantzModClient.lastServer, false, null);
		return true;
	}

	public void setNoClip(boolean on) { me().noClip = on; }

	public void teleportLocal(double x, double y, double z) {
		me().setPosition(x, y, z);
		me().setVelocity(Vec3d.ZERO);
	}

	// ---------------------------------------------------------------- batch 3 hooks (anti-cheat bypass)

	public double eyeHeight() { return me().getStandingEyeHeight(); }

	public void silentRotate(float yaw, float pitch) {
		if (mc.getNetworkHandler() == null) return;
		mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(
				yaw, pitch, me().isOnGround(), me().horizontalCollision));
	}

	public void swingHand(boolean offhand) {
		me().swingHand(offhand ? Hand.OFF_HAND : Hand.MAIN_HAND);
	}

	public void useItem(boolean offhand) {
		mc.interactionManager.interactItem(me(), offhand ? Hand.OFF_HAND : Hand.MAIN_HAND);
	}

	public void startFallFlying() {
		if (mc.getNetworkHandler() == null) return;
		mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(
				me(), net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
	}

	public boolean lineOfSight(double x, double y, double z) {
		Vec3d eye = me().getEyePos();
		Vec3d to = new Vec3d(x, y, z);
		BlockHitResult hit = mc.world.raycast(new net.minecraft.world.RaycastContext(eye, to,
				net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, me()));
		return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS
				|| hit.getPos().squaredDistanceTo(eye) >= eye.squaredDistanceTo(to) - 1.0e-3;
	}

	public double groundDistance(double maxDist) {
		Vec3d feet = new Vec3d(me().getX(), me().getY(), me().getZ());
		Vec3d to = new Vec3d(feet.x, feet.y - maxDist, feet.z);
		BlockHitResult hit = mc.world.raycast(new net.minecraft.world.RaycastContext(feet, to,
				net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, me()));
		return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS ? -1 : feet.y - hit.getPos().y;
	}

	// ---------------------------------------------------------------- batch 4 hooks

	public void reloadChunks() { mc.worldRenderer.reload(); }

	public void sendKeepAlive(long id) {
		if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket(id));
	}

	public void fastPlace() { ((com.quantzmod.mixin.MinecraftAccessor) mc).quantzmod$setItemUseCooldown(0); }

	public boolean usingItem() { return me().isUsingItem(); }

	public int stealFromContainer(int max) {
		if (!(mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> screen)) return -1;
		if (screen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen) return -1;
		net.minecraft.screen.ScreenHandler menu = screen.getScreenHandler();
		var inv = me().getInventory();
		int moved = 0;
		for (int i = 0; i < menu.slots.size() && moved < max; i++) {
			net.minecraft.screen.slot.Slot slot = menu.slots.get(i);
			if (slot.inventory == inv) continue; // player's own inventory slots
			ItemStack st = slot.getStack();
			if (st.isEmpty()) continue;
			boolean room = inv.getEmptySlot() >= 0;
			for (int k = 0; k < 36 && !room; k++) {
				ItemStack p = inv.getStack(k);
				if (!p.isEmpty() && ItemStack.areItemsAndComponentsEqual(p, st) && p.getCount() < p.getMaxCount()) room = true;
			}
			if (!room) break;
			mc.interactionManager.clickSlot(menu.syncId, i, 0, SlotActionType.QUICK_MOVE, me());
			moved++;
		}
		return moved;
	}

	// ---------------------------------------------------------------- batch 5 hooks

	public boolean breakBlock(int x, int y, int z) {
		if (mc.world == null || mc.interactionManager == null || mc.player == null) return false;
		net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
		if (mc.world.getBlockState(pos).isAir()) return false;
		mc.interactionManager.updateBlockBreakingProgress(pos, net.minecraft.util.math.Direction.UP);
		mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
		return true;
	}

	public void stopBreaking() { if (mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking(); }

	public int useTicks() { return me().getItemUseTime(); }

	public void releaseUse() { if (mc.interactionManager != null) mc.interactionManager.stopUsingItem(me()); }
}
