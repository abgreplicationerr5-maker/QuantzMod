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
	/** Blocks that a placed block may replace. */
	private static final Set<String> REPLACEABLE = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air",
			"minecraft:water", "minecraft:short_grass", "minecraft:grass", "minecraft:tall_grass", "minecraft:fern",
			"minecraft:large_fern", "minecraft:dead_bush", "minecraft:snow", "minecraft:fire", "minecraft:soul_fire",
			"minecraft:seagrass", "minecraft:tall_seagrass", "minecraft:vine", "minecraft:light", "minecraft:structure_void");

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
	private int autoToolSlot = -1, scaffoldCd;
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
	private int xpReturnSlot = -1, surroundX, surroundY, surroundZ, surroundReturnSlot, crystalWaitUntil;
	private float xpReturnPitch;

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
		safe("nofall", this::noFall);
		safe("jesus", this::jesus);
		safe("step", this::step);
		safe("auto_tool", this::autoTool);
		safe("scaffold", this::scaffold);
		safe("trail", () -> { trailTick(); return true; });
		if (ticks % 10 == 0) safe("holes", () -> { scanHoles(); return true; });
		boolean holdGravity = safe("flight", this::flight);
		holdGravity |= safe("elytra_fly", this::elytraFly);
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
		if (Math.abs(game.stepHeight() - 0.6f) > 1e-4f) game.setStepHeight(0.6f);
		autoToolSlot = -1;
		scaffoldCd = 0;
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
		if (!on(Module.PLAYER_AURA) || dead || eating || throwingXp || game.screenOpen() || !game.attackReady()) return false;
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
		game.attack(target.id());
		return true;
	}

	/** Hits the nearest hostile mob inside real attack reach and in line of sight. Player Aura is separate. */
	private boolean mobAura() {
		if (!on(Module.MOB_AURA) || dead || eating || throwingXp || game.screenOpen() || !game.attackReady()) return false;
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
		game.attack(target.id());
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
		game.setPitch(90f);
		throwingXp = true;
		return false;
	}

	private void xpBegin() {
		xpActive = true;
		xpReturnSlot = game.selectedSlot();
		xpReturnPitch = game.pitch();
	}

	/** Stops throwing XP bottles and gives back the hotbar slot and the view pitch. */
	private void xpStop() {
		throwingXp = false;
		if (!xpActive) return;
		xpActive = false;
		game.setPitch(xpReturnPitch);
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

	/**
	 * Attacks End Crystals near non-friend players when the hit is strong for them and safe for us.
	 * With an End Crystal in the main hand or offhand it also places one on obsidian or bedrock next to a target.
	 */
	private boolean crystalAura() {
		if (!on(Module.CRYSTAL_AURA) || dead || eating || throwingXp || game.screenOpen()) return false;
		double reach = Math.max(1.0, game.attackRange());
		if (game.attackReady()) {
			double best = reach * reach;
			Ent hit = null;
			for (Ent e : game.entities()) {
				if (!e.type().equals("minecraft:end_crystal")) continue;
				double dx = e.x() - game.x(), dy = e.y() - game.y(), dz = e.z() - game.z();
				double d2 = dx * dx + dy * dy + dz * dz;
				if (d2 > best || !game.canSee(e.id())) continue;
				double selfDist = Math.sqrt(d2);
				if (!selfSafe(crystalDamage(selfDist))) continue;
				if (crystalTargetDamage(e.x(), e.y(), e.z(), selfDist) < CRYSTAL_TARGET_MIN) continue;
				best = d2;
				hit = e;
			}
			if (hit != null) {
				game.attack(hit.id());
				Log.debug("crystal aura: attack crystal " + hit.id());
				return true;
			}
		}
		if (ticks < crystalWaitUntil || ticks % 5 != 0) return false; // wait after a placement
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
		Log.debug("crystal aura: place on " + bestX + " " + bestY + " " + bestZ + " (target damage ~"
				+ String.format(Locale.ROOT, "%.1f", bestDamage) + ")");
		crystalWaitUntil = ticks + 10;
		game.useOn(bestX, bestY, bestZ, Face.UP, !mainCrystal);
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
		int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] s : sides) {
			int tx = bx + s[0], ty = by, tz = bz + s[1];
			if (replaceable(game.blockAt(tx, ty, tz)) && !replaceable(game.blockAt(tx, ty - 1, tz))) {
				game.useOn(tx, ty - 1, tz, Face.UP, false);
				return true;
			}
		}
		return false;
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

	/** Elytra flight along the look direction without fireworks: Jump up, Sneak down, level hover otherwise. */
	private boolean elytraFly() {
		if (!on(Module.ELYTRA_FLY) || dead || game.screenOpen() || !game.fallFlying()) return false;
		double speed = config.elytraSpeed;
		double yaw = Math.toRadians(game.yaw());
		double dy = 0;
		if (game.isDown(Key.JUMP)) dy = ELYTRA_VERTICAL;
		else if (game.isDown(Key.SNEAK)) dy = -ELYTRA_VERTICAL;
		game.setVelocity(-Math.sin(yaw) * speed, dy, Math.cos(yaw) * speed);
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

	private boolean movement() {
		boolean free = !game.screenOpen() && !dead;
		hold(Key.USE, eating || throwingXp);
		hold(Key.FORWARD, free && on(Module.AUTO_WALK));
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

	private boolean noFall() {
		if (on(Module.NO_FALL) && !game.fallFlying() && game.fallDistance() > 2.5f) game.statusOnly();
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

	private boolean scaffold() {
		if (!on(Module.SCAFFOLD) || dead || game.screenOpen() || eating || throwingXp || swappedThisTick) return false;
		if (scaffoldCd > 0) {
			scaffoldCd--;
			return false;
		}
		if (!(game.isDown(Key.FORWARD) || game.isDown(Key.BACK) || game.isDown(Key.LEFT) || game.isDown(Key.RIGHT))) return false;
		if (game.onGround()) return false;
		double x = game.x(), y = game.y(), z = game.z();
		int bx = (int) Math.floor(x), bz = (int) Math.floor(z), under = (int) Math.floor(y - 0.5);
		if (!replaceable(game.blockAt(bx, under, bz))) return false;
		String solid = game.blockAt(bx, under - 1, bz);
		if (replaceable(solid) || isFluid(solid)) return false;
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
		int old = game.selectedSlot();
		if (slot != old) game.selectSlot(slot);
		game.useOn(bx, under - 1, bz, Face.UP, false);
		if (slot != old) game.selectSlot(old);
		scaffoldCd = 2;
		Log.debug("scaffold: bridge block at " + bx + " " + under + " " + bz);
		return false;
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
		if (!on(Module.TRACERS) && !on(Module.HOLE_ESP) && !on(Module.BREADCRUMBS) && !on(Module.NEW_CHUNKS)) return;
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
