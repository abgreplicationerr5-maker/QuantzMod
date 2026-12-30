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
		// One attack per tick: Player Aura goes first, then Mob Aura if no player was hit.
		if (!safe("player_aura", this::playerAura)) safe("aura", this::mobAura);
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
		if (savedFov > 0) game.setFov(savedFov);
		savedFov = -1;
		entities = List.of();
		blocks = List.of();
		players.clear();
		logouts.clear();
		ticks = 0;
		lastTotems = -1;
		dead = eating = nightVision = false;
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
		if (game.screenOpen() || dead || ticks % 2 != 0 || swappedThisTick) return false;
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

	/** Selects the best sword, axe or mace in the hotbar, if there is one. */
	private void pickWeapon() {
		int best = -1, score = weaponScore(game.item(game.selectedSlot()).id());
		if (score >= 0) best = game.selectedSlot();
		for (int i = 0; i < 9; i++) {
			int s = weaponScore(game.item(i).id());
			if (s > score) {
				score = s;
				best = i;
			}
		}
		if (best >= 0 && best != game.selectedSlot()) game.selectSlot(best);
	}

	/** Hits the nearest non-friend player inside real attack reach and in line of sight. */
	private boolean playerAura() {
		if (!on(Module.PLAYER_AURA) || dead || eating || game.screenOpen() || !game.attackReady()) return false;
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
		if (on(Module.PLAYER_WEAPON)) pickWeapon();
		game.attack(target.id());
		return true;
	}

	/** Hits the nearest hostile mob inside real attack reach and in line of sight. Player Aura is separate. */
	private boolean mobAura() {
		if (!on(Module.MOB_AURA) || dead || eating || game.screenOpen() || !game.attackReady()) return false;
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
		if (on(Module.AUTO_WEAPON)) pickWeapon();
		game.attack(target.id());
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
		hold(Key.USE, eating);
		hold(Key.FORWARD, free && on(Module.AUTO_WALK));
		hold(Key.SPRINT, free && on(Module.AUTO_SPRINT) && (on(Module.AUTO_WALK) || game.isDown(Key.FORWARD)));
		boolean afk = on(Module.ANTI_AFK) && ticks % 600 < 3;
		// Swim: tap jump on alternate ticks so a normal jump is still possible.
		hold(Key.JUMP, free && (on(Module.AUTO_JUMP) || afk || (on(Module.AUTO_SWIM) && swimming && ticks % 2 == 0)));
		hold(Key.SNEAK, free && on(Module.SNEAK_TOGGLE));
		hold(Key.ATTACK, free && !eating && on(Module.AUTO_MINE));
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
