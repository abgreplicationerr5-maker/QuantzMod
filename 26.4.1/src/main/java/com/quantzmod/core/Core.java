package com.quantzmod.core;

import com.quantzmod.core.Game.*;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.*;
import java.util.function.ToIntFunction;

public final class Core {
	public static final String[] COLOR_NAMES = {"Aurora", "Rainbow", "Mint", "Violet", "Pink", "Gold", "Red", "White"};
	private static final int[] COLORS = {0, 0, 0x35F2C0, 0xA78BFA, 0xFF79C6, 0xFFD166, 0xFF5C5C, 0xFFFFFF};
	/** Safe foods for Auto Eat, best saturation first. Golden apples are kept for Auto Gapple. */
	private static final String[] FOOD_ORDER = {
			"golden_carrot", "cooked_beef", "cooked_porkchop", "rabbit_stew", "cooked_mutton", "cooked_salmon",
			"cooked_chicken", "bread", "baked_potato", "cooked_cod", "carrot", "apple", "melon_slice",
			"sweet_berries", "glow_berries", "beetroot", "dried_kelp", "potato", "beetroot_soup", "mushroom_stew"
	};
	/** Chorus fruit teleports you, and these foods give hunger or poison. Auto Eat skips them. */
	private static final Set<String> UNSAFE_FOOD = Set.of("minecraft:chorus_fruit", "minecraft:pufferfish", "minecraft:spider_eye",
			"minecraft:poisonous_potato", "minecraft:rotten_flesh", "minecraft:raw_chicken", "minecraft:suspicious_stew",
			"minecraft:golden_apple", "minecraft:enchanted_golden_apple");
	/** Crystal PvP tuning: raw explosion damage estimates for a standing player in the open (exposure 0.4). */
	private static final double CRYSTAL_EXPOSURE = 0.4, CRYSTAL_SELF_MAX = 18.0, CRYSTAL_TARGET_MIN = 10.0;
	/** Flight tuning: vertical speed in blocks per tick and the periodic micro-drop against the server flight check. */
	private static final double FLIGHT_VERTICAL = 0.5, FLIGHT_DROP = 0.04, ELYTRA_VERTICAL = 0.5;
	/** Anti-cheat tuning: strict elytra cap, packet fly step sizes, plus the per-mode setting defaults. */
	private static final double ELYTRA_STRICT_CAP = 1.4, PACKET_FLY_STRICT = 0.25, PACKET_FLY_RELAXED = 0.45;
	public static final double ELYTRA_STRICT_DEFAULT = 1.35, ELYTRA_RELAXED_DEFAULT = 1.8;
	public static final int KB_STRICT_DEFAULT = 15, KB_RELAXED_DEFAULT = 0;
	public static final String[] AC_MODE_NAMES = {"Strict (2b2t/Grim)", "Relaxed (6b6t/Vanilla)"};
	public static final String[] AC_MODE_SHORT = {"Strict", "Relaxed"};
	/** Vanilla right-click delay between XP bottle throws. */
	private static final int XP_THROW_INTERVAL = 4;
	/** Blocks that a placed block may replace. */
	private static final Set<String> REPLACEABLE = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air",
			"minecraft:water", "minecraft:short_grass", "minecraft:grass", "minecraft:tall_grass", "minecraft:fern",
			"minecraft:large_fern", "minecraft:dead_bush", "minecraft:snow", "minecraft:fire", "minecraft:soul_fire",
			"minecraft:seagrass", "minecraft:tall_seagrass", "minecraft:vine", "minecraft:light", "minecraft:structure_void");

	/** Blocks that XRay keeps visible; every other block is drawn invisible and its hidden faces are not culled. */
	private static final Set<String> XRAY_VISIBLE = Set.of(
			"minecraft:coal_ore", "minecraft:deepslate_coal_ore", "minecraft:iron_ore", "minecraft:deepslate_iron_ore",
			"minecraft:copper_ore", "minecraft:deepslate_copper_ore", "minecraft:gold_ore", "minecraft:deepslate_gold_ore",
			"minecraft:redstone_ore", "minecraft:deepslate_redstone_ore", "minecraft:emerald_ore", "minecraft:deepslate_emerald_ore",
			"minecraft:lapis_ore", "minecraft:deepslate_lapis_ore", "minecraft:diamond_ore", "minecraft:deepslate_diamond_ore",
			"minecraft:nether_gold_ore", "minecraft:nether_quartz_ore", "minecraft:ancient_debris",
			"minecraft:raw_iron_block", "minecraft:raw_copper_block", "minecraft:raw_gold_block",
			"minecraft:chest", "minecraft:trapped_chest", "minecraft:ender_chest", "minecraft:barrel", "minecraft:hopper",
			"minecraft:dispenser", "minecraft:dropper", "minecraft:spawner", "minecraft:trial_spawner", "minecraft:vault",
			"minecraft:budding_amethyst", "minecraft:amethyst_cluster", "minecraft:suspicious_sand", "minecraft:suspicious_gravel");
	/** Auto Trap cells relative to the target feet cell: four sides at the feet, four at the head, then the top. */
	private static final int[][] TRAP_CELLS = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}, {0, 2, 0}};
	/** Self Trap cells: the four head-level sides, then the block above the head. */
	private static final int[][] SELF_TRAP_CELLS = {{1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}, {0, 2, 0}};
	/** Blocks the trap and fill modules may place, best first. */
	private static final String[] FILL_BLOCKS = {"minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:ender_chest", "minecraft:netherrack"};
	/** Blocks a Nuker, Auto City or Anti Trap must never try to break. */
	private static final Set<String> UNBREAKABLE = Set.of("minecraft:bedrock", "minecraft:barrier", "minecraft:command_block",
			"minecraft:chain_command_block", "minecraft:repeating_command_block", "minecraft:end_portal_frame", "minecraft:end_portal",
			"minecraft:end_gateway", "minecraft:jigsaw", "minecraft:structure_block", "minecraft:reinforced_deepslate", "minecraft:light",
			"minecraft:moving_piston", "minecraft:nether_portal", "minecraft:bubble_column");
	/** Nuker: blocks around the player that are mined, as a cube radius. */
	private static final int NUKE_RANGE = 5;
	/** Auto City cells around the target (feet sides, then head sides). */
	private static final int[][] CITY_CELLS = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}};
	/** Blocker cells: the target's feet cell, then the head cell. */
	private static final int[][] BLOCKER_CELLS = {{0, 0, 0}, {0, 1, 0}};

	public final Game game;
	public final Config config;
	/** Set by mixins the first time they run, so missing hooks show up in the log. */
	public static volatile boolean glowHookRan, colorHookRan;

	public List<Ent> entities = List.of();
	public List<Block> blocks = List.of();
	private final Item[] inv = new Item[41];
	public double travelled, topSpeed, fall;
	public float lastHit;
	public long hitAt;
	private float lastHealth = -1;
	private double lastY;
	public double speed;
	private final Map<String, Ent> players = new HashMap<>();
	private final Map<String, Ent> logouts = new LinkedHashMap<>();
	private final EnumSet<Key> held = EnumSet.noneOf(Key.class);
	private final long started = System.currentTimeMillis();
	private double lastX, lastZ;
	private String lastDimension = "";
	private int ticks, lastTotems = -1, savedFov = -1;
	private float lockedYaw = Float.NaN;
	private boolean dead, eating, nightVision, swappedThisTick;
	private boolean throwingXp, xpActive, gravityHeld, surroundHasCenter, surroundReturnSet;
	/** True while Freecam holds the local player in fly mode and movement packets are cancelled. */
	public boolean freecamActive;
	private final Map<Long, Boolean> newChunks = new LinkedHashMap<>();
	private final List<int[]> holes = new ArrayList<>();
	private final List<double[]> trail = new ArrayList<>();
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private static final String[] SPAM_PARTICLES = {"explosion", "cloud", "poof", "smoke", "rain", "snowflake", "lava", "drip", "spore", "ash", "white_", "squid_ink", "gust", "dust_plume", "snow"};
	public static final String[] TRIGGER_NAMES = {"Middle-Click", "Right-Click", "Shift + Left-Click", "Hover key (K)"};
	private static final String[] TRIGGER_SHORT = {"Middle", "Right", "Shift+Left", "Hover K"};
	private static final Map<String, Integer> KEY_CODES = new LinkedHashMap<>();
	private static final Map<Integer, Integer> SDL_TO_GLFW = new LinkedHashMap<>();
	private int autoToolSlot = -1, placedThisTick, crystalAttackAt, crystalPlaceAt, xpNextUse;
	private boolean noClipHeld;
	private long reconnectAt;
	private boolean reconnectCounting;
	static {
		for (char ch = 'A'; ch <= 'Z'; ch++) KEY_CODES.put("" + ch, 65 + (ch - 'A'));
		for (char ch = '0'; ch <= '9'; ch++) KEY_CODES.put("" + ch, 48 + (ch - '0'));
		for (int i = 1; i <= 12; i++) KEY_CODES.put("F" + i, 289 + i);
		String[] names = {"SPACE", "TAB", "ENTER", "ESC", "BACKSPACE", "INSERT", "DELETE", "HOME", "END", "PAGE_UP", "PAGE_DOWN",
				"UP", "DOWN", "LEFT", "RIGHT", "LSHIFT", "RSHIFT", "LCTRL", "RCTRL", "LALT", "RALT", "MINUS", "EQUAL", "COMMA",
				"PERIOD", "SLASH", "SEMICOLON", "APOSTROPHE", "LEFT_BRACKET", "RIGHT_BRACKET", "BACKSLASH", "GRAVE"};
		int[] codes = {32, 258, 257, 256, 259, 260, 261, 268, 269, 266, 267, 265, 264, 263, 262, 340, 344, 341, 345, 342, 346,
				45, 61, 44, 46, 47, 59, 39, 91, 93, 92, 96};
		for (int i = 0; i < names.length; i++) KEY_CODES.put(names[i], codes[i]);
		// SDL scancode -> GLFW key code, for the 26.3+ input backend (InputConstants.KEY_* values there are SDL scancodes)
		for (int i = 0; i < 26; i++) SDL_TO_GLFW.put(4 + i, 65 + i);          // A-Z
		for (int i = 0; i < 9; i++) SDL_TO_GLFW.put(30 + i, 49 + i);          // 1-9
		SDL_TO_GLFW.put(39, 48);                                              // 0
		int[] sdl = {40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 51, 52, 53, 54, 55, 56, 57};
		int[] glfw = {257, 256, 259, 258, 32, 45, 61, 91, 93, 92, 59, 39, 96, 44, 46, 47, 280};
		for (int i = 0; i < sdl.length; i++) SDL_TO_GLFW.put(sdl[i], glfw[i]);
		for (int i = 0; i < 12; i++) SDL_TO_GLFW.put(58 + i, 290 + i);        // F1-F12
		int[] sdl2 = {70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 224, 225, 226, 227, 228, 229, 230, 231};
		int[] glfw2 = {283, 281, 284, 260, 268, 266, 261, 269, 267, 262, 263, 264, 265, 282, 341, 340, 342, 343, 345, 344, 346, 347};
		for (int i = 0; i < sdl2.length; i++) SDL_TO_GLFW.put(sdl2[i], glfw2[i]);
	}

	/** Converts a normalized (GLFW style) key code to the SDL scancode used by the 26.3+ input backend. */
	public static int toSdl(int code) {
		for (Map.Entry<Integer, Integer> e : SDL_TO_GLFW.entrySet()) if (e.getValue() == code) return e.getKey();
		return code;
	}

	/** Converts an SDL scancode from a key event back to the normalized key code stored in the config. */
	public static int fromSdl(int sdl) {
		Integer g = SDL_TO_GLFW.get(sdl);
		return g != null ? g : sdl;
	}

	/** Key name for a GLFW key code, for example F9 or K. */
	public static String keyName(int code) {
		for (Map.Entry<String, Integer> e : KEY_CODES.entrySet()) if (e.getValue() == code) return e.getKey();
		return "KEY" + code;
	}

	/** GLFW key code for a key name. Unknown names fall back to a plain number or the fallback. */
	public static int keyCode(String name, int fallback) {
		if (name == null) return fallback;
		Integer c = KEY_CODES.get(name.trim().toUpperCase(Locale.ROOT));
		if (c != null) return c;
		try {
			int v = Integer.parseInt(name.trim());
			return v > 0 && v < 1000 ? v : fallback;
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	public static String triggerName(int i, boolean full) {
		int k = Math.max(0, Math.min(TRIGGER_NAMES.length - 1, i));
		return full ? TRIGGER_NAMES[k] : TRIGGER_SHORT[k];
	}

	public int bound(Module m) {
		Integer k = config.binds.get(m);
		return k == null ? -1 : k;
	}

	public void bind(Module m, int code) {
		config.binds.put(m, code);
		config.save();
		Log.info("keybind: " + m.name() + " = " + keyName(code));
	}

	public void unbind(Module m) {
		if (config.binds.remove(m) != null) {
			config.save();
			Log.info("keybind cleared: " + m.name());
		}
	}

	/** Runs the module bound to this key code, if any. */
	public void pressBound(int code) {
		for (Map.Entry<Module, Integer> e : config.binds.entrySet()) {
			if (e.getValue() == code) {
				toggle(e.getKey());
				return;
			}
		}
	}
	private int xpReturnSlot = -1, surroundX, surroundY, surroundZ, surroundReturnSlot;
	/** Elytra flight recovery: true while we should be gliding, the tick when the next restart packet may go out, and ticks missed. */
	/** Criticals hop for servers with one position packet per tick (26.3+): 0 idle, 1 up, 2 down, 3 return. */
	private int critHopPhase, critHopTarget = -1, critHopTicks;
	/** Arrow keys, set by the client tick hook: they move like WASD in the fly modules and the path finder. */
	public boolean arrowUp, arrowDown, arrowLeft, arrowRight;
	/** True while the elytra fly module steers this tick; the glide physics mixin is cancelled then. */
	public boolean elytraControl;
	/** Ping Spoof: delayed keep-alive replies {id, due time in ms}. */
	private final List<long[]> pingReplies = new ArrayList<>();
	/** XRay: last applied state, so chunk meshes reload when the module toggles. */
	private boolean xrayApplied;
	/** Packet Fly: active flag and whether it turned no-clip on. */
	private boolean packetFlyActive, packetFlyNoClip;
	/** Path finder (Baritone-style): target, planned path, next plan tick and stuck counter. */
	private boolean navHasTarget, navKeysHeld;
	private int navTX, navTY, navTZ, navPlanAt, navStuckTicks;
	private List<int[]> navPath = new ArrayList<>();
	private double navLastX, navLastY, navLastZ;
	/** Chest Stealer, Auto Firework and Hole Filler timers. */
	private int chestStealAt, fireworkNext, fireworkReturnSlot = -1, holeFillAt;
	/** Batch 5 (anarchy modules): break state, Burrow / Bed Aura / Liquid Filler / Chest Aura timers, Anti Void save point. */
	private boolean breakingUsed, breakingActive;
	private int burrowAt, bedAt, bedPhase, bedX, bedY, bedZ, liquidAt, chestAuraAt, voidAt;
	private double groundX, groundY, groundZ;
	private boolean hasGround;

	public Core(Game game, Path configFile) {
		this.game = game;
		this.config = new Config(configFile);
		Log.verbose = on(Module.DEBUG_LOG);
		Log.info("loaded " + Module.values().length + " modules, enabled: " + config.enabled);
	}

	public boolean on(Module m) { return config.enabled.contains(m); }

	public void toggle(Module m) {
		if (!config.enabled.remove(m)) config.enabled.add(m);
		Log.verbose = on(Module.DEBUG_LOG);
		Log.info(m.name() + (on(m) ? " enabled" : " disabled"));
		config.save();
	}

	// ---------------------------------------------------------------- batch 3: anti-cheat bypass

	/** True in Strict mode (2b2t/Grim timing and simulation limits). */
	public boolean strict() { return config.acMode == 0; }

	/** Effective elytra speed: Strict caps at 1.4 b/t, Relaxed keeps its 1.8 b/t zero-gravity flight up to 2.5. */
	public double elytraSpeed() {
		double v = Math.max(0.8, Math.min(2.5, config.elytraSpeed));
		return strict() ? Math.min(v, ELYTRA_STRICT_CAP) : Math.max(v, ELYTRA_RELAXED_DEFAULT);
	}

	/** Ticks between Crystal Aura attack/place actions: 2 in Strict mode, 1 in Relaxed mode by default. */
	public int crystalDelay() { return Math.max(1, Math.min(10, config.crystalDelay)); }

	/** Block placements per tick: 1 in Strict mode, 2 in Relaxed mode. */
	private int placementBudget() { return strict() ? 1 : 2; }

	/** True on 26.3+ servers, which kick when two position packets arrive in the same tick. */
	public boolean critHopMode() { return game.singlePositionPacket(); }

	/** True while the adapter must replace the normal movement packet with the criticals hop packet. */
	public boolean critHopActive() { return critHopPhase > 0; }

	/** Y offset sent this tick during the hop: +0.0625, then +0.04, then 0.0 (back to the real position). */
	public double critHopOffset() { return critHopPhase == 1 ? 0.0625 : critHopPhase == 2 ? 0.04 : 0.0; }

	/** onGround flag for the hop packets: false on the way up and down, real state on the return packet. */
	public boolean critHopOnGround(boolean realOnGround) { return critHopPhase == 3 && realOnGround; }

	/**
	 * Tick-spaced packet mini-hop for 26.3+ servers (one position packet per tick). The normal movement packet carries
	 * +0.0625 on the first tick, +0.04 on the second and 0.0 on the third. At the end of the second tick the server
	 * has seen a 0.0225 block fall off the ground, so the pending aura attack lands as a critical; the third tick
	 * puts the server back on the real position.
	 */
	private void tickCritHop() {
		if (critHopPhase == 0) return;
		critHopTicks++;
		if (critHopPhase == 1) {
			critHopPhase = 2;
		} else if (critHopPhase == 2) {
			critHopPhase = 3;
			int id = critHopTarget;
			critHopTarget = -1;
			if (id < 0 || critHopTicks > 12 || dead || !on(Module.CRITICALS) || !game.attackReady() || !game.alive(id) || !game.canSee(id)) return;
			Ent e = null;
			for (Ent x : entities) if (x.id() == id) { e = x; break; }
			if (e == null) return;
			final int target = id;
			aimed(e.x(), e.y() + (e.kind() == Kind.PLAYER ? 0.9 : 0.8), e.z(), () -> game.attack(target));
		} else {
			critHopPhase = 0;
			critHopTicks = 0;
		}
	}

	/** Starts the tick-spaced hop instead of attacking now when the server allows one position packet per tick. */
	private boolean startCritHop(Ent target) {
		if (!critHopMode() || !on(Module.CRITICALS) || critHopPhase != 0 || !criticalsReady()) return false;
		critHopPhase = 1;
		critHopTarget = target.id();
		critHopTicks = 0;
		return true;
	}

	/** Cycles the anti-cheat mode and follows the matching defaults for elytra speed, velocity and crystal delay. */
	public void cycleAcMode() {
		int old = config.acMode;
		config.acMode = (old + 1) % 2;
		if (Math.abs(config.elytraSpeed - (old == 0 ? ELYTRA_STRICT_DEFAULT : ELYTRA_RELAXED_DEFAULT)) < 1e-6) {
			config.elytraSpeed = config.acMode == 0 ? ELYTRA_STRICT_DEFAULT : ELYTRA_RELAXED_DEFAULT;
		}
		if (config.velocityPercent == (old == 0 ? KB_STRICT_DEFAULT : KB_RELAXED_DEFAULT)) {
			config.velocityPercent = config.acMode == 0 ? KB_STRICT_DEFAULT : KB_RELAXED_DEFAULT;
		}
		config.crystalDelay = config.acMode == 0 ? 2 : 1;
		config.save();
		Log.info("anti-cheat mode: " + AC_MODE_NAMES[config.acMode] + " (elytra " + speedText(config.elytraSpeed)
				+ " b/t, velocity " + config.velocityPercent + "%, crystal delay " + config.crystalDelay + "t)");
	}

	public void setElytraSpeed(double v) {
		config.elytraSpeed = Math.round(Math.max(0.8, Math.min(2.5, v)) * 100.0) / 100.0;
		config.save();
		Log.info("elytra speed: " + speedText(config.elytraSpeed) + " b/t");
	}

	public void setVelocityPercent(int v) {
		config.velocityPercent = Math.max(0, Math.min(100, v));
		config.save();
		Log.info("velocity %: " + config.velocityPercent);
	}

	/** Keeps the configured horizontal share of a knockback packet; vertical stays at 100%. Null drops the packet. */
	public double[] scaleKnockback(double vx, double vy, double vz) {
		if (!on(Module.ANTI_KB)) return new double[]{vx, vy, vz};
		double keep = Math.max(0, Math.min(100, config.velocityPercent)) / 100.0;
		if (keep <= 0) return null;
		return new double[]{vx * keep, vy, vz * keep};
	}

	/** One or two decimals, for example 1.35 or 1.8. */
	public static String speedText(double v) {
		return Math.abs(v * 10 - Math.rint(v * 10)) < 1e-9 ? String.format(Locale.ROOT, "%.1f", v) : String.format(Locale.ROOT, "%.2f", v);
	}

	public int accent() {
		long t = System.currentTimeMillis();
		if (config.color == 0) {
			double w = (Math.sin(t / 800.0) + 1) / 2;
			return mix(0x35F2C0, 0xA78BFA, w);
		}
		if (config.color == 1) return java.awt.Color.HSBtoRGB((t % 4000) / 4000f, 0.7f, 1f) & 0xFFFFFF;
		return COLORS[config.color];
	}

	private static int mix(int a, int b, double w) {
		int out = 0;
		for (int s = 0; s <= 16; s += 8) out |= (int) (((a >> s) & 255) * (1 - w) + ((b >> s) & 255) * w) << s;
		return out;
	}

	public boolean isFriend(String name) { return config.friends.contains(name); }

	/** Used by the glow mixins. */
	public boolean glows(Kind kind, String name) {
		return switch (kind) {
			case PLAYER -> isFriend(name) ? on(Module.FRIEND_GLOW) : on(Module.PLAYER_GLOW);
			case HOSTILE -> on(Module.HOSTILE_GLOW);
			case PASSIVE -> on(Module.PASSIVE_GLOW);
			case ITEM -> on(Module.ITEM_GLOW);
			default -> false;
		};
	}

	public int glowColor(Kind kind, String name) {
		return switch (kind) {
			case PLAYER -> isFriend(name) ? 0x55FF55 : accent();
			case HOSTILE -> 0xFF5C5C;
			case PASSIVE -> 0x6EC6FF;
			default -> 0xFFD166;
		};
	}

	/** Inventory as of this tick, so the HUD does not rebuild it every frame. */
	public Item item(int slot) { return inv[slot] == null ? Item.EMPTY : inv[slot]; }

	private void snapshot() { for (int i = 0; i <= 40; i++) inv[i] = game.item(i); }

	public int count(String id) {
		int n = 0;
		for (int i = 0; i <= 40; i++) if (item(i).id().equals(id)) n += item(i).count();
		return n;
	}

	public int freeSlots() {
		int n = 0;
		for (int i = 0; i < 36; i++) if (item(i).empty()) n++;
		return n;
	}

	public double distance(double x, double y, double z) {
		return Math.sqrt(Math.pow(x - game.x(), 2) + Math.pow(y - game.y(), 2) + Math.pow(z - game.z(), 2));
	}

	public Collection<Ent> logoutSpots() { return logouts.values(); }
	public long sessionSeconds() { return (System.currentTimeMillis() - started) / 1000; }
	public String clock() { return String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute()); }

	public void tick() {
		safe("reconnect", this::autoReconnect);
		if (!game.inWorld()) {
			leftWorld();
			return;
		}
		ticks++;
		swappedThisTick = false;
		placedThisTick = 0;
		elytraControl = false;
		safe("crit_hop", () -> { tickCritHop(); return true; });
		safe("snapshot", () -> { snapshot(); return true; });
		safe("world", this::updateWorld);
		safe("death", this::updateDeath);
		if (safe("disconnect", this::safetyDisconnect)) return;
		safe("inventory", this::inventory);
		safe("eat", this::autoEat);
		safe("xp", this::autoXp);
		// One attack per tick: Player Aura goes first, then Mob Aura if no player was hit.
		if (!safe("player_aura", this::playerAura)) safe("aura", this::mobAura);
		safe("crystal_aura", this::crystalAura);
		safe("surround", this::surround);
		safe("ping", () -> { pingTick(); return true; });
		safe("fast_place", () -> { if (on(Module.FAST_PLACE)) game.fastPlace(); return true; });
		safe("nofall", this::noFall);
		safe("jesus", this::jesus);
		safe("step", this::step);
		safe("auto_tool", this::autoTool);
		safe("scaffold", this::scaffold);
		safe("auto_trap", this::autoTrap);
		safe("self_trap", this::selfTrap);
		safe("hole_filler", this::holeFiller);
		safe("trail", () -> { trailTick(); return true; });
		if (ticks % 10 == 0) safe("holes", () -> { scanHoles(); return true; });
		boolean holdGravity = safe("flight", this::flight);
		holdGravity |= safe("elytra_fly", this::elytraFly);
		holdGravity |= safe("packet_fly", this::packetFly);
		holdGravity |= safe("freecam", this::freecam);
		if (holdGravity) {
			if (!gravityHeld) {
				game.setNoGravity(true);
				gravityHeld = true;
			}
		} else if (gravityHeld) {
			game.setNoGravity(false);
			gravityHeld = false;
		}
		safe("movement", this::movement);
		safe("navigator", () -> { navigator(); return true; });
		safe("auto_firework", () -> { autoFirework(); return true; });
		safe("trigger_bot", this::triggerBot);
		safe("chest_stealer", () -> { chestStealer(); return true; });
		breakingUsed = false;
		safe("nuker", this::nuker);
		safe("auto_city", this::autoCity);
		safe("fast_break", this::fastBreak);
		safe("anti_trap", this::antiTrap);
		safe("burrow", this::burrow);
		safe("blocker", this::blocker);
		safe("auto_web", this::autoWeb);
		safe("bed_aura", this::bedAura);
		safe("liquid_filler", this::liquidFiller);
		safe("auto_bow_release", this::autoBowRelease);
		safe("anti_void", this::antiVoid);
		safe("chest_aura", this::chestAura);
		if (!breakingUsed && breakingActive) {
			breakingActive = false;
			game.stopBreaking();
		}
		safe("xray", () -> {
			if (xrayApplied != on(Module.XRAY)) {
				xrayApplied = on(Module.XRAY);
				game.reloadChunks();
			}
			return true;
		});
		safe("visuals", this::visuals);
		if (ticks == 600 && entities.stream().anyMatch(e -> glows(e.kind(), e.name())) && !glowHookRan) {
			Log.info("WARNING: glow hook never ran. Highlighting mixin did not apply on this version.");
		}
		if (ticks % 200 == 0) Log.debug("entities=" + entities.size() + " blockEntities=" + blocks.size()
				+ " players=" + players.size() + " speed=" + String.format(Locale.ROOT, "%.1f", speed)
				+ " glowHook=" + glowHookRan + " colorHook=" + colorHookRan);
	}

	private interface Step { boolean run(); }

	/** One broken feature must not take the rest down with it. */
	private boolean safe(String name, Step step) {
		try {
			return step.run();
		} catch (Throwable t) {
			Log.error(name, t);
			return false;
		}
	}

	private void leftWorld() {
		if (ticks == 0) return;
		for (Key k : held) safe("release", () -> { game.setDown(k, false); return true; });
		held.clear();
		if (noClipHeld) { game.setNoClip(false); noClipHeld = false; }
		freecamActive = false;
		// stepHeight needs a local player: after a disconnect me() is null, so only restore it while still in a world.
		if (game.inWorld() && Math.abs(game.stepHeight() - 0.6f) > 1e-4f) game.setStepHeight(0.6f);
		autoToolSlot = -1;
		placedThisTick = 0;
		kbTicks = 0;
		crystalAttackAt = crystalPlaceAt = 0;
		xpNextUse = 0;
		critHopPhase = 0;
		critHopTarget = -1;
		critHopTicks = 0;
		trail.clear();
		holes.clear();
		newChunks.clear();
		if (savedFov > 0) game.setFov(savedFov);
		savedFov = -1;
		entities = List.of();
		blocks = List.of();
		players.clear();
		logouts.clear();
		ticks = 0;
		lastTotems = -1;
		dead = eating = nightVision = false;
		throwingXp = xpActive = surroundHasCenter = surroundReturnSet = false;
		xpReturnSlot = -1;
		elytraControl = false;
		packetFlyActive = false;
		packetFlyNoClip = false;
		pingReplies.clear();
		navHasTarget = false;
		navKeysHeld = false;
		navPath.clear();
		fireworkNext = 0;
		fireworkReturnSlot = -1;
		chestStealAt = 0;
		holeFillAt = 0;
		burrowAt = bedAt = liquidAt = chestAuraAt = voidAt = 0;
		bedPhase = 0;
		breakingUsed = breakingActive = false;
		hasGround = false;
		gravityHeld = false;
		lastHealth = -1;
		travelled = topSpeed = fall = 0;
		Arrays.fill(inv, null);
		lockedYaw = Float.NaN;
	}

	private boolean updateWorld() {
		if (!game.dimension().equals(lastDimension)) {
			lastDimension = game.dimension();
			players.clear();
			logouts.clear();
			lastX = game.x();
			lastZ = game.z();
		}
		speed = Math.hypot(game.x() - lastX, game.z() - lastZ) * 20;
		// Ignore teleports and the first tick.
		if (ticks > 1 && speed < 200) {
			travelled += speed / 20;
			topSpeed = Math.max(topSpeed, speed);
			fall = (lastY - game.y()) * 20;
		}
		lastY = game.y();
		if (lastHealth - game.health() >= 6) {
			lastHit = lastHealth - game.health();
			hitAt = System.currentTimeMillis();
		}
		lastHealth = game.health();
		lastX = game.x();
		lastZ = game.z();
		if (ticks % 5 == 1) {
			List<Ent> list = new ArrayList<>(game.entities());
			list.sort(Comparator.comparingDouble((Ent e) -> distance(e.x(), e.y(), e.z())));
			entities = list;
			Map<String, Ent> now = new HashMap<>();
			for (Ent e : list) if (e.kind() == Kind.PLAYER) now.put(e.uuid(), e);
			List<String> fresh = new ArrayList<>();
			now.forEach((id, e) -> {
				if (!players.containsKey(id)) fresh.add(e.name());
				logouts.remove(id);
			});
			// A player vanishing close by has likely logged out; far away they just left range.
			players.forEach((id, e) -> {
				if (!now.containsKey(id) && distance(e.x(), e.y(), e.z()) < 40) logouts.put(id, e);
			});
			if (!fresh.isEmpty() && on(Module.PLAYER_ALERT)) {
				game.message("Player in range: " + fresh.get(0) + (fresh.size() > 1 ? " +" + (fresh.size() - 1) : ""), false);
			}
			players.clear();
			players.putAll(now);
		}
		if (ticks % 20 == 1) {
			blocks = on(Module.STORAGE_FINDER) || on(Module.SPAWNER_FINDER)
					|| config.enabled.stream().anyMatch(m -> m.tab == Module.Tab.WORLD && (m.name().endsWith("_FINDER") || m == Module.BASE_DETECTOR))
					? game.blockEntities(game.renderDistance()) : List.of();
		}
		return false;
	}

	private boolean updateDeath() {
		boolean now = game.health() <= 0;
		if (now && !dead) {
			config.points.put("death", here());
			config.save();
			Log.info("death recorded at " + config.points.get("death"));
		}
		if (now && on(Module.AUTO_RESPAWN) && ticks % 20 == 0) game.respawn();
		dead = now;
		return false;
	}

	private String here() {
		return (int) Math.floor(game.x()) + " " + (int) Math.floor(game.y()) + " " + (int) Math.floor(game.z()) + " " + game.dimension();
	}

	public void setWaypoint() {
		if (!game.inWorld() || !on(Module.WAYPOINTS)) return;
		config.points.put("waypoint", here());
		config.save();
		game.message("Waypoint set", true);
	}

	public void toggleFriend() {
		Ent nearest = entities.stream().filter(e -> e.kind() == Kind.PLAYER).findFirst().orElse(null);
		if (nearest == null) return;
		if (!config.friends.remove(nearest.name())) config.friends.add(nearest.name());
		config.save();
		game.message((isFriend(nearest.name()) ? "Added friend " : "Removed friend ") + nearest.name(), false);
	}

	private boolean safetyDisconnect() {
		if (dead || game.invulnerable()) return false;
		String reason = null;
		if (on(Module.AUTO_DISCONNECT) && game.health() <= config.disconnectHealth) {
			toggle(Module.AUTO_DISCONNECT);
			reason = "Low health. 'Disconnect: Low HP' is now off.";
		} else if (on(Module.NO_TOTEM_LOG) && count("minecraft:totem_of_undying") == 0) {
			toggle(Module.NO_TOTEM_LOG);
			reason = "No totems left. 'Disconnect: No Totem' is now off.";
		} else if (on(Module.PLAYER_DISCONNECT)) {
			Ent s = entities.stream().filter(e -> e.kind() == Kind.PLAYER && !isFriend(e.name())).findFirst().orElse(null);
			if (s != null) {
				toggle(Module.PLAYER_DISCONNECT);
				reason = s.name() + " came into range. 'Disconnect: Stranger' is now off.";
			}
		}
		if (reason == null) return false;
		Log.info("disconnecting: " + reason);
		game.disconnect("QuantzMod: " + reason);
		return true;
	}

	/** One inventory action per tick, so swap packets never pile up. */
	private void quickSwap(int from, int to) {
		game.swap(from, to);
		swappedThisTick = true;
	}

	private boolean inventory() {
		int totems = count("minecraft:totem_of_undying");
		if (on(Module.TOTEM_POP) && lastTotems > totems && !game.screenOpen()) {
			game.message("Totem used or moved. " + totems + " left", false);
		}
		lastTotems = totems;
		if (game.screenOpen() || dead || ticks % 2 != 0 || swappedThisTick || throwingXp) return false;
		if (on(Module.AUTO_ARMOR) && !eating && autoArmor()) return false;
		if (on(Module.AUTO_TOTEM) && !game.invulnerable() && !game.item(40).id().equals("minecraft:totem_of_undying")) {
			for (int i = 0; i < 36; i++) {
				if (game.item(i).id().equals("minecraft:totem_of_undying")) {
					Log.debug("auto totem from slot " + i);
					quickSwap(i, 40);
					return false; // one inventory action per tick
				}
			}
		}
		if (on(Module.HOTBAR_TOTEM) && game.item(40).id().equals("minecraft:totem_of_undying")) {
			boolean spare = false;
			for (int i = 0; i < 9; i++) spare |= game.item(i).id().equals("minecraft:totem_of_undying");
			// Only fill an empty hotbar slot, never displace something you placed.
			for (int to = 8; !spare && to >= 0; to--) {
				if (!game.item(to).empty()) continue;
				for (int i = 9; i < 36; i++) {
					if (game.item(i).id().equals("minecraft:totem_of_undying")) {
						quickSwap(i, to);
						return false;
					}
				}
				break;
			}
		}
		if (on(Module.HOTBAR_REFILL) && !eating) {
			int slot = game.selectedSlot();
			Item held = game.item(slot);
			if (!held.empty() && held.max() == 0 && held.count() <= 8) {
				int best = -1, bestCount = held.count();
				for (int i = 9; i < 36; i++) {
					Item other = game.item(i);
					if (other.id().equals(held.id()) && other.count() > bestCount) {
						best = i;
						bestCount = other.count();
					}
				}
				if (best >= 0) {
					Log.debug("refill " + held.id() + " from slot " + best);
					quickSwap(best, slot);
					return false;
				}
			}
		}
		if (on(Module.AUTO_REFILL_ROCKETS) && refillHotbar("firework rockets", i -> i.id().equals("minecraft:firework_rocket"))) return false;
		if (on(Module.AUTO_REFILL_PEARLS) && refillHotbar("ender pearls", i -> i.id().equals("minecraft:ender_pearl"))) return false;
		if (on(Module.AUTO_REFILL_GAPS) && refillHotbar("golden apples", i -> i.id().endsWith("golden_apple"))) return false;
		if (on(Module.AUTO_REFILL_FOOD) && refillHotbar("food", Item::food)) return false;
		if (on(Module.AUTO_REFILL_XP) && refillHotbar("xp bottles", i -> i.id().equals("minecraft:experience_bottle"))) return false;
		if (on(Module.AUTO_REFILL_ECHEST) && refillHotbar("ender chests", i -> i.id().equals("minecraft:ender_chest"))) return false;
		if (on(Module.AUTO_REFILL_OBSIDIAN) && refillHotbar("obsidian", i -> i.id().equals("minecraft:obsidian"))) return false;
		return false;
	}

	/**
	 * Keeps a full stack of a wanted item in the hotbar. It fills an empty hotbar slot, or
	 * swaps the smallest matching hotbar stack with a larger one from the main inventory.
	 * A full hotbar without the item is left alone, so placed items are never displaced.
	 */
	private boolean refillHotbar(String label, java.util.function.Predicate<Item> wanted) {
		int low = -1, lowCount = Integer.MAX_VALUE;
		int sel = game.selectedSlot();
		if (sel >= 0 && sel < 9 && wanted.test(game.item(sel))) {
			low = sel;
			lowCount = game.item(sel).count();
		}
		for (int i = 0; i < 9; i++) {
			Item it = game.item(i);
			if (wanted.test(it) && it.count() < lowCount) {
				low = i;
				lowCount = it.count();
			}
		}
		if (low < 0) {
			for (int i = 8; i >= 0; i--) {
				if (game.item(i).empty()) {
					low = i;
					lowCount = 0;
					break;
				}
			}
			if (low < 0) return false;
		}
		int best = -1, bestCount = lowCount;
		for (int i = 9; i < 36; i++) {
			Item it = game.item(i);
			if (wanted.test(it) && it.count() > bestCount) {
				best = i;
				bestCount = it.count();
			}
		}
		if (best < 0) return false;
		Log.debug("auto refill " + label + " from slot " + best + " to hotbar slot " + low);
		quickSwap(best, low);
		return true;
	}

	private static boolean isGapple(String id) {
		return id.equals("minecraft:enchanted_golden_apple") || id.equals("minecraft:golden_apple");
	}

	/** Lower is better: enchanted golden apple first, then golden apple, then -1 (not a gapple). */
	private static int gappleRank(Item i) {
		if (i.id().equals("minecraft:enchanted_golden_apple")) return 0;
		if (i.id().equals("minecraft:golden_apple")) return 1;
		return -1;
	}

	/** Lower is better. Unsafe foods and golden apples return -1. Other modded food is allowed last. */
	private static int foodRank(Item i) {
		if (!i.food() || UNSAFE_FOOD.contains(i.id())) return -1;
		String id = i.id().startsWith("minecraft:") ? i.id().substring(10) : i.id();
		for (int k = 0; k < FOOD_ORDER.length; k++) if (FOOD_ORDER[k].equals(id)) return k;
		return FOOD_ORDER.length;
	}

	/** Best slot in [from, to) by rank, or -1. The selected slot wins ties when it is inside the range. */
	private int bestSlot(int from, int to, ToIntFunction<Item> rank) {
		int best = -1, bestRank = Integer.MAX_VALUE;
		int sel = game.selectedSlot();
		if (sel >= from && sel < to) {
			int r = rank.applyAsInt(game.item(sel));
			if (r >= 0) {
				best = sel;
				bestRank = r;
			}
		}
		for (int i = from; i < to; i++) {
			int r = rank.applyAsInt(game.item(i));
			if (r >= 0 && r < bestRank) {
				best = i;
				bestRank = r;
			}
		}
		return best;
	}

	/** Moves a wanted item from the main inventory into the selected hotbar slot. */
	private int pullToHotbar(ToIntFunction<Item> rank) {
		if (swappedThisTick) return -1;
		int from = bestSlot(9, 36, rank);
		if (from < 0) return -1;
		int to = game.selectedSlot();
		if (to < 0 || to > 8) return -1;
		Log.debug("auto eat: move " + game.item(from).id() + " from slot " + from + " to slot " + to);
		quickSwap(from, to);
		return to;
	}

	private boolean autoEat() {
		boolean free = !dead && !game.screenOpen() && !game.invulnerable();
		boolean wantGapple = free && on(Module.AUTO_GAPPLE) && game.health() <= 10;
		boolean wantFood = free && on(Module.AUTO_EAT) && game.food() <= 14;
		eating = false;
		if (!wantGapple && !wantFood) return false;
		ToIntFunction<Item> rank = Core::gappleRank;
		if (wantGapple) {
			int slot = bestSlot(0, 9, rank);
			if (slot < 0) slot = pullToHotbar(rank);
			if (slot < 0 && wantFood) {
				// No golden apple left: eat normal food instead.
				rank = Core::foodRank;
				slot = bestSlot(0, 9, rank);
				if (slot < 0) slot = pullToHotbar(rank);
			}
			if (slot >= 0) {
				if (game.selectedSlot() != slot) game.selectSlot(slot);
				eating = rank.applyAsInt(game.item(game.selectedSlot())) >= 0;
			}
			return false;
		}
		rank = Core::foodRank;
		int slot = bestSlot(0, 9, rank);
		if (slot < 0) slot = pullToHotbar(rank);
		if (slot >= 0) {
			if (game.selectedSlot() != slot) game.selectSlot(slot);
			eating = rank.applyAsInt(game.item(game.selectedSlot())) >= 0;
		}
		return false;
	}

	/** Hotbar score of a melee weapon: swords beat axes of the same material. */
	private static int weaponScore(String id) {
		if (id.equals("minecraft:mace")) return 56;
		if (!id.endsWith("_sword") && !id.endsWith("_axe")) return -1;
		int mat = id.startsWith("minecraft:netherite_") ? 6 : id.startsWith("minecraft:diamond_") ? 5
				: id.startsWith("minecraft:iron_") ? 4 : id.startsWith("minecraft:stone_") ? 3
				: id.startsWith("minecraft:golden_") ? 2 : id.startsWith("minecraft:wooden_") ? 1 : 2;
		return mat * 10 + (id.endsWith("_sword") ? 5 : 0);
	}

	/** Selects the best sword, axe or mace in the hotbar, if there is one. Returns true when the slot changed. */
	private boolean pickWeapon() {
		int best = -1, score = weaponScore(game.item(game.selectedSlot()).id());
		if (score >= 0) best = game.selectedSlot();
		for (int i = 0; i < 9; i++) {
			int s = weaponScore(game.item(i).id());
			if (s > score) {
				score = s;
				best = i;
			}
		}
		if (best < 0 || best == game.selectedSlot()) return false;
		game.selectSlot(best);
		return true;
	}

	/** Hits the nearest non-friend player inside real attack reach and in line of sight. */
	private boolean playerAura() {
		if (!on(Module.PLAYER_AURA) || dead || eating || throwingXp || game.screenOpen() || !game.attackReady() || critHopPhase != 0) return false;
		double range = Math.max(1.0, game.attackRange());
		double best = range * range;
		Ent target = null;
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.PLAYER || isFriend(e.name())) continue;
			double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
			double d = dx * dx + dy * dy + dz * dz;
			if (d <= best && game.canSee(e.id())) {
				best = d;
				target = e;
			}
		}
		if (target == null) return false;
		// The server learns about a hotbar change on the next tick, so wait one tick before the hit.
		if (on(Module.PLAYER_WEAPON) && pickWeapon()) return true;
		if (startCritHop(target)) return true;
		final Ent hit = target;
		aimed(hit.x(), hit.y() + 0.9, hit.z(), () -> game.attack(hit.id()));
		return true;
	}

	/** Hits the nearest hostile mob inside real attack reach and in line of sight. Player Aura is separate. */
	private boolean mobAura() {
		if (!on(Module.MOB_AURA) || dead || eating || throwingXp || game.screenOpen() || !game.attackReady() || critHopPhase != 0) return false;
		double range = Math.max(1.0, game.attackRange());
		double best = range * range;
		Ent target = null;
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.HOSTILE) continue;
			// Leave neutral-until-provoked mobs alone.
			if (e.type().endsWith("enderman") || e.type().endsWith("piglin")) continue;
			double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
			double d = dx * dx + dy * dy + dz * dz;
			if (d <= best && game.canSee(e.id())) {
				best = d;
				target = e;
			}
		}
		if (target == null) return false;
		// The server learns about a hotbar change on the next tick, so wait one tick before the hit.
		if (on(Module.AUTO_WEAPON) && pickWeapon()) return true;
		if (startCritHop(target)) return true;
		final Ent hit = target;
		aimed(hit.x(), hit.y() + 0.8, hit.z(), () -> game.attack(hit.id()));
		return true;
	}

	private static boolean isXpBottle(Item i) {
		return i.id().equals("minecraft:experience_bottle");
	}

	/** Throws XP bottles while worn armor is under 95%, after one piece dropped under 85%. */
	private boolean autoXp() {
		if (!on(Module.AUTO_XP)) {
			if (xpActive) xpStop();
			return false;
		}
		if (dead || game.screenOpen()) {
			if (xpActive) xpStop();
			throwingXp = false;
			return false;
		}
		double low = 1.0, need = 1.0;
		boolean armor = false;
		for (int i = 36; i <= 39; i++) {
			Item a = game.item(i);
			if (a.count() <= 0 || a.max() <= 0) continue;
			armor = true;
			double frac = (double) a.left() / a.max();
			low = Math.min(low, frac);
			if (frac < 0.95) need = Math.min(need, frac);
		}
		if (!armor) {
			if (xpActive) xpStop();
			return false;
		}
		if (!xpActive && low >= 0.85) return false;
		if (xpActive && need >= 0.95) {
			xpStop();
			return false;
		}
		if (eating) {
			throwingXp = false;
			return false;
		}
		int slot = -1;
		if (isXpBottle(game.item(game.selectedSlot()))) slot = game.selectedSlot();
		else for (int i = 0; i < 9; i++) if (isXpBottle(game.item(i))) { slot = i; break; }
		if (slot < 0) {
			int from = -1;
			for (int i = 9; i < 36 && from < 0; i++) if (isXpBottle(game.item(i))) from = i;
			if (from < 0) {
				// Out of bottles: give the slot back and wait for new ones.
				if (xpActive) xpStop();
				return false;
			}
			int empty = -1;
			for (int i = 8; i >= 0; i--) if (game.item(i).empty()) { empty = i; break; }
			if (empty < 0 || swappedThisTick) return false;
			if (!xpActive) xpBegin();
			Log.debug("auto xp: move experience bottle from slot " + from + " to slot " + empty);
			quickSwap(from, empty);
			return false;
		}
		if (!xpActive) xpBegin();
		if (game.selectedSlot() != slot) {
			// The server learns about the slot change on the next tick; start throwing after that.
			game.selectSlot(slot);
			throwingXp = false;
			return false;
		}
		throwingXp = true;
		if (ticks < xpNextUse) return false;
		xpNextUse = ticks + XP_THROW_INTERVAL;
		// Silent server-side look down: the use packet carries pitch 90, the visual camera stays put.
		float yaw = game.yaw(), pitch = game.pitch();
		game.setPitch(90f);
		try {
			game.useItem(false);
		} finally {
			game.setPitch(pitch);
			game.silentRotate(yaw, pitch);
		}
		return false;
	}

	private void xpBegin() {
		xpActive = true;
		xpReturnSlot = game.selectedSlot();
		xpNextUse = 0;
	}

	/** Stops throwing XP bottles and gives back the hotbar slot. */
	private void xpStop() {
		throwingXp = false;
		if (!xpActive) return;
		xpActive = false;
		if (xpReturnSlot >= 0 && game.selectedSlot() != xpReturnSlot) game.selectSlot(xpReturnSlot);
		xpReturnSlot = -1;
	}

	/** True when a crystal hit stays under the self-damage cap and cannot kill us at the current health. */
	private boolean selfSafe(double selfDamage) {
		return selfDamage <= CRYSTAL_SELF_MAX && selfDamage < game.health() - 2.0;
	}

	/** Raw End Crystal explosion damage estimate in health points at this distance, open exposure. */
	static double crystalDamage(double dist) {
		double q = 12.0; // End Crystal: power 6, so the blast diameter is 12 blocks
		if (dist >= q) return 0;
		double impact = (1.0 - dist / q) * CRYSTAL_EXPOSURE;
		return (impact * impact + impact) / 2.0 * 7.0 * q + 1.0;
	}

	/** Best estimated damage this crystal point deals to a non-friend player who is closer to it than we are. */
	private double crystalTargetDamage(double cx, double cy, double cz, double selfDist) {
		double best = 0;
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.PLAYER || isFriend(e.name()) || !game.alive(e.id())) continue;
			double d = Math.sqrt((e.x() - cx) * (e.x() - cx) + (e.y() - cy) * (e.y() - cy) + (e.z() - cz) * (e.z() - cz));
			if (d < selfDist) best = Math.max(best, crystalDamage(d));
		}
		return best;
	}

	/** Strict raycast line of sight to the crystal bounding box; Relaxed keeps the entity check only. */
	private boolean crystalVisible(Ent e) {
		if (!game.canSee(e.id())) return false;
		if (!strict()) return true;
		double[][] pts = {{0, 0.5, 0}, {0.6, 0.9, 0}, {-0.6, 0.9, 0}, {0, 0.9, 0.6}, {0, 0.9, -0.6}, {0, 0.15, 0}};
		for (double[] p : pts) if (game.lineOfSight(e.x() + p[0], e.y() + p[1], e.z() + p[2])) return true;
		return false;
	}

	/**
	 * Attacks End Crystals near non-friend players when the hit is strong for them and safe for us.
	 * With an End Crystal in the main hand or offhand it also places one on obsidian or bedrock next to a target.
	 * Strict mode: raycast line of sight, silent aim and a configurable tick delay between actions.
	 */
	private boolean crystalAura() {
		if (!on(Module.CRYSTAL_AURA) || dead || eating || throwingXp || game.screenOpen()) return false;
		double reach = Math.max(1.0, game.attackRange());
		if (ticks >= crystalAttackAt) {
			double best = reach * reach;
			Ent hit = null;
			for (Ent e : game.entities()) {
				if (!e.type().equals("minecraft:end_crystal")) continue;
				double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
				double d2 = dx * dx + dy * dy + dz * dz;
				if (d2 > best || !crystalVisible(e)) continue;
				double selfDist = Math.sqrt(d2);
				if (!selfSafe(crystalDamage(selfDist))) continue;
				if (crystalTargetDamage(e.x(), e.y(), e.z(), selfDist) < CRYSTAL_TARGET_MIN) continue;
				best = d2;
				hit = e;
			}
			if (hit != null) {
				final Ent crystal = hit;
				aimed(crystal.x(), crystal.y() + 0.5, crystal.z(), () -> game.attack(crystal.id()));
				crystalAttackAt = ticks + crystalDelay();
				Log.debug("crystal aura: attack crystal " + crystal.id());
				return true;
			}
		}
		if (ticks < crystalPlaceAt || placedThisTick >= placementBudget()) return false;
		boolean mainCrystal = game.item(game.selectedSlot()).id().equals("minecraft:end_crystal");
		boolean offCrystal = game.item(40).id().equals("minecraft:end_crystal");
		if (!mainCrystal && !offCrystal) return false;
		double blockRange = Math.max(1.0, game.blockRange());
		int bestX = 0, bestY = 0, bestZ = 0;
		double bestDamage = 0;
		for (Ent p : game.entities()) {
			if (p.kind() != Kind.PLAYER || isFriend(p.name()) || !game.alive(p.id()) || !game.canSee(p.id())) continue;
			if (distance(p.x(), p.y(), p.z()) > blockRange + 2.5) continue;
			int px = (int) Math.floor(p.x()), py = (int) Math.floor(p.y()), pz = (int) Math.floor(p.z());
			for (int dy = -1; dy <= 1; dy++) for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
				int x = px + dx, y = py + dy, z = pz + dz;
				String id = game.blockAt(x, y, z);
				if (!id.equals("minecraft:obsidian") && !id.equals("minecraft:bedrock")) continue;
				if (!replaceable(game.blockAt(x, y + 1, z)) || !game.crystalSpaceFree(x, y, z)) continue;
				double cx = x + 0.5, cy = y + 1, cz = z + 0.5;
				double sdx = cx - game.x(), sdy = cy - game.y(), sdz = cz - game.z();
				double selfDist = Math.sqrt(sdx * sdx + sdy * sdy + sdz * sdz);
				if (selfDist > blockRange || !selfSafe(crystalDamage(selfDist))) continue;
				if (strict() && !game.lineOfSight(cx, cy, cz)) continue;
				double dmg = crystalTargetDamage(cx, cy, cz, selfDist);
				if (dmg >= CRYSTAL_TARGET_MIN && dmg > bestDamage) {
					bestDamage = dmg;
					bestX = x;
					bestY = y;
					bestZ = z;
				}
			}
		}
		if (bestDamage <= 0) return false;
		final int fx = bestX, fy = bestY, fz = bestZ;
		final boolean off = !mainCrystal;
		Log.debug("crystal aura: place on " + fx + " " + fy + " " + fz + " (target damage ~"
				+ String.format(Locale.ROOT, "%.1f", bestDamage) + ")");
		crystalPlaceAt = ticks + crystalDelay();
		placedThisTick++;
		aimed(fx + 0.5, fy + 1.0, fz + 0.5, () -> {
			game.useOn(fx, fy, fz, Face.UP, off);
			game.swingHand(off);
		});
		return true;
	}

	private static boolean replaceable(String id) {
		return REPLACEABLE.contains(id);
	}

	/** Places obsidian into the four foot-level blocks around the player. Switches off on a jump or a step out. */
	private boolean surround() {
		if (!on(Module.SURROUND)) {
			surroundStop();
			return false;
		}
		if (dead || game.screenOpen() || eating || throwingXp) return false;
		int bx = (int) Math.floor(game.x()), by = (int) Math.floor(game.y()), bz = (int) Math.floor(game.z());
		if (!surroundHasCenter) {
			surroundX = bx;
			surroundY = by;
			surroundZ = bz;
			surroundHasCenter = true;
		}
		if (!game.onGround() || bx != surroundX || by != surroundY || bz != surroundZ) {
			Log.debug("surround: off (" + (game.onGround() ? "left the hole" : "jumped") + ")");
			toggle(Module.SURROUND);
			surroundStop();
			return false;
		}
		int slot = -1;
		if (game.item(game.selectedSlot()).id().equals("minecraft:obsidian")) slot = game.selectedSlot();
		else for (int i = 0; i < 9; i++) if (game.item(i).id().equals("minecraft:obsidian")) { slot = i; break; }
		if (slot < 0) {
			int from = -1;
			for (int i = 9; i < 36 && from < 0; i++) if (game.item(i).id().equals("minecraft:obsidian")) from = i;
			if (from < 0) return false;
			int empty = -1;
			for (int i = 8; i >= 0; i--) if (game.item(i).empty()) { empty = i; break; }
			if (empty < 0 || swappedThisTick) return false;
			Log.debug("surround: move obsidian from slot " + from + " to hotbar slot " + empty);
			quickSwap(from, empty);
			return false;
		}
		if (game.selectedSlot() != slot) {
			if (!surroundReturnSet) {
				surroundReturnSlot = game.selectedSlot();
				surroundReturnSet = true;
			}
			game.selectSlot(slot);
			return false; // the server learns about the slot change on the next tick
		}
		int budget = placementBudget();
		boolean placed = false;
		for (int[] off : SIDES) {
			if (placedThisTick >= budget) break;
			int tx = bx + off[0], ty = by, tz = bz + off[1];
			if (placeAgainst(tx, ty, tz, false)) placed = true;
		}
		return placed;
	}

	private void surroundStop() {
		if (surroundHasCenter) Log.debug("surround: off");
		surroundHasCenter = false;
		if (surroundReturnSet) {
			surroundReturnSet = false;
			if (game.inWorld() && !game.screenOpen()) game.selectSlot(surroundReturnSlot);
		}
	}

	/** Creative-style velocity flight: WASD + yaw at the configured speed, Jump up, Sneak down, hover otherwise. */
	private boolean flight() {
		if (!on(Module.FLIGHT) || dead || game.screenOpen() || eating || throwingXp || game.fallFlying()) return false;
		double speed = config.flightSpeed;
		double forward = (game.isDown(Key.FORWARD) ? 1 : 0) - (game.isDown(Key.BACK) ? 1 : 0);
		double strafe = (game.isDown(Key.RIGHT) ? 1 : 0) - (game.isDown(Key.LEFT) ? 1 : 0);
		double yaw = Math.toRadians(game.yaw());
		double sin = Math.sin(yaw), cos = Math.cos(yaw);
		double dx = -forward * sin - strafe * cos;
		double dz = forward * cos - strafe * sin;
		double len = Math.hypot(dx, dz);
		if (len > 1e-6) {
			dx = dx / len * speed;
			dz = dz / len * speed;
		}
		double dy = 0;
		if (game.isDown(Key.JUMP)) dy = FLIGHT_VERTICAL;
		else if (game.isDown(Key.SNEAK)) dy = -FLIGHT_VERTICAL;
		else if (ticks % 20 == 0) dy = -FLIGHT_DROP; // micro-drop: resets the server "flying is not enabled" timer
		game.setVelocity(dx, dy, dz);
		return true;
	}

	/**
	 * Elytra / flight control. It works anywhere, in the air and on the ground: on the ground press Space to lift off
	 * (or jump and use a firework first to glide as usual). W/A/S/D or the arrow keys move along the camera yaw
	 * (level, not where the camera looks up or down), Space goes up, Shift goes down and no key held hovers in
	 * place. While this module steers, the vanilla travel movement is skipped by ElytraPhysicsMixin (glide, air and
	 * ground), so the player stops exactly when no key is held and the camera pitch does not steer. Strict caps the
	 * speed at 1.4 blocks per tick; Relaxed flies at elytraSpeed (1.8 default, up to 2.5) with zero gravity.
	 * Returns true when the gravity override (noGravity) must stay on.
	 */
	private boolean elytraFly() {
		if (!on(Module.ELYTRA_FLY) || dead || game.screenOpen() || swimming) return false;
		double forward = (keyForward() ? 1 : 0) - (keyBack() ? 1 : 0);
		double strafe = (keyRight() ? 1 : 0) - (keyLeft() ? 1 : 0);
		double speed = elytraSpeed();
		double yaw = Math.toRadians(game.yaw());
		double sin = Math.sin(yaw), cos = Math.cos(yaw);
		double dx = -forward * sin - strafe * cos;
		double dz = forward * cos - strafe * sin;
		double len = Math.hypot(dx, dz);
		if (len > 1e-6) {
			dx = dx / len * speed;
			dz = dz / len * speed;
		}
		double dy = 0;
		if (game.isDown(Key.JUMP)) dy = ELYTRA_VERTICAL;
		else if (game.isDown(Key.SNEAK)) dy = -ELYTRA_VERTICAL;
		elytraControl = true;
		game.teleportLocal(game.x() + dx, game.y() + dy, game.z() + dz);
		return true;
	}

	private void hold(Key key, boolean want) {
		if (want) {
			game.setDown(key, true);
			held.add(key);
		} else if (held.remove(key)) {
			game.setDown(key, false);
		}
	}

	// Strict Anti Knockback state: the unit vector of the last knockback impulse and the ticks left to counter it.
	private double kbX, kbZ, kbOver;
	private int kbTicks;

	/**
	 * Strict Anti Knockback never edits the knockback packet: Grim measures the share taken and flags any other
	 * value (AntiKB, AntiExplosion). Vanilla movement input is part of every Grim prediction, so the module
	 * presses the movement keys against the impulse instead: holding the opposite direction in the air cancels
	 * the horizontal knockback the same way a player counter-strafes. Returns true when the counter is armed.
	 */
	public boolean counterKnockback(double ix, double iz) {
		if (!on(Module.ANTI_KB) || !strict() || config.velocityPercent >= 100) return false;
		double len = Math.hypot(ix, iz);
		if (len < 0.05) return false;
		kbX = ix / len;
		kbZ = iz / len;
		// Press until the velocity along the impulse has turned around a little, so the player ends up close to
		// where the knockback caught them instead of drifting with it.
		kbOver = Math.min(0.1, 0.35 * len);
		kbTicks = 45;
		Log.debug("antikb counter ix=" + ix + " iz=" + iz + " over=" + kbOver);
		return true;
	}

	private boolean movement() {
		boolean free = !game.screenOpen() && !dead;
		int kb = 0;
		if (free && kbTicks > 0 && on(Module.ANTI_KB)) {
			double[] v = game.velocity();
			if (v[0] * kbX + v[2] * kbZ <= -kbOver || --kbTicks <= 0) {
				Log.debug("antikb counter stop v=" + v[0] + "," + v[2] + " t=" + kbTicks);
				kbTicks = 0;
			} else {
				// Nearest of the eight movement directions to the direction opposite the impulse.
				double yaw = Math.toRadians(game.yaw());
				double f = -kbX * -Math.sin(yaw) + -kbZ * Math.cos(yaw);
				double l = -kbX * Math.cos(yaw) + -kbZ * Math.sin(yaw);
				if (Math.abs(f) >= 0.4142) kb |= f > 0 ? 1 : 2;
				if (Math.abs(l) >= 0.4142) kb |= l > 0 ? 4 : 8;
				if (kb == 0) {
					if (Math.abs(f) >= Math.abs(l)) kb |= f > 0 ? 1 : 2;
					else kb |= l > 0 ? 4 : 8;
				}
			}
		}
		hold(Key.USE, eating);
		hold(Key.FORWARD, free && (on(Module.AUTO_WALK) || (kb & 1) != 0));
		hold(Key.BACK, free && (kb & 2) != 0);
		hold(Key.LEFT, free && (kb & 4) != 0);
		hold(Key.RIGHT, free && (kb & 8) != 0);
		hold(Key.SPRINT, free && on(Module.AUTO_SPRINT) && (on(Module.AUTO_WALK) || game.isDown(Key.FORWARD)));
		boolean afk = on(Module.ANTI_AFK) && ticks % 600 < 3;
		// Swim: tap jump on alternate ticks so a normal jump is still possible.
		hold(Key.JUMP, free && (on(Module.AUTO_JUMP) || afk || (on(Module.AUTO_SWIM) && swimming && ticks % 2 == 0)));
		hold(Key.SNEAK, free && on(Module.SNEAK_TOGGLE));
		hold(Key.ATTACK, free && !eating && !throwingXp && on(Module.AUTO_MINE));
		if (on(Module.YAW_LOCK)) {
			if (Float.isNaN(lockedYaw)) lockedYaw = Math.round(game.yaw() / 45f) * 45f;
			game.setYaw(lockedYaw);
		} else {
			lockedYaw = Float.NaN;
		}
		return false;
	}

	/** Set each tick by the adapter. */
	public boolean swimming, zooming;


	// ---------------------------------------------------------------- batch 2 modules

	/** True when the next melee hit from the local player should register as a critical strike. */
	public boolean criticalsReady() {
		if (!on(Module.CRITICALS) || dead || !game.onGround() || game.screenOpen() || game.isDown(Key.SNEAK) || game.fallFlying()) return false;
		// Only when the player stands or moves cleanly: no jump/fall push in progress.
		double[] v = game.velocity();
		if (Math.abs(v[1]) > 0.2 || Math.hypot(v[0], v[2]) > 0.7) return false;
		int bx = (int) Math.floor(game.x()), by = (int) Math.floor(game.y()), bz = (int) Math.floor(game.z());
		if (isFluid(game.blockAt(bx, by, bz)) || isFluid(game.blockAt(bx, by + 1, bz))) return false;
		String at = game.blockAt(bx, by, bz);
		return !(at.contains("ladder") || at.contains("vine") || at.contains("scaffolding") || at.contains("web"));
	}

	/** True for particles that No Render should drop: explosions, weather and thick smoke. */
	public static boolean spamParticle(String typeId) {
		if (typeId == null) return false;
		for (String s : SPAM_PARTICLES) if (typeId.contains(s)) return true;
		return false;
	}

	public boolean isShulker(String itemId) {
		return itemId != null && itemId.contains("shulker_box");
	}

	/** Compact 27-slot preview grid of a Shulker Box, drawn next to the open inventory. */
	public void shulkerPeek(Canvas c, List<String> items) {
		if (!on(Module.SHULKER_PEEK)) return;
		int cell = 18, w = 9 * cell + 10, h = 3 * cell + 24;
		int sw = c.screenWidth(), sh = c.screenHeight();
		int x = Math.max(4, Math.min(sw - w - 4, (sw + w) / 2 - 30)), y = Math.max(4, (sh - h) / 2);
		c.fill(x, y, x + w, y + h, 0xF00F111B);
		c.fill(x, y, x + w, y + 1, 0xFF000000 | accent());
		c.fill(x, y + h - 1, x + w, y + h, 0xFF000000 | accent());
		c.fill(x, y, x + 1, y + h, 0xFF000000 | accent());
		c.fill(x + w - 1, y, x + w, y + h, 0xFF000000 | accent());
		c.text("Shulker Peek", x + 6, y + 5, 0xFFF3F5FC);
		for (int i = 0; i < 27; i++) {
			int gx = x + 5 + (i % 9) * cell, gy = y + 20 + (i / 9) * cell;
			c.fill(gx, gy, gx + cell - 2, gy + cell - 2, 0xFF1B1F30);
			String id = i < items.size() ? items.get(i) : "";
			if (id == null || id.isEmpty()) continue;
			String name = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
			int hash = name.hashCode();
			int col = 0xFF000000 | (90 + (hash & 127)) << 16 | (90 + ((hash >> 8) & 127)) << 8 | (90 + ((hash >> 16) & 127));
			c.fill(gx + 1, gy + 1, gx + cell - 3, gy + cell - 3, col);
			String lab = name.substring(0, Math.min(2, name.length())).toUpperCase(Locale.ROOT);
			c.text(lab, gx + (cell - 2 - c.width(lab)) / 2, gy + 4, 0xFF0A0C14);
		}
	}

	private static boolean isFluid(String id) {
		return id.equals("minecraft:water") || id.equals("minecraft:lava") || id.equals("minecraft:flowing_water") || id.equals("minecraft:flowing_lava");
	}

	/** Yaw and pitch from the eye to a world point. */
	private float[] lookAngles(double tx, double ty, double tz) {
		double dx = tx - game.x(), dy = ty - (game.y() + game.eyeHeight()), dz = tz - game.z();
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
		pitch = Math.max(-90f, Math.min(90f, pitch));
		return new float[]{yaw, pitch};
	}

	/**
	 * Aims the server at a point for one action, then puts the real camera look back on the server.
	 * On 26.3+ single-position-packet servers in Strict mode the aim rides inside the one regular movement
	 * packet of the next tick and the action is sent right after it: no extra rotation packets, so the timer
	 * and rotation place checks stay quiet.
	 */
	private void aimed(double tx, double ty, double tz, Runnable action) {
		if (strict() && game.aimTogether()) {
			final int want = game.selectedSlot();
			game.silentUse(tx, ty, tz, () -> {
				int cur = game.selectedSlot();
				if (cur != want) game.selectSlot(want);
				try {
					action.run();
				} finally {
					if (cur != want) game.selectSlot(cur);
				}
			});
			return;
		}
		float[] a = lookAngles(tx, ty, tz);
		game.silentRotate(a[0], a[1]);
		try {
			action.run();
		} finally {
			game.silentRotate(game.yaw(), game.pitch());
		}
	}

	/** True for a block a new block can be placed against: not replaceable and not a fluid. */
	private boolean solidNeighbor(int x, int y, int z) {
		String id = game.blockAt(x, y, z);
		return !replaceable(id) && !isFluid(id);
	}

	private static int[] faceDir(Face f) {
		return switch (f) {
			case DOWN -> new int[]{0, -1, 0};
			case UP -> new int[]{0, 1, 0};
			case NORTH -> new int[]{0, 0, -1};
			case SOUTH -> new int[]{0, 0, 1};
			case WEST -> new int[]{-1, 0, 0};
			case EAST -> new int[]{1, 0, 0};
		};
	}

	/**
	 * Places one block into a replaceable target by clicking an adjacent solid block face.
	 * Aims the server at the clicked face, uses the item, swings the hand, and restores the look.
	 */
	private boolean placeAgainst(int tx, int ty, int tz, boolean offhand) {
		return placeAt(tx, ty, tz, offhand, false);
	}

	/** Like placeAgainst, but with fluid == true a water or lava cell is also a valid target (Liquid Filler). */
	private boolean placeAt(int tx, int ty, int tz, boolean offhand, boolean fluid) {
		String cur = game.blockAt(tx, ty, tz);
		if (!replaceable(cur) && !(fluid && isFluid(cur))) return false;
		double reach = Math.max(1.0, game.blockRange()) - 0.05;
		double ex = game.x(), ey = game.y() + game.eyeHeight(), ez = game.z();
		Face[] faces = {Face.UP, Face.NORTH, Face.SOUTH, Face.WEST, Face.EAST, Face.DOWN};
		for (Face f : faces) {
			int[] d = faceDir(f);
			int nx = tx - d[0], ny = ty - d[1], nz = tz - d[2];
			if (!solidNeighbor(nx, ny, nz)) continue;
			double hx = nx + 0.5 + d[0] * 0.5, hy = ny + 0.5 + d[1] * 0.5, hz = nz + 0.5 + d[2] * 0.5;
			double dist = Math.sqrt((hx - ex) * (hx - ex) + (hy - ey) * (hy - ey) + (hz - ez) * (hz - ez));
			if (dist > reach) continue;
			if (strict() && !game.lineOfSight(hx, hy, hz, nx, ny, nz)) continue;
			final int bx = nx, by = ny, bz = nz;
			final Face face = f;
			final boolean off = offhand;
			aimed(hx, hy, hz, () -> {
				Log.debug("useOn " + bx + " " + by + " " + bz + " face " + face + " slot " + game.selectedSlot() + " item " + game.item(game.selectedSlot()).id());
				game.useOn(bx, by, bz, face, off);
				game.swingHand(off);
			});
			placedThisTick++;
			return true;
		}
		return false;
	}

	private int hotbarSlot(String id) {
		int sel = game.selectedSlot();
		if (sel >= 0 && sel < 9 && game.item(sel).id().equals(id)) return sel;
		for (int i = 0; i < 9; i++) if (game.item(i).id().equals(id)) return i;
		return -1;
	}

	/**
	 * Strict No Fall never spoofs the ground status in mid-air: a 26.4.x server applies the full accumulated
	 * fall distance to any on-ground sync, even one block above the floor, so a late ground sync only kills the
	 * player. Instead it places a water bucket on the ground below as soon as the floor is within bucket reach,
	 * or a cobweb at the feet against a solid neighbor. Relaxed keeps the on-ground status spoof for vanilla.
	 */
	private boolean noFall() {
		if (!on(Module.NO_FALL) || game.fallFlying()) return false;
		if (!strict()) {
			if (game.fallDistance() > 2.5f) game.statusOnly();
			return false;
		}
		if (game.fallDistance() <= 2.0f) return false;
		clutch();
		return false;
	}

	/**
	 * Strict No Fall: water bucket on the ground below, or a cobweb in the cell above the ground against the
	 * ground block. The aim rotation goes out one tick before the use packet, so the use is sent while the
	 * player is still about one tick of falling above the ground: the ground must be up to about 6 blocks
	 * down for the bucket to still reach it on the server.
	 */
	private boolean clutch() {
		if (placedThisTick >= placementBudget()) return false;
		int bx = (int) Math.floor(game.x()), bz = (int) Math.floor(game.z());
		int water = hotbarSlot("minecraft:water_bucket");
		if (water >= 0 || hotbarSlot("minecraft:cobweb") >= 0) {
			double maxGround = Math.max(1.0, game.blockRange()) + 1.0 - game.eyeHeight() + 2.0;
			double ground = game.groundDistance(maxGround);
			if (ground >= 0) {
				int under = (int) Math.floor(game.y() - ground - 1e-3);
				int cell = under + 1;
				if (water >= 0 && game.blockAt(bx, cell, bz).equals("minecraft:air")) {
					int old = game.selectedSlot();
					if (water != old) game.selectSlot(water);
					// Water bucket: the server raycasts along the aim rotation and places the water on the ground block.
					aimed(bx + 0.5, under + 1.0, bz + 0.5, () -> {
						// The Use Item packet carries the player rotation and the server turns the player to it before
						// the raycast, so the aim rotation must be on the player for this call.
						float[] wa = lookAngles(bx + 0.5, under + 1.0, bz + 0.5);
						game.useItemAt(wa[0], wa[1], false);
						game.swingHand(false);
					});
					if (water != old) game.selectSlot(old);
					placedThisTick++;
					Log.debug("no fall: water clutch at " + bx + " " + under + " " + bz);
					return true;
				}
				int web = hotbarSlot("minecraft:cobweb");
				if (web >= 0 && replaceable(game.blockAt(bx, cell, bz))) {
					int old = game.selectedSlot();
					if (web != old) game.selectSlot(web);
					boolean placed = placeAgainst(bx, cell, bz, false);
					if (web != old) game.selectSlot(old);
					if (placed) {
						Log.debug("no fall: cobweb clutch at " + bx + " " + cell + " " + bz);
						return true;
					}
				}
			}
		}
		return false;
	}

	private boolean jesus() {
		if (!on(Module.JESUS) || dead || game.screenOpen() || game.isDown(Key.SNEAK) || game.fallFlying()) return false;
		double x = game.x(), y = game.y(), z = game.z();
		int bx = (int) Math.floor(x), bz = (int) Math.floor(z), feet = (int) Math.floor(y);
		if (!isFluid(game.blockAt(bx, feet, bz))) return false;
		if (isFluid(game.blockAt(bx, feet + 1, bz)) && y - feet > 0.35) return false; // submerged: swim normally
		double[] v = game.velocity();
		double fwd = (game.isDown(Key.FORWARD) ? 1 : 0) - (game.isDown(Key.BACK) ? 1 : 0);
		double str = (game.isDown(Key.LEFT) ? 1 : 0) - (game.isDown(Key.RIGHT) ? 1 : 0);
		double vx = v[0] * 0.6, vz = v[2] * 0.6;
		if (fwd != 0 || str != 0) {
			double len = Math.hypot(fwd, str), speed = game.isDown(Key.SPRINT) ? 0.19 : 0.12;
			fwd /= len;
			str /= len;
			double yaw = Math.toRadians(game.yaw()), sin = Math.sin(yaw), cos = Math.cos(yaw);
			vx = (-sin * fwd + cos * str) * speed;
			vz = (cos * fwd + sin * str) * speed;
		}
		double vy = game.isDown(Key.JUMP) ? 0.2 : 0.05;
		game.setVelocity(vx, vy, vz);
		return false;
	}

	private boolean step() {
		float want = on(Module.STEP) ? 1.0f : 0.6f;
		if (Math.abs(game.stepHeight() - want) > 1e-4f) game.setStepHeight(want);
		return false;
	}

	/**
	 * Bridges while walking: when the player moves on the ground and the floor cell under the feet position is air
	 * (the body already hangs over the edge, feet still above the block top), places the floor block against the
	 * side of the supporting block. A 26.4.x server rejects a block inside the player's own body, so the block
	 * must go in before the feet sink below the floor level. While falling, it places a block directly below the
	 * feet cell against a solid neighbor instead. 1 placement per tick in Strict mode, 2 in Relaxed mode.
	 */
	private boolean scaffold() {
		if (!on(Module.SCAFFOLD) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		if (!(game.isDown(Key.FORWARD) || game.isDown(Key.BACK) || game.isDown(Key.LEFT) || game.isDown(Key.RIGHT))) return false;
		int slot = -1, best = -1;
		for (int i = 0; i < 9; i++) {
			Item it = inv[i];
			if (it == null || it.empty() || !game.blockItem(i) || isFluid(it.id())) continue;
			int rank = it.id().equals("minecraft:obsidian") ? 3 : it.id().equals("minecraft:ender_chest") ? 2 : it.id().equals("minecraft:netherrack") ? 1 : 0;
			if (rank > best) {
				best = rank;
				slot = i;
			}
		}
		if (slot < 0) return false;
		int bx = (int) Math.floor(game.x()), bz = (int) Math.floor(game.z());
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		boolean placed = false;
		if (game.onGround()) {
			int by = (int) Math.floor(game.y() + 0.01) - 1;
			if (placeAgainst(bx, by, bz, false)) {
				placed = true;
				Log.debug("scaffold: bridge block at " + bx + " " + by + " " + bz);
			} else {
				// Bridge ahead: the next cell in the direction of travel, about two ticks before the player gets there,
				// so the block is placed while the server still has the player on the ground.
				// Look two ticks ahead along the direction of travel. The aim rotation goes out with the next tick's
				// movement packet, computed from the eye position of that tick; arming one tick earlier keeps the eye
				// before the target cell, so the aim yaw points forward like the camera instead of backward. Grim
				// predicts the movement input along the packet yaw, so a backward yaw flags Simulation while walking.
				double[] v = game.velocity();
				double vh = Math.hypot(v[0], v[2]);
				double step = Math.min(speed / 20.0, 0.5);
				double lx = vh > 1e-6 ? v[0] / vh : 0, lz = vh > 1e-6 ? v[2] / vh : 0;
				int nx = (int) Math.floor(game.x() + lx * step * 2.1), nz = (int) Math.floor(game.z() + lz * step * 2.1);
				if (Math.abs(nx - bx) <= 1 && Math.abs(nz - bz) <= 1 && (nx == bx) != (nz == bz)
						&& placeAgainst(nx, by, nz, false)) {
					placed = true;
					Log.debug("scaffold: bridge ahead at " + nx + " " + by + " " + nz);
				}
			}
		} else {
			int fy = (int) Math.floor(game.y());
			int under = fy - 1;
			if (placeAgainst(bx, under, bz, false)) {
				placed = true;
				Log.debug("scaffold: block under feet at " + bx + " " + under + " " + bz);
			} else if (game.y() - fy > 0.7 && placeAgainst(bx, fy, bz, false)) {
				placed = true;
				Log.debug("scaffold: block at feet at " + bx + " " + fy + " " + bz);
			}
		}
		if (slot != old) game.selectSlot(old);
		return placed;
	}

	private boolean autoTool() {
		if (!on(Module.AUTO_TOOL) || dead || game.screenOpen() || eating || throwingXp) {
			autoToolSlot = -1;
			return false;
		}
		if (!game.isDown(Key.ATTACK)) {
			if (autoToolSlot >= 0) {
				game.selectSlot(autoToolSlot);
				Log.debug("auto tool: restore slot " + autoToolSlot);
				autoToolSlot = -1;
			}
			return false;
		}
		int[] t = game.targetBlock();
		if (t == null) return false;
		int cur = game.selectedSlot();
		int best = cur;
		double bestSpeed = game.breakSpeed(cur, t[0], t[1], t[2]);
		for (int i = 0; i < 9; i++) {
			if (i == cur || inv[i] == null || inv[i].empty()) continue;
			double sp = game.breakSpeed(i, t[0], t[1], t[2]);
			if (sp > bestSpeed + 0.05) {
				best = i;
				bestSpeed = sp;
			}
		}
		if (best != cur) {
			if (autoToolSlot < 0) autoToolSlot = cur;
			game.selectSlot(best);
		}
		return false;
	}

	private static int armorRank(String id) {
		if (id.startsWith("minecraft:netherite_")) return 6;
		if (id.startsWith("minecraft:diamond_")) return 5;
		if (id.startsWith("minecraft:iron_")) return 4;
		if (id.startsWith("minecraft:chainmail_")) return 3;
		if (id.startsWith("minecraft:turtle_helmet")) return 3;
		if (id.startsWith("minecraft:golden_")) return 2;
		if (id.startsWith("minecraft:leather_")) return 1;
		return 0;
	}

	/** Moves the best armor piece from the main inventory into an empty armor slot (one swap). */
	private boolean autoArmor() {
		if (!on(Module.AUTO_ARMOR) || swappedThisTick) return false;
		String[] kinds = {"helmet", "chestplate", "leggings", "boots"};
		for (int s = 0; s < 4; s++) {
			int armorSlot = 36 + s;
			Item cur = inv[armorSlot];
			if (cur != null && !cur.empty() && !cur.id().equals("minecraft:air")) continue; // keeps an equipped elytra
			int best = -1, bestRank = 0;
			for (int i = 0; i < 36; i++) {
				Item it = inv[i];
				if (it == null || it.empty()) continue;
				if (!it.id().endsWith("_" + kinds[s]) && !it.id().equals("minecraft:" + kinds[s])) continue;
				int rank = armorRank(it.id());
				if (rank > bestRank) {
					bestRank = rank;
					best = i;
				}
			}
			if (best >= 0) {
				Log.debug("auto armor: " + inv[best].id() + " -> armor slot " + armorSlot);
				quickSwap(best, armorSlot);
				return true;
			}
		}
		return false;
	}

	private boolean freecam() {
		if (!on(Module.FREECAM) || dead) {
			freecamStop();
			return false;
		}
		if (!freecamActive) {
			freecamActive = true;
			game.setNoClip(true);
			noClipHeld = true;
			Log.debug("freecam: on at " + (int) game.x() + " " + (int) game.y() + " " + (int) game.z());
		}
		double fwd = (game.isDown(Key.FORWARD) ? 1 : 0) - (game.isDown(Key.BACK) ? 1 : 0);
		double str = (game.isDown(Key.RIGHT) ? 1 : 0) - (game.isDown(Key.LEFT) ? 1 : 0);
		double up = (game.isDown(Key.JUMP) ? 1 : 0) - (game.isDown(Key.SNEAK) ? 1 : 0);
		double speed = game.isDown(Key.SPRINT) ? 1.6 : 0.8;
		double yaw = Math.toRadians(game.yaw()), pitch = Math.toRadians(game.pitch());
		double sin = Math.sin(yaw), cos = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
		double nx = game.x() + (-sin * cp * fwd + cos * str) * speed;
		double ny = game.y() + (-sp * fwd + up) * speed;
		double nz = game.z() + (cos * cp * fwd + sin * str) * speed;
		game.teleportLocal(nx, ny, nz);
		game.setVelocity(0, 0, 0);
		return true;
	}

	private void freecamStop() {
		if (!freecamActive) return;
		freecamActive = false;
		if (noClipHeld) {
			game.setNoClip(false);
			noClipHeld = false;
		}
		game.setVelocity(0, 0, 0);
		Log.debug("freecam: off at " + (int) game.x() + " " + (int) game.y() + " " + (int) game.z());
	}

	private boolean autoReconnect() {
		if (!on(Module.AUTO_RECONNECT) || !game.disconnectScreen()) {
			reconnectCounting = false;
			return false;
		}
		long now = System.currentTimeMillis();
		if (!reconnectCounting) {
			reconnectCounting = true;
			reconnectAt = now + config.reconnectDelay * 1000L;
			Log.info("auto reconnect: countdown " + config.reconnectDelay + "s");
			return false;
		}
		if (now >= reconnectAt) {
			reconnectCounting = false;
			Log.info("auto reconnect: reconnecting");
			game.reconnect();
		}
		return false;
	}

	/** Seconds left on the Auto Reconnect countdown, or -1 when it is not running. */
	public int reconnectSeconds() {
		return reconnectCounting ? (int) Math.max(0, Math.ceil((reconnectAt - System.currentTimeMillis()) / 1000.0)) : -1;
	}

	public String reconnectText() {
		int s = reconnectSeconds();
		return s < 0 ? "" : "Auto Reconnect in " + s + "s";
	}

	/** Called by the chunk packet hook. A chunk without block entities is treated as newly generated. */
	public void onChunk(int cx, int cz, boolean noBlockEntities) {
		if (!on(Module.NEW_CHUNKS)) return;
		long key = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		if (noBlockEntities) {
			if (newChunks.size() >= 4096) {
				var it = newChunks.keySet().iterator();
				if (it.hasNext()) {
					it.next();
					it.remove();
				}
			}
			newChunks.put(key, Boolean.TRUE);
		} else {
			newChunks.remove(key);
		}
	}

	public int newChunkCount() {
		return newChunks.size();
	}

	public int holeCount() {
		return holes.size();
	}

	public int trailSize() {
		return trail.size();
	}

	private void trailTick() {
		if (!on(Module.BREADCRUMBS) || ticks % 4 != 0) return;
		int n = trail.size();
		if (n > 0) {
			double[] last = trail.get(n - 1);
			if (Math.abs(last[0] - game.x()) + Math.abs(last[1] - game.y()) + Math.abs(last[2] - game.z()) < 0.6) return;
		}
		trail.add(new double[]{game.x(), game.y(), game.z()});
		if (trail.size() > 400) trail.remove(0);
	}

	private void scanHoles() {
		holes.clear();
		if (!on(Module.HOLE_ESP)) return;
		int px = (int) Math.floor(game.x()), py = (int) Math.floor(game.y()), pz = (int) Math.floor(game.z());
		for (int x = px - 6; x <= px + 6 && holes.size() < 64; x++) {
			for (int z = pz - 6; z <= pz + 6 && holes.size() < 64; z++) {
				if (!replaceable(game.blockAt(x, py, z)) || !replaceable(game.blockAt(x, py + 1, z))) continue;
				boolean obby = false, bedrock = false, ok = true;
				String down = game.blockAt(x, py - 1, z);
				if (down.equals("minecraft:bedrock")) bedrock = true;
				else if (down.equals("minecraft:obsidian") || down.equals("minecraft:ancient_debris") || down.equals("minecraft:crying_obsidian")) obby = true;
				else continue;
				for (int[] d : SIDES) {
					String b = game.blockAt(x + d[0], py, z + d[1]);
					if (b.equals("minecraft:bedrock")) bedrock = true;
					else if (b.equals("minecraft:obsidian") || b.equals("minecraft:ancient_debris") || b.equals("minecraft:crying_obsidian")) obby = true;
					else {
						ok = false;
						break;
					}
				}
				if (!ok) continue;
				int color = bedrock && !obby ? 0xFF4ADE80 : obby && !bedrock ? 0xFFFFD166 : 0xFFFF6B6B;
				holes.add(new int[]{x, py, z, color});
			}
		}
	}

	/** World overlays for the HUD: tracers, hole ESP, breadcrumbs and new chunk trails. */
	public void overlays(Canvas c) {
		if (!on(Module.TRACERS) && !on(Module.HOLE_ESP) && !on(Module.BREADCRUMBS) && !on(Module.NEW_CHUNKS)
				&& !on(Module.NAMETAGS) && !on(Module.HITBOXES) && !on(Module.TRAJECTORIES)) return;
		try {
			drawOverlays(c);
		} catch (Throwable t) {
			Log.error("overlays", t);
		}
	}

	private void drawOverlays(Canvas c) {
		int sw = c.screenWidth(), sh = c.screenHeight(), cx = sw / 2, cy = sh / 2;
		if (on(Module.NEW_CHUNKS)) {
			double gy = Math.floor(game.y()) - 1;
			int shown = 0;
			for (Long key : newChunks.keySet()) {
				if (shown >= 49) break;
				int kx = (int) (key.longValue() >> 32), kz = (int) (key.longValue() & 0xFFFFFFFFL);
				double ox = kx * 16 + 8.0, oz = kz * 16 + 8.0;
				if (Math.abs(ox - game.x()) > 80 || Math.abs(oz - game.z()) > 80) continue;
				double[] a = game.toScreen(kx * 16.0, gy, kz * 16.0), b = game.toScreen(kx * 16.0 + 16, gy, kz * 16.0);
				double[] d = game.toScreen(kx * 16.0, gy, kz * 16.0 + 16), e = game.toScreen(kx * 16.0 + 16, gy, kz * 16.0 + 16);
				if (a == null || b == null || d == null || e == null) continue;
				int x1 = (int) Math.max(0, Math.min(Math.min(a[0], d[0]), Math.min(b[0], e[0])));
				int x2 = (int) Math.min(sw, Math.max(Math.max(a[0], d[0]), Math.max(b[0], e[0])));
				int y1 = (int) Math.max(0, Math.min(Math.min(a[1], d[1]), Math.min(b[1], e[1])));
				int y2 = (int) Math.min(sh, Math.max(Math.max(a[1], d[1]), Math.max(b[1], e[1])));
				if (x2 - x1 < 2 || y2 - y1 < 2) continue;
				c.fill(x1, y1, x2, y2, 0x3335F2C0);
				shown++;
			}
		}
		if (on(Module.BREADCRUMBS)) {
			double[] prev = null;
			for (double[] p : trail) {
				double[] s = game.toScreen(p[0], p[1] + 0.1, p[2]);
				if (s != null && s[2] > 0.05) {
					if (prev != null) line(c, (int) prev[0], (int) prev[1], (int) s[0], (int) s[1], 0xFFFFA657);
					prev = s;
				} else {
					prev = null;
				}
			}
		}
		if (on(Module.HOLE_ESP)) {
			for (int[] h : holes) {
				double[] s = game.toScreen(h[0] + 0.5, h[1] + 0.1, h[2] + 0.5);
				if (s == null || s[2] <= 0.1) continue;
				int x = (int) s[0], y = (int) s[1];
				if (x < -8 || y < -8 || x > sw + 8 || y > sh + 8) continue;
				c.fill(x - 4, y - 4, x + 5, y + 5, h[3] | 0xFF000000);
				c.fill(x - 2, y - 2, x + 3, y + 3, 0xFF0A0C14);
			}
		}
		if (on(Module.TRACERS)) {
			int r = Math.min(sw, sh) / 2 - 12;
			for (Ent e : players.values()) {
				double dist = Math.hypot(e.x() - game.x(), Math.hypot(e.y() - game.y(), e.z() - game.z()));
				if (dist > 128 || dist < 0.5) continue;
				int col = isFriend(e.name()) || isFriend(e.uuid()) ? 0xFF4ADE80 : 0xFFFF5C5C;
				double[] s = game.toScreen(e.x(), e.y() + 1.2, e.z());
				int tx, ty;
				if (s == null || s[2] <= 0.05) {
					double a = Math.atan2(-(e.x() - game.x()), e.z() - game.z());
					double rel = a - Math.toRadians(game.yaw());
					tx = cx + (int) Math.round(Math.sin(-rel) * r);
					ty = cy + (int) Math.round(Math.cos(rel) * r * 0.6);
				} else {
					tx = (int) Math.max(0, Math.min(sw - 1, s[0]));
					ty = (int) Math.max(0, Math.min(sh - 1, s[1]));
				}
				line(c, cx, cy, tx, ty, col);
			}
		}
		if (on(Module.HITBOXES)) {
			for (Ent e : entities) {
				if (distance(e.x(), e.y(), e.z()) > 32) continue;
				boolean player = e.kind() == Kind.PLAYER, hostile = e.kind() == Kind.HOSTILE;
				double hw = hostile ? 0.35 : 0.3, hh = player || hostile ? 1.8 : 0.7;
				int col = player ? (isFriend(e.name()) || isFriend(e.uuid()) ? 0xFF4ADE80 : 0xFFFF5C5C) : hostile ? 0xFFFFD166 : 0xFFB9BFD4;
				overlayBox(c, e.x() - hw, e.y(), e.z() - hw, e.x() + hw, e.y() + hh, e.z() + hw, col);
			}
		}
		if (on(Module.NAMETAGS)) {
			for (Ent e : entities) {
				if (e.kind() != Kind.PLAYER) continue;
				double dist = distance(e.x(), e.y(), e.z());
				if (dist > 128) continue;
				double[] s = game.toScreen(e.x(), e.y() + 2.15, e.z());
				if (s == null || s[2] < 0.5) continue;
				String text = e.name() + "  " + String.format(Locale.ROOT, "%.0fm", dist);
				int w = c.width(text), tx = (int) Math.round(s[0]) - w / 2, ty = (int) Math.round(s[1]);
				if (tx < -w || tx > sw + w || ty < -10 || ty > sh + 10) continue;
				boolean friend = isFriend(e.name()) || isFriend(e.uuid());
				c.fill(tx - 2, ty - 1, tx + w + 2, ty + 9, 0xA00A0C14);
				c.text(text, tx, ty, friend ? 0xFF4ADE80 : (0xFF000000 | accent()));
			}
		}
		if (on(Module.TRAJECTORIES)) drawTrajectory(c);
	}

	/** Draws the twelve edges of a world-space box on the HUD. */
	private void overlayBox(Canvas c, double x1, double y1, double z1, double x2, double y2, double z2, int color) {
		double[][] p = new double[8][];
		for (int i = 0; i < 8; i++) {
			p[i] = game.toScreen((i & 1) == 0 ? x1 : x2, (i & 2) == 0 ? y1 : y2, (i & 4) == 0 ? z1 : z2);
			if (p[i] == null || p[i][2] <= 0.05) return;
		}
		int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
		for (int[] e : edges) {
			line(c, (int) Math.round(p[e[0]][0]), (int) Math.round(p[e[0]][1]), (int) Math.round(p[e[1]][0]), (int) Math.round(p[e[1]][1]), color);
		}
	}

	/** Trajectories: draws the predicted path of the held projectile as dots until it hits a block. */
	private void drawTrajectory(Canvas c) {
		String id = game.item(game.selectedSlot()).id();
		double speed, gravity, drag;
		switch (id) {
			case "minecraft:ender_pearl", "minecraft:egg", "minecraft:snowball", "minecraft:experience_bottle",
					"minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:wind_charge" -> { speed = 1.5; gravity = 0.03; drag = 0.99; }
			case "minecraft:bow" -> { if (!game.usingItem()) return; speed = 3.0; gravity = 0.05; drag = 0.99; }
			case "minecraft:crossbow" -> { if (!game.usingItem()) return; speed = 3.15; gravity = 0.05; drag = 0.99; }
			case "minecraft:trident" -> { if (!game.usingItem()) return; speed = 2.5; gravity = 0.05; drag = 0.99; }
			default -> { return; }
		}
		double yaw = Math.toRadians(game.yaw()), pitch = Math.toRadians(game.pitch());
		double x = game.x(), y = game.y() + game.eyeHeight() - 0.1, z = game.z();
		double[] v = game.velocity();
		double vx = -Math.sin(yaw) * Math.cos(pitch) * speed + v[0];
		double vy = -Math.sin(pitch) * speed + v[1];
		double vz = Math.cos(yaw) * Math.cos(pitch) * speed + v[2];
		int col = 0xFF000000 | accent(), sw = c.screenWidth(), sh = c.screenHeight();
		for (int t = 0; t < 160; t++) {
			double nx = x + vx, ny = y + vy, nz = z + vz;
			String at = game.blockAt((int) Math.floor(nx), (int) Math.floor(ny), (int) Math.floor(nz));
			boolean hit = !replaceable(at) && !isFluid(at);
			x = nx; y = ny; z = nz;
			if (hit) {
				double[] s = game.toScreen(x, y, z);
				if (s != null && s[2] > 0.05) {
					int px = (int) Math.round(s[0]), py = (int) Math.round(s[1]);
					if (px >= 0 && py >= 0 && px < sw && py < sh) c.fill(px - 2, py - 2, px + 3, py + 3, 0xFFFF5C5C);
				}
				break;
			}
			if (t % 2 == 0) {
				double[] s = game.toScreen(x, y, z);
				if (s != null && s[2] > 0.05) {
					int px = (int) Math.round(s[0]), py = (int) Math.round(s[1]);
					if (px >= -2 && py >= -2 && px <= sw + 2 && py <= sh + 2) c.fill(px - 1, py - 1, px + 1, py + 1, col);
				}
			}
			vy -= gravity;
			vx *= drag;
			vy *= drag;
			vz *= drag;
			if (y < -128) break;
		}
	}

	private static void line(Canvas c, int x1, int y1, int x2, int y2, int color) {
		int dx = x2 - x1, dy = y2 - y1, steps = Math.max(Math.abs(dx), Math.abs(dy));
		if (steps == 0) return;
		if (steps > 320) {
			double k = 320.0 / steps;
			dx = (int) (dx * k);
			dy = (int) (dy * k);
			steps = 320;
		}
		for (int i = 0; i <= steps; i += 2) {
			int x = x1 + (int) Math.round((double) dx * i / steps), y = y1 + (int) Math.round((double) dy * i / steps);
			c.fill(x - 1, y - 1, x + 1, y + 1, color);
		}
	}

	// ---------------------------------------------------------------- batch 4 modules

	/** Shared movement input for the fly modules: WASD or the arrow keys. */
	private boolean keyForward() { return game.isDown(Key.FORWARD) || arrowUp; }
	private boolean keyBack() { return game.isDown(Key.BACK) || arrowDown; }
	private boolean keyLeft() { return game.isDown(Key.LEFT) || arrowLeft; }
	private boolean keyRight() { return game.isDown(Key.RIGHT) || arrowRight; }

	/** True when XRay keeps this block visible: ores, storage containers and spawners. */
	public static boolean xrayVisible(String id) {
		return id != null && (XRAY_VISIBLE.contains(id) || id.endsWith("shulker_box"));
	}

	/**
	 * Packet Fly: flies without an elytra. Each tick the player moves a small step (no gravity, no block
	 * collision) and the normal position packet carries it. WASD or the arrow keys move along the camera yaw,
	 * Space up, Shift down. Strict moves 0.25 blocks per tick, Relaxed 0.45.
	 */
	private boolean packetFly() {
		if (!on(Module.PACKET_FLY) || dead || game.screenOpen()) {
			packetFlyStop();
			return false;
		}
		if (!packetFlyActive) {
			packetFlyActive = true;
			game.setNoClip(true);
			packetFlyNoClip = true;
		}
		double forward = (keyForward() ? 1 : 0) - (keyBack() ? 1 : 0);
		double strafe = (keyRight() ? 1 : 0) - (keyLeft() ? 1 : 0);
		double speed = strict() ? PACKET_FLY_STRICT : PACKET_FLY_RELAXED;
		double yaw = Math.toRadians(game.yaw());
		double sin = Math.sin(yaw), cos = Math.cos(yaw);
		double dx = -forward * sin - strafe * cos;
		double dz = forward * cos - strafe * sin;
		double len = Math.hypot(dx, dz);
		if (len > 1.0) {
			dx /= len;
			dz /= len;
		}
		double dy = 0;
		if (game.isDown(Key.JUMP)) dy = 1;
		else if (game.isDown(Key.SNEAK)) dy = -1;
		game.teleportLocal(game.x() + dx * speed, game.y() + dy * speed, game.z() + dz * speed);
		return true;
	}

	private void packetFlyStop() {
		if (!packetFlyActive) return;
		packetFlyActive = false;
		if (packetFlyNoClip) {
			game.setNoClip(false);
			packetFlyNoClip = false;
		}
	}

	/** Ping Spoof: holds one keep-alive reply for the configured delay. False when the reply should go out at once. */
	public boolean queueKeepAlive(long id) {
		int ms = Math.max(0, Math.min(5000, config.pingSpoofMs));
		if (ms <= 0 || pingReplies.size() >= 6) return false;
		pingReplies.add(new long[]{id, System.currentTimeMillis() + ms});
		return true;
	}

	private void pingTick() {
		if (pingReplies.isEmpty()) return;
		long now = System.currentTimeMillis();
		for (Iterator<long[]> it = pingReplies.iterator(); it.hasNext();) {
			long[] e = it.next();
			if (now >= e[1]) {
				it.remove();
				game.sendKeepAlive(e[0]);
			}
		}
	}

	public void setPingSpoofMs(int ms) {
		config.pingSpoofMs = Math.max(0, Math.min(5000, ms));
		config.save();
		Log.info("ping spoof: " + config.pingSpoofMs + " ms");
	}

	/** Auto Firework: uses a rocket while gliding normally when the glide gets slow or starts to sink. */
	private void autoFirework() {
		boolean active = on(Module.AUTO_FIREWORK) && !dead && !game.screenOpen() && game.fallFlying() && !game.onGround() && !on(Module.ELYTRA_FLY);
		if (!active) {
			if (fireworkReturnSlot >= 0) {
				game.selectSlot(fireworkReturnSlot);
				fireworkReturnSlot = -1;
			}
			return;
		}
		if (ticks < fireworkNext) return;
		int cur = game.selectedSlot();
		if (!game.item(cur).id().equals("minecraft:firework_rocket")) {
			double[] v = game.velocity();
			if (Math.hypot(v[0], v[2]) > 0.85 && v[1] > -0.35) return; // still gliding fast enough
			int slot = hotbarSlot("minecraft:firework_rocket");
			if (slot < 0) return;
			if (fireworkReturnSlot < 0) fireworkReturnSlot = cur;
			game.selectSlot(slot);
			fireworkNext = ticks + 1; // the server learns the slot change on the next tick
			return;
		}
		game.useItem(false);
		fireworkNext = ticks + 12;
		Log.debug("auto firework: rocket used");
		if (fireworkReturnSlot >= 0 && fireworkReturnSlot != cur) {
			game.selectSlot(fireworkReturnSlot);
			fireworkReturnSlot = -1;
		}
	}

	/** Chest Stealer: shift-clicks items from the open container into the inventory, one slot every 2 ticks. */
	private void chestStealer() {
		if (!on(Module.CHEST_STEALER) || dead || ticks < chestStealAt) return;
		if (!game.screenOpen()) return;
		chestStealAt = ticks + 2;
		int moved = game.stealFromContainer(1);
		if (moved > 0) Log.debug("chest stealer: moved " + moved + " slot");
	}

	/** Trigger Bot: attacks the player or hostile mob under the crosshair when the attack is charged. */
	private boolean triggerBot() {
		if (!on(Module.TRIGGER_BOT) || dead || eating || throwingXp || game.screenOpen() || !game.attackReady() || critHopPhase != 0) return false;
		double range = Math.max(1.0, game.attackRange()) + 0.35;
		double yaw = Math.toRadians(game.yaw()), pitch = Math.toRadians(game.pitch());
		double lx = -Math.sin(yaw) * Math.cos(pitch), ly = -Math.sin(pitch), lz = Math.cos(yaw) * Math.cos(pitch);
		double eye = game.y() + game.eyeHeight();
		Ent best = null;
		double bestDot = 0.988; // about 9 degrees around the crosshair
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.PLAYER && e.kind() != Kind.HOSTILE) continue;
			if (e.kind() == Kind.PLAYER && (isFriend(e.name()) || isFriend(e.uuid()))) continue;
			if (e.type().endsWith("enderman") || e.type().endsWith("piglin")) continue;
			double dx = e.x() - game.x(), dy = e.y() + (e.kind() == Kind.PLAYER ? 0.9 : 0.8) - eye, dz = e.z() - game.z();
			double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if (dist > range || dist < 0.05) continue;
			double dot = (dx * lx + dy * ly + dz * lz) / dist;
			if (dot > bestDot && game.canSee(e.id())) {
				bestDot = dot;
				best = e;
			}
		}
		if (best == null) return false;
		game.attack(best.id());
		Log.debug("trigger bot: attack " + best.name());
		return true;
	}

	/** Picks obsidian (or another trap block) from the hotbar, or -1. */
	private int fillSlot() {
		int sel = game.selectedSlot();
		for (String id : FILL_BLOCKS) if (sel >= 0 && sel < 9 && game.item(sel).id().equals(id)) return sel;
		for (String id : FILL_BLOCKS) for (int i = 0; i < 9; i++) if (game.item(i).id().equals(id)) return i;
		return -1;
	}

	/** Auto Trap: boxes the nearest non-friend player in with blocks on the feet, head and top cells. */
	private boolean autoTrap() {
		if (!on(Module.AUTO_TRAP) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		Ent target = null;
		double reach = Math.max(2.0, game.blockRange()) + 1.5;
		double best = reach * reach;
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.PLAYER || isFriend(e.name()) || isFriend(e.uuid()) || !game.alive(e.id()) || !game.canSee(e.id())) continue;
			double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
			double d = dx * dx + dy * dy + dz * dz;
			if (d < best) {
				best = d;
				target = e;
			}
		}
		if (target == null) return false;
		int slot = fillSlot();
		if (slot < 0) return false;
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		int tx = (int) Math.floor(target.x()), ty = (int) Math.floor(target.y()), tz = (int) Math.floor(target.z());
		boolean placed = false;
		for (int[] o : TRAP_CELLS) {
			if (placedThisTick >= placementBudget()) break;
			if (placeAgainst(tx + o[0], ty + o[1], tz + o[2], false)) {
				placed = true;
				Log.debug("auto trap: block at " + (tx + o[0]) + " " + (ty + o[1]) + " " + (tz + o[2]));
				break;
			}
		}
		if (slot != old) game.selectSlot(old);
		return placed;
	}

	/** Self Trap: closes the four head-level sides and the cell above the head with obsidian. */
	private boolean selfTrap() {
		if (!on(Module.SELF_TRAP) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		int slot = fillSlot();
		if (slot < 0) return false;
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		int bx = (int) Math.floor(game.x()), by = (int) Math.floor(game.y()), bz = (int) Math.floor(game.z());
		boolean placed = false;
		for (int[] o : SELF_TRAP_CELLS) {
			if (placedThisTick >= placementBudget()) break;
			if (placeAgainst(bx + o[0], by + o[1], bz + o[2], false)) {
				placed = true;
				Log.debug("self trap: block at " + (bx + o[0]) + " " + (by + o[1]) + " " + (bz + o[2]));
				break;
			}
		}
		if (slot != old) game.selectSlot(old);
		return placed;
	}

	private static boolean holeBlock(String id) {
		return id.equals("minecraft:obsidian") || id.equals("minecraft:bedrock") || id.equals("minecraft:crying_obsidian") || id.equals("minecraft:ancient_debris");
	}

	/** True when x y z is an empty two-cell hole with a floor and four walls a player could stand in. */
	private boolean holeCell(int x, int y, int z) {
		if (!replaceable(game.blockAt(x, y, z)) || !replaceable(game.blockAt(x, y + 1, z)) || !holeBlock(game.blockAt(x, y - 1, z))) return false;
		for (int[] d : SIDES) if (!holeBlock(game.blockAt(x + d[0], y, z + d[1]))) return false;
		return true;
	}

	/** Hole Filler: fills nearby empty holes with obsidian so nobody can jump into them. */
	private boolean holeFiller() {
		if (!on(Module.HOLE_FILLER) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		if (ticks < holeFillAt) return false;
		holeFillAt = ticks + 8;
		int slot = fillSlot();
		if (slot < 0) return false;
		int px = (int) Math.floor(game.x()), py = (int) Math.floor(game.y()), pz = (int) Math.floor(game.z());
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		boolean placed = false;
		for (int r = 1; r <= 5 && !placed; r++) {
			for (int x = px - r; x <= px + r && !placed; x++) {
				for (int z = pz - r; z <= pz + r && !placed; z++) {
					if (Math.max(Math.abs(x - px), Math.abs(z - pz)) != r) continue;
					for (int y = py - 1; y <= py + 1 && !placed; y++) {
						if (x == px && z == pz && (y == py || y == py + 1)) continue; // own body cells
						if (!holeCell(x, y, z)) continue;
						if (placeAgainst(x, y, z, false)) {
							placed = true;
							Log.debug("hole filler: block at " + x + " " + y + " " + z);
						}
					}
				}
			}
		}
		if (slot != old) game.selectSlot(old);
		return placed;
	}

	/** Handles the path finder chat commands !goto x z, !goto x y z, !goto (waypoint) and !stop. True when the line was a command. */
	public boolean command(String message) {
		String line = message.trim();
		String lower = line.toLowerCase(Locale.ROOT);
		boolean stop = lower.equals("!stop") || lower.equals("#stop");
		boolean go = lower.startsWith("!goto") || lower.startsWith("#goto");
		if (!stop && !go) return false;
		if (!game.inWorld()) {
			game.message("Path: join a world first", false);
			return true;
		}
		if (stop) {
			if (on(Module.NAVIGATOR)) toggle(Module.NAVIGATOR);
			navHasTarget = false;
			navPath.clear();
			navReleaseKeys();
			game.message("Path: stopped", true);
			return true;
		}
		String rest = line.length() > 5 ? line.substring(5).trim() : "";
		String[] a = rest.isEmpty() ? new String[0] : rest.split("\\s+");
		try {
			if (a.length == 0) {
				String saved = config.points.get("waypoint");
				if (saved == null) {
					game.message("Path: use !goto <x> <z> or !goto <x> <y> <z>", false);
					return true;
				}
				String[] p = saved.split(" ");
				navTX = Integer.parseInt(p[0]);
				navTY = Integer.parseInt(p[1]);
				navTZ = Integer.parseInt(p[2]);
			} else if (a.length == 2) {
				navTX = Integer.parseInt(a[0]);
				navTY = (int) Math.floor(game.y());
				navTZ = Integer.parseInt(a[1]);
			} else if (a.length >= 3) {
				navTX = Integer.parseInt(a[0]);
				navTY = Integer.parseInt(a[1]);
				navTZ = Integer.parseInt(a[2]);
			} else {
				game.message("Path: use !goto <x> <z> or !goto <x> <y> <z>", false);
				return true;
			}
		} catch (NumberFormatException e) {
			game.message("Path: coordinates must be numbers", false);
			return true;
		}
		if (Math.abs(navTX) > 30000000 || Math.abs(navTZ) > 30000000) {
			game.message("Path: coordinates too far", false);
			return true;
		}
		navHasTarget = true;
		navPath.clear();
		navPlanAt = 0;
		navStuckTicks = 0;
		if (!on(Module.NAVIGATOR)) toggle(Module.NAVIGATOR);
		game.message("Path: going to " + navTX + " " + navTY + " " + navTZ, true);
		Log.info("path: target " + navTX + " " + navTY + " " + navTZ);
		return true;
	}

	/** One-line status for the HUD. */
	public String navigatorStatus() {
		if (!on(Module.NAVIGATOR) || !navHasTarget) return "Path: no target (!goto x z)";
		double d = Math.hypot(navTX + 0.5 - game.x(), navTZ + 0.5 - game.z());
		return d < 1.2 ? "Path: arrived" : String.format(Locale.ROOT, "Path: %.0fm to %d %d %d", d, navTX, navTY, navTZ);
	}

	private void navReleaseKeys() {
		if (!navKeysHeld) return;
		hold(Key.FORWARD, false);
		hold(Key.JUMP, false);
		hold(Key.SPRINT, false);
		navKeysHeld = false;
	}

	private static float turnToward(float cur, float target, float max) {
		float delta = target - cur;
		while (delta > 180f) delta -= 360f;
		while (delta < -180f) delta += 360f;
		return cur + Math.max(-max, Math.min(max, delta));
	}

	/** True for a block a walking player passes through: air and non-solid plants, signs and redstone parts. */
	private static boolean navPassable(String id) {
		if (id.equals("minecraft:air") || id.equals("minecraft:cave_air") || id.equals("minecraft:void_air")) return true;
		if (isFluid(id)) return false;
		if (id.equals("minecraft:lava") || id.equals("minecraft:fire") || id.equals("minecraft:soul_fire") || id.equals("minecraft:cobweb")
				|| id.equals("minecraft:powder_snow") || id.equals("minecraft:magma_block") || id.equals("minecraft:cactus")
				|| id.equals("minecraft:sweet_berry_bush") || id.equals("minecraft:wither_rose")) return false;
		return id.endsWith("_sign") || id.endsWith("_banner") || id.endsWith("_button") || id.endsWith("_pressure_plate")
				|| id.endsWith("_carpet") || id.endsWith("_sapling") || id.endsWith("_tulip") || id.endsWith("_flower")
				|| id.endsWith("_torch") || id.equals("minecraft:short_grass") || id.equals("minecraft:tall_grass")
				|| id.equals("minecraft:fern") || id.equals("minecraft:large_fern") || id.equals("minecraft:dead_bush")
				|| id.equals("minecraft:snow") || id.equals("minecraft:lever") || id.equals("minecraft:redstone_wire")
				|| id.equals("minecraft:tripwire") || id.equals("minecraft:tripwire_hook") || id.equals("minecraft:string")
				|| id.endsWith("_rail") || id.equals("minecraft:vine") || id.equals("minecraft:ladder") || id.equals("minecraft:scaffolding")
				|| id.equals("minecraft:seagrass") || id.equals("minecraft:tall_seagrass") || id.equals("minecraft:kelp")
				|| id.equals("minecraft:kelp_plant") || id.equals("minecraft:sugar_cane") || id.equals("minecraft:dandelion")
				|| id.equals("minecraft:poppy") || id.equals("minecraft:blue_orchid") || id.equals("minecraft:azure_bluet")
				|| id.equals("minecraft:oxeye_daisy") || id.equals("minecraft:cornflower") || id.equals("minecraft:lily_of_the_valley")
				|| id.equals("minecraft:allium") || id.equals("minecraft:lilac") || id.equals("minecraft:rose_bush")
				|| id.equals("minecraft:peony") || id.equals("minecraft:sunflower") || id.equals("minecraft:glow_lichen") || id.equals("minecraft:light");
	}

	private static boolean navSafeGround(String id) {
		return !navPassable(id) && !isFluid(id) && !id.equals("minecraft:lava") && !id.equals("minecraft:magma_block")
				&& !id.equals("minecraft:cactus") && !id.equals("minecraft:fire") && !id.equals("minecraft:soul_fire")
				&& !id.equals("minecraft:powder_snow") && !id.equals("minecraft:cobweb");
	}

	/** True when a player can stand with feet at x y z: free feet and head cells, safe solid ground below. */
	private boolean navStandable(int x, int y, int z) {
		return navPassable(game.blockAt(x, y, z)) && navPassable(game.blockAt(x, y + 1, z)) && navSafeGround(game.blockAt(x, y - 1, z));
	}

	private record NavNode(int x, int y, int z, double g, double f) {}

	private static long navKey(int x, int y, int z) {
		return ((long) (x + 33554432) << 38) | ((long) (z + 33554432) << 12) | (y + 2048);
	}

	private static double navHeuristic(int x, int y, int z, int gx, int gy, int gz) {
		double dx = Math.abs(x - gx), dz = Math.abs(z - gz);
		return Math.max(dx, dz) + 0.4142 * Math.min(dx, dz) + Math.abs(y - gy) * 1.4;
	}

	/** A* search state with a per-plan block cache, so every world block is read once. */
	private final class NavPlan {
		final int gx, gy, gz;
		final Map<Long, Double> g = new HashMap<>();
		final Map<Long, Long> came = new HashMap<>();
		final Map<Long, int[]> coords = new HashMap<>();
		final Map<Long, String> blocks = new HashMap<>();
		final PriorityQueue<NavNode> open = new PriorityQueue<>(Comparator.comparingDouble(NavNode::f));

		NavPlan(int gx, int gy, int gz) {
			this.gx = gx;
			this.gy = gy;
			this.gz = gz;
		}

		String block(int x, int y, int z) {
			long k = navKey(x, y, z);
			String id = blocks.get(k);
			if (id == null) {
				id = game.blockAt(x, y, z);
				blocks.put(k, id);
			}
			return id;
		}

		boolean passable(int x, int y, int z) { return navPassable(block(x, y, z)); }

		boolean standable(int x, int y, int z) {
			return navPassable(block(x, y, z)) && navPassable(block(x, y + 1, z)) && navSafeGround(block(x, y - 1, z));
		}

		void relax(int x, int y, int z, double cost, long from) {
			long key = navKey(x, y, z);
			if (cost >= g.getOrDefault(key, Double.MAX_VALUE) - 1e-9) return;
			g.put(key, cost);
			came.put(key, from);
			coords.put(key, new int[]{x, y, z});
			open.add(new NavNode(x, y, z, cost, cost + navHeuristic(x, y, z, gx, gy, gz)));
		}
	}

	/**
	 * A* path over walkable cells for the path finder. Flat moves in eight directions, jumps up one block and
	 * drops up to three blocks. Water, lava, fire and other hazards are avoided. The search covers 48 blocks
	 * around the player and target; when the target is farther away it returns the path to the closest reached
	 * cell, so a long walk continues with the next plan. An empty list means no move is possible now.
	 */
	private List<int[]> planPath() {
		int sx = (int) Math.floor(game.x()), sy = (int) Math.floor(game.y()), sz = (int) Math.floor(game.z());
		if (!navStandable(sx, sy, sz)) return List.of();
		int gx = navTX, gz = navTZ, gy = navTY;
		if (!navStandable(gx, gy, gz)) {
			boolean found = false;
			for (int i = 1; i <= 6 && !found; i++) {
				if (navStandable(gx, navTY + i, gz)) { gy = navTY + i; found = true; }
				else if (navStandable(gx, navTY - i, gz)) { gy = navTY - i; found = true; }
			}
		}
		int minX = Math.min(sx, gx) - 48, maxX = Math.max(sx, gx) + 48, minZ = Math.min(sz, gz) - 48, maxZ = Math.max(sz, gz) + 48;
		int minY = Math.min(sy, gy) - 6, maxY = Math.max(sy, gy) + 5;
		NavPlan plan = new NavPlan(gx, gy, gz);
		long startKey = navKey(sx, sy, sz), goalKey = navKey(gx, gy, gz);
		plan.g.put(startKey, 0.0);
		plan.coords.put(startKey, new int[]{sx, sy, sz});
		plan.open.add(new NavNode(sx, sy, sz, 0.0, navHeuristic(sx, sy, sz, gx, gy, gz)));
		long bestKey = startKey;
		double bestH = navHeuristic(sx, sy, sz, gx, gy, gz);
		int expanded = 0;
		int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
		while (!plan.open.isEmpty() && expanded < 6000) {
			NavNode n = plan.open.poll();
			long key = navKey(n.x(), n.y(), n.z());
			if (n.g() > plan.g.getOrDefault(key, Double.MAX_VALUE) + 1e-9) continue;
			expanded++;
			double h = navHeuristic(n.x(), n.y(), n.z(), gx, gy, gz);
			if (h < bestH) {
				bestH = h;
				bestKey = key;
			}
			if (key == goalKey) {
				bestKey = key;
				break;
			}
			for (int[] d : dirs) {
				int nx = n.x() + d[0], nz = n.z() + d[1];
				if (nx < minX || nx > maxX || nz < minZ || nz > maxZ) continue;
				boolean diagonal = d[0] != 0 && d[1] != 0;
				// Same level, with free side cells for diagonal moves so no corner is cut.
				if (plan.standable(nx, n.y(), nz) && (!diagonal || (plan.passable(n.x() + d[0], n.y(), n.z()) && plan.passable(n.x() + d[0], n.y() + 1, n.z())
						&& plan.passable(n.x(), n.y(), n.z() + d[1]) && plan.passable(n.x(), n.y() + 1, n.z() + d[1])))) {
					plan.relax(nx, n.y(), nz, n.g() + (diagonal ? 1.4142 : 1.0), key);
				}
				// Jump up one block: needs head room above the current cell and at the side cells.
				if (n.y() + 1 <= maxY && plan.passable(n.x(), n.y() + 2, n.z()) && plan.standable(nx, n.y() + 1, nz)
						&& (!diagonal || (plan.passable(n.x() + d[0], n.y() + 1, n.z()) && plan.passable(n.x() + d[0], n.y() + 2, n.z())
						&& plan.passable(n.x(), n.y() + 1, n.z() + d[1]) && plan.passable(n.x(), n.y() + 2, n.z() + d[1])))) {
					plan.relax(nx, n.y() + 1, nz, n.g() + 1.6, key);
				}
				if (diagonal) continue;
				// Walk off a ledge and drop one to three blocks through free cells.
				if (!plan.passable(nx, n.y(), nz) || !plan.passable(nx, n.y() + 1, nz)) continue;
				for (int drop = 1; drop <= 3; drop++) {
					int dy = n.y() - drop;
					if (dy < minY || !plan.passable(nx, dy, nz)) break;
					if (plan.standable(nx, dy, nz)) {
						plan.relax(nx, dy, nz, n.g() + 1.0 + 0.4 * drop, key);
						break;
					}
				}
			}
		}
		if (bestKey == startKey) return List.of();
		LinkedList<int[]> path = new LinkedList<>();
		long k = bestKey;
		while (k != startKey) {
			int[] c = plan.coords.get(k);
			if (c == null) break;
			path.addFirst(new int[]{c[0], c[1], c[2]});
			Long prev = plan.came.get(k);
			if (prev == null) break;
			k = prev;
		}
		return path;
	}

	/** Path finder: follows the planned path by turning the camera yaw toward the next cell and holding the keys. */
	private void navigator() {
		if (!on(Module.NAVIGATOR) || !navHasTarget || dead) {
			navReleaseKeys();
			if (!on(Module.NAVIGATOR)) navPath.clear();
			return;
		}
		if (game.screenOpen()) {
			navReleaseKeys();
			return;
		}
		double hx = navTX + 0.5 - game.x(), hz = navTZ + 0.5 - game.z();
		if (Math.hypot(hx, hz) < 1.2 && Math.abs(game.y() - navTY) < 1.6) {
			game.message("Path: reached " + navTX + " " + navTY + " " + navTZ, true);
			Log.info("path: reached target");
			navHasTarget = false;
			navPath.clear();
			navReleaseKeys();
			toggle(Module.NAVIGATOR);
			return;
		}
		if (ticks >= navPlanAt || navPath.isEmpty()) {
			navPlanAt = ticks + 20;
			navPath = planPath();
			navStuckTicks = 0;
		}
		if (navPath.isEmpty()) {
			navReleaseKeys();
			if (ticks % 100 == 0) game.message("Path: no route, still trying", true);
			return;
		}
		// Skip reached cells.
		while (navPath.size() > 1) {
			int[] n = navPath.get(0);
			double d = Math.hypot(n[0] + 0.5 - game.x(), n[2] + 0.5 - game.z()) + Math.abs(n[1] - game.y());
			if (d < 0.6) navPath.remove(0);
			else break;
		}
		int[] next = navPath.get(0);
		double dx = next[0] + 0.5 - game.x(), dz = next[2] + 0.5 - game.z();
		boolean away = Math.hypot(dx, dz) > 0.2;
		if (away) game.setYaw(turnToward(game.yaw(), (float) Math.toDegrees(Math.atan2(-dx, dz)), 35f));
		boolean jump = away && next[1] > Math.floor(game.y() + 0.01);
		double moved = Math.hypot(game.x() - navLastX, game.z() - navLastZ);
		if (away && moved < 0.015 && Math.abs(game.y() - navLastY) < 0.015) {
			if (game.onGround()) jump = true;
			if (++navStuckTicks > 30) {
				navPath.clear();
				navPlanAt = 0;
				navStuckTicks = 0;
				Log.debug("path: replan (stuck)");
			}
		} else if (moved > 0.05) {
			navStuckTicks = 0;
		}
		navLastX = game.x();
		navLastY = game.y();
		navLastZ = game.z();
		navKeysHeld = true;
		hold(Key.FORWARD, away);
		hold(Key.JUMP, jump && game.onGround());
		hold(Key.SPRINT, away && game.onGround() && Math.hypot(hx, hz) > 5);
	}

	// ---------------------------------------------------------------- batch 5: anarchy modules

	/** True for a block these modules may mine: not air, not a fluid, not unbreakable. */
	private static boolean breakableId(String id) {
		return !id.isEmpty() && !id.equals("minecraft:air") && !id.equals("minecraft:cave_air") && !id.equals("minecraft:void_air")
				&& !isFluid(id) && !UNBREAKABLE.contains(id);
	}

	/** One mining step on a block through the vanilla destroy loop (tool, speed and packets stay vanilla). */
	private boolean mineBlock(int x, int y, int z) {
		if (!breakableId(game.blockAt(x, y, z))) return false;
		if (!game.breakBlock(x, y, z)) return false;
		breakingUsed = true;
		breakingActive = true;
		return true;
	}

	/** Nearest non-friend player within range blocks, or null. */
	private Ent nearestPlayer(double range) {
		Ent best = null;
		double bestD = range * range;
		for (Ent e : game.entities()) {
			if (e.kind() != Kind.PLAYER || isFriend(e.name()) || isFriend(e.uuid()) || !game.alive(e.id())) continue;
			double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
			double d = dx * dx + dy * dy + dz * dz;
			if (d <= bestD) {
				bestD = d;
				best = e;
			}
		}
		return best;
	}

	/**
	 * Nuker: mines every breakable block in a 5 block cube around the player, nearest first, skipping the two
	 * cells of the own body and fluids. Blocks are mined one after another through the vanilla destroy loop, so
	 * hard blocks take their normal time and the held tool decides the speed.
	 */
	private boolean nuker() {
		if (!on(Module.NUKER) || dead || game.screenOpen() || eating || throwingXp) return false;
		int px = (int) Math.floor(game.x()), py = (int) Math.floor(game.y()), pz = (int) Math.floor(game.z());
		int bx = 0, by = 0, bz = 0;
		double bestD = Double.MAX_VALUE;
		for (int dx = -NUKE_RANGE; dx <= NUKE_RANGE; dx++) {
			for (int dy = -NUKE_RANGE; dy <= NUKE_RANGE; dy++) {
				for (int dz = -NUKE_RANGE; dz <= NUKE_RANGE; dz++) {
					int d2 = dx * dx + dy * dy + dz * dz;
					if (d2 > NUKE_RANGE * NUKE_RANGE) continue;
					int x = px + dx, y = py + dy, z = pz + dz;
					if (x == px && z == pz && (y == py || y == py + 1)) continue; // own body cells
					if (d2 >= bestD) continue;
					if (!breakableId(game.blockAt(x, y, z))) continue;
					bestD = d2;
					bx = x; by = y; bz = z;
				}
			}
		}
		return bestD < Double.MAX_VALUE && mineBlock(bx, by, bz);
	}

	/** Auto City: mines the feet-level and head-level blocks around the nearest non-friend player within 6 blocks. */
	private boolean autoCity() {
		if (!on(Module.AUTO_CITY) || dead || game.screenOpen() || eating || throwingXp) return false;
		Ent target = nearestPlayer(6.0);
		if (target == null) return false;
		int tx = (int) Math.floor(target.x()), ty = (int) Math.floor(target.y()), tz = (int) Math.floor(target.z());
		for (int[] o : CITY_CELLS) if (mineBlock(tx + o[0], ty + o[1], tz + o[2])) return true;
		return false;
	}

	/** Fast Break: keeps the vanilla destroy loop on the block under the crosshair while the attack key is held. */
	private boolean fastBreak() {
		if (!on(Module.FAST_BREAK) || dead || game.screenOpen() || !game.isDown(Key.ATTACK)) return false;
		int[] t = game.targetBlock();
		return t != null && mineBlock(t[0], t[1], t[2]);
	}

	/** Anti Trap: when boxed in (top and at least two head sides solid, or three head sides), mines the top then the sides. */
	private boolean antiTrap() {
		if (!on(Module.ANTI_TRAP) || dead || game.screenOpen() || eating || throwingXp) return false;
		int bx = (int) Math.floor(game.x()), by = (int) Math.floor(game.y()), bz = (int) Math.floor(game.z());
		int solidSides = 0;
		for (int[] d : SIDES) if (solidNeighbor(bx + d[0], by + 1, bz + d[1])) solidSides++;
		boolean top = solidNeighbor(bx, by + 2, bz);
		if (!(top && solidSides >= 2) && solidSides < 3) return false;
		if (top && mineBlock(bx, by + 2, bz)) return true;
		for (int[] d : SIDES) if (mineBlock(bx + d[0], by + 1, bz + d[1])) return true;
		return false;
	}

	/** Burrow: places obsidian (or the next fill block) inside the own feet cell while standing on the ground. */
	private boolean burrow() {
		if (!on(Module.BURROW) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (!game.onGround() || ticks < burrowAt || placedThisTick >= placementBudget()) return false;
		int bx = (int) Math.floor(game.x()), by = (int) Math.floor(game.y()), bz = (int) Math.floor(game.z());
		if (!game.blockAt(bx, by, bz).equals("minecraft:air")) return false;
		int slot = fillSlot();
		if (slot < 0) return false;
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		boolean placed = placeAgainst(bx, by, bz, false);
		if (slot != old) game.selectSlot(old);
		if (placed) {
			burrowAt = ticks + 10;
			Log.debug("burrow: block at " + bx + " " + by + " " + bz);
		}
		return placed;
	}

	/** Blocker: places a fill block in the feet cell and then the head cell of the nearest non-friend player. */
	private boolean blocker() {
		if (!on(Module.BLOCKER) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		Ent target = nearestPlayer(Math.max(2.0, game.blockRange()) + 1.0);
		if (target == null) return false;
		int slot = fillSlot();
		if (slot < 0) return false;
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		int tx = (int) Math.floor(target.x()), ty = (int) Math.floor(target.y()), tz = (int) Math.floor(target.z());
		boolean placed = false;
		for (int[] o : BLOCKER_CELLS) {
			if (placedThisTick >= placementBudget()) break;
			if (placeAgainst(tx + o[0], ty + o[1], tz + o[2], false)) {
				placed = true;
				Log.debug("blocker: block at " + (tx + o[0]) + " " + (ty + o[1]) + " " + (tz + o[2]));
				break;
			}
		}
		if (slot != old) game.selectSlot(old);
		return placed;
	}

	/** Auto Web: places a cobweb from the hotbar in the feet cell of the nearest non-friend player in reach. */
	private boolean autoWeb() {
		if (!on(Module.AUTO_WEB) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget()) return false;
		int web = hotbarSlot("minecraft:cobweb");
		if (web < 0) return false;
		Ent target = nearestPlayer(Math.max(2.0, game.blockRange()) + 0.5);
		if (target == null) return false;
		int tx = (int) Math.floor(target.x()), ty = (int) Math.floor(target.y()), tz = (int) Math.floor(target.z());
		if (!game.blockAt(tx, ty, tz).equals("minecraft:air")) return false;
		int old = game.selectedSlot();
		if (web != old) game.selectSlot(web);
		boolean placed = placeAgainst(tx, ty, tz, false);
		if (web != old) game.selectSlot(old);
		if (placed) Log.debug("auto web: cobweb at " + tx + " " + ty + " " + tz);
		return placed;
	}

	/**
	 * Bed Aura (Nether and End only, where beds explode): places a bed from the hotbar beside the nearest non-friend
	 * player within 5 blocks, then uses the bed on the next tick to detonate it. The old hotbar slot comes back.
	 */
	private boolean bedAura() {
		String dim = game.dimension();
		if (!on(Module.BED_AURA) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (!dim.contains("nether") && !dim.contains("end")) return false;
		if (bedPhase == 1) {
			bedPhase = 0;
			game.useOn(bedX, bedY, bedZ, Face.UP, false);
			game.swingHand(false);
			Log.debug("bed aura: used bed at " + bedX + " " + bedY + " " + bedZ);
			return true;
		}
		if (ticks < bedAt) return false;
		Ent target = nearestPlayer(5.0);
		if (target == null) return false;
		int bed = -1;
		for (int i = 0; i < 9; i++) if (game.item(i).id().endsWith("_bed")) { bed = i; break; }
		if (bed < 0) return false;
		int tx = (int) Math.floor(target.x()), ty = (int) Math.floor(target.y()), tz = (int) Math.floor(target.z());
		int px = (int) Math.floor(game.x()), py = (int) Math.floor(game.y()), pz = (int) Math.floor(game.z());
		for (int[] d : SIDES) {
			int cx = tx + d[0], cy = ty, cz = tz + d[1];
			if (cx == px && cz == pz && (cy == py || cy == py + 1)) continue; // not inside own body
			if (!replaceable(game.blockAt(cx, cy, cz)) || !replaceable(game.blockAt(cx, cy + 1, cz))) continue;
			if (!solidNeighbor(cx, cy - 1, cz)) continue;
			int old = game.selectedSlot();
			if (bed != old) game.selectSlot(bed);
			boolean placed = placeAgainst(cx, cy, cz, false);
			if (bed != old) game.selectSlot(old);
			if (placed) {
				bedX = cx; bedY = cy; bedZ = cz;
				bedPhase = 1;
				bedAt = ticks + 25;
				Log.debug("bed aura: placed bed at " + cx + " " + cy + " " + cz);
				return true;
			}
		}
		return false;
	}

	/** Liquid Filler: places a solid block from the hotbar into water or lava cells within 3 blocks. */
	private boolean liquidFiller() {
		if (!on(Module.LIQUID_FILLER) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (placedThisTick >= placementBudget() || ticks < liquidAt) return false;
		int slot = fillSlot();
		if (slot < 0) for (int i = 0; i < 9; i++) if (game.blockItem(i)) { slot = i; break; }
		if (slot < 0) return false;
		int px = (int) Math.floor(game.x()), py = (int) Math.floor(game.y()), pz = (int) Math.floor(game.z());
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		boolean placed = false;
		for (int r = 1; r <= 3 && !placed; r++) {
			for (int dx = -r; dx <= r && !placed; dx++) {
				for (int dy = -r; dy <= r && !placed; dy++) {
					for (int dz = -r; dz <= r && !placed; dz++) {
						if (Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) != r) continue;
						int x = px + dx, y = py + dy, z = pz + dz;
						if (!isFluid(game.blockAt(x, y, z))) continue;
						if (placeAt(x, y, z, false, true)) {
							placed = true;
							Log.debug("liquid filler: block at " + x + " " + y + " " + z);
						}
					}
				}
			}
		}
		if (slot != old) game.selectSlot(old);
		liquidAt = ticks + 5;
		return placed;
	}

	/** Auto Bow Release: lets the arrow or crossbow bolt go as soon as the bow is fully drawn (20 ticks bow, 25 crossbow). */
	private boolean autoBowRelease() {
		if (!on(Module.AUTO_BOW_RELEASE) || dead || game.screenOpen() || !game.usingItem()) return false;
		String id = game.item(game.selectedSlot()).id();
		int need = id.equals("minecraft:bow") ? 20 : id.equals("minecraft:crossbow") ? 25 : -1;
		if (need < 0 || game.useTicks() < need) return false;
		game.releaseUse();
		Log.debug("auto bow release: " + id + " after " + game.useTicks() + " ticks");
		return true;
	}

	/** Anti Void: remembers the last ground position and teleports back there when falling under y = -62. */
	private boolean antiVoid() {
		if (game.onGround()) {
			groundX = game.x(); groundY = game.y(); groundZ = game.z();
			hasGround = true;
		}
		if (!on(Module.ANTI_VOID) || dead || game.screenOpen() || game.onGround() || !hasGround) return false;
		if (game.y() > -62 || ticks < voidAt) return false;
		voidAt = ticks + 20;
		game.teleportLocal(groundX, groundY, groundZ);
		game.setVelocity(0, 0, 0);
		game.message("Anti Void: back to last ground", true);
		Log.debug("anti void: back to " + groundX + ", " + groundY + ", " + groundZ);
		return true;
	}

	/** Chest Aura: uses the nearest chest, trapped chest, ender chest, barrel or shulker box in block reach to open it. */
	private boolean chestAura() {
		if (!on(Module.CHEST_AURA) || dead || game.screenOpen() || eating || throwingXp || ticks < chestAuraAt) return false;
		chestAuraAt = ticks + 10;
		double reach = Math.max(1.0, game.blockRange()) - 0.2;
		double ex = game.x(), ey = game.y() + game.eyeHeight(), ez = game.z();
		Block best = null;
		double bestD = reach * reach;
		for (Block b : game.blockEntities(1)) {
			String id = b.id();
			boolean container = id.equals("minecraft:chest") || id.equals("minecraft:trapped_chest") || id.equals("minecraft:ender_chest")
					|| id.equals("minecraft:barrel") || id.endsWith("shulker_box");
			if (!container) continue;
			double dx = b.x() + 0.5 - ex, dy = b.y() + 0.5 - ey, dz = b.z() + 0.5 - ez;
			double d = dx * dx + dy * dy + dz * dz;
			if (d <= bestD) {
				bestD = d;
				best = b;
			}
		}
		if (best == null) return false;
		game.useOn(best.x(), best.y(), best.z(), Face.UP, false);
		game.swingHand(false);
		Log.debug("chest aura: open " + best.id() + " at " + best.x() + " " + best.y() + " " + best.z());
		return true;
	}

	private boolean visuals() {
		boolean bright = on(Module.FULLBRIGHT);
		if (bright || nightVision) game.nightVision(bright);
		nightVision = bright;
		boolean zoom = zooming && on(Module.ZOOM) && !game.screenOpen();
		if (zoom && savedFov < 0) {
			savedFov = game.fov();
			game.setFov(config.zoomFov);
		} else if (!zoom && savedFov >= 0) {
			game.setFov(savedFov);
			savedFov = -1;
		}
		return false;
	}
}
