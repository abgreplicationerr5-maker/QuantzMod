package com.quantzmod.core;

import java.util.List;

/** Everything the core needs from Minecraft. One implementation per version family. */
public interface Game {
	enum Kind { PLAYER, HOSTILE, PASSIVE, ITEM, OTHER }
	enum Key { FORWARD, JUMP, SNEAK, SPRINT, ATTACK, USE }
	record Ent(int id, String uuid, String name, String type, Kind kind, double x, double y, double z) {}
	record Item(String id, int count, int left, int max, boolean food) {
		public static final Item EMPTY = new Item("minecraft:air", 0, 0, 0, false);
		public boolean empty() { return count <= 0; }
	}
	record Block(String id, int x, int y, int z) {}

	boolean inWorld();
	boolean screenOpen();
	double x(); double y(); double z();
	float yaw();
	void setYaw(float yaw);
	String dimension();
	long worldTime();
	float health();
	int food();
	boolean invulnerable();
	int fps();
	int ping();
	List<Ent> entities();
	List<Block> blockEntities(int chunkRadius);
	int renderDistance();
	/** 0-8 hotbar, 9-35 main, 36-39 armor, 40 offhand. */
	Item item(int slot);
	int selectedSlot();
	void selectSlot(int slot);
	/** Swaps an inventory index (0-35) with a hotbar index (0-8) or 40 for offhand. */
	void swap(int from, int to);
	boolean isDown(Key key);
	void setDown(Key key, boolean down);
	void message(String text, boolean actionBar);
	void disconnect(String reason);
	void respawn();
	boolean attackReady();
	/** Real attack reach in blocks for the local player (vanilla survival: 3.0). */
	double attackRange();
	/** True when the local player can see the entity with this network id. */
	boolean canSee(int entityId);
	void attack(int entityId);
	void nightVision(boolean on);
	int fov();
	void setFov(int fov);
}
