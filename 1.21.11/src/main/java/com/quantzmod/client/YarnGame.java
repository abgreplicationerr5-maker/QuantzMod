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

	public boolean canSee(int entityId) {
		Entity target = mc.world.getEntityById(entityId);
		return target != null && me().canSee(target);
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
}
