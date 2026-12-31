package com.quantzmod.core;

import java.util.List;

/** Everything the core needs from Minecraft. One implementation per version family. */
public interface Game {
	enum Kind { PLAYER, HOSTILE, PASSIVE, ITEM, OTHER }
	enum Key { FORWARD, BACK, LEFT, RIGHT, JUMP, SNEAK, SPRINT, ATTACK, USE }
	enum Face { DOWN, UP, NORTH, SOUTH, WEST, EAST }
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
	float pitch();
	void setPitch(float pitch);
	String dimension();
	long worldTime();
	float health();
	int food();
	boolean invulnerable();
	int fps();
	int ping();
	List<Ent> entities();
	List<Block> blockEntities(int chunkRadius);
	/** Block id at a block position, for example "minecraft:obsidian" or "minecraft:air". */
	String blockAt(int x, int y, int z);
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
	/** Real block interaction reach in blocks for the local player (vanilla survival: 4.5). */
	double blockRange();
	/** True when the local player can see the entity with this network id. */
	boolean canSee(int entityId);
	boolean alive(int entityId);
	/** True when the 1x2x1 space above this block, where an End Crystal would spawn, has no entities. */
	boolean crystalSpaceFree(int x, int y, int z);
	void attack(int entityId);
	/** Uses the main hand item, or the offhand item, on one face of a block. */
	void useOn(int blockX, int blockY, int blockZ, Face face, boolean offhand);
	boolean onGround();
	boolean fallFlying();
	void setVelocity(double x, double y, double z);
	void setNoGravity(boolean noGravity);
	void nightVision(boolean on);
	int fov();
	void setFov(int fov);
	/** Projects a world point to GUI pixels: {x, y, depth}, or null when it is behind the camera. */
	double[] toScreen(double x, double y, double z);
	float fallDistance();
	/** Sends the on-ground status packet that resets server side fall distance. */
	void statusOnly();
	double[] velocity();
	float stepHeight();
	void setStepHeight(float height);
	/** True when the hotbar slot holds a block item. */
	boolean blockItem(int slot);
	/** Block position under the crosshair, or null. */
	int[] targetBlock();
	/** Block break speed of a hotbar slot on a block position, without changing the held slot. */
	double breakSpeed(int slot, int x, int y, int z);
	boolean disconnectScreen();
	boolean reconnect();
	void setNoClip(boolean on);
	void teleportLocal(double x, double y, double z);
	// ---------------------------------------------------------------- batch 3 hooks (anti-cheat bypass)
	/** Eye height above the feet, for silent aim math. */
	double eyeHeight();
	/** Sends a server-side look packet (Rot) without moving the visual camera. */
	void silentRotate(float yaw, float pitch);
	/** Sends the hand swing/punch packet. */
	void swingHand(boolean offhand);
	/** Uses the main hand or offhand item, for silent-aim item throws such as XP bottles. */
	void useItem(boolean offhand);

	/** Use an item with the given rotation on the player for the Use Item packet (the server raycasts along it). */
	default void useItemAt(float yaw, float pitch, boolean offhand) { useItem(offhand); }
	/** Sends the START_FALL_FLYING player command for an elytra re-sync. */
	void startFallFlying();
	/** True when no block blocks the line from the eye to this world point. */
	boolean lineOfSight(double x, double y, double z);

	/** Line of sight to a face of the block at bx,by,bz: hitting that same block on another face is fine. */
	default boolean lineOfSight(double x, double y, double z, int bx, int by, int bz) {
		return lineOfSight(x, y, z);
	}
	/** Distance from the feet straight down to the first block within maxDist, or -1. */
	double groundDistance(double maxDist);
	/** True on 26.3+ servers, which kick when two position packets arrive in one tick. */
	default boolean singlePositionPacket() { return false; }
	/** True when a silent aim can ride inside the single regular movement packet of the next tick (Strict mode). */
	default boolean aimTogether() { return false; }
	/** Queues an action that the next movement packet aims at (x, y, z); the action runs right after that packet. */
	default void silentUse(double x, double y, double z, Runnable action) {}
	// ---------------------------------------------------------------- batch 4 hooks
	/** Rebuilds all chunk meshes, for the XRay toggle. */
	default void reloadChunks() {}
	/** Sends a delayed keep-alive reply (Ping Spoof). */
	default void sendKeepAlive(long id) {}
	/** Removes the vanilla right-click use delay (Fast Place). */
	default void fastPlace() {}
	/** Shift-clicks up to max slots from the open container into the player inventory. -1 = no container open. */
	default int stealFromContainer(int max) { return -1; }
	/** True while the local player is using an item (eating, drawing a bow, blocking). */
	default boolean usingItem() { return false; }
	// ---------------------------------------------------------------- batch 5 hooks (anarchy modules)
	/** One step of the vanilla block destroy loop on x y z, with a hand swing. False when no block is there. */
	default boolean breakBlock(int x, int y, int z) { return false; }
	/** Stops the running block destroy loop (Nuker / Auto City / Fast Break / Anti Trap turned off). */
	default void stopBreaking() {}
	/** Ticks the local player has been using the current item (bow draw, crossbow charge, eating). */
	default int useTicks() { return 0; }
	/** Releases the item in use (shoots a drawn bow or charged crossbow). */
	default void releaseUse() {}
}
