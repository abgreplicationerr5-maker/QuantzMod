package com.quantzmod.client;

import com.quantzmod.core.Game;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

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

	public boolean inWorld() { return mc.player != null && mc.level != null; }
	public boolean screenOpen() { return mc.gui.screen() != null; }
	public double x() { return me().getX(); }
	public double y() { return me().getY(); }
	public double z() { return me().getZ(); }
	public float yaw() { return me().getYRot(); }
	public void setYaw(float yaw) { me().setYRot(yaw); }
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
	}

	public double attackRange() { return me().entityInteractionRange(); }

	public boolean canSee(int entityId) {
		Entity target = mc.level.getEntity(entityId);
		return target != null && me().hasLineOfSight(target);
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
}
