package com.quantzmod.core;

import com.quantzmod.core.Game.*;
import java.util.*;
import java.util.function.Predicate;

public final class Hud {
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
	private static final String[] FACING = {"South (+Z)", "South-West", "West (-X)", "North-West", "North (-Z)", "North-East", "East (+X)", "South-East"};
	private static final int WHITE = 0xFFFFFFFF, GREY = 0xFFB9BFD4, RED = 0xFFFF6B6B, GOLD = 0xFFFFD166;
	private final Core core;
	private final Game g;
	private Canvas c;
	private int x, y;

	public Hud(Core core) { this.core = core; this.g = core.game; }

	public void draw(Canvas canvas) {
		if (!g.inWorld()) return;
		c = canvas;
		x = 4;
		y = 4;
		try {
			core.overlays(canvas);
			info();
			items();
			world();
			travel();
			alerts();
			moduleList();
		} catch (Throwable t) {
			Log.error("hud", t);
		}
	}

	private boolean on(Module m) { return core.on(m); }
	private void line(String s, int color) {
		if (y > c.screenHeight() - 50) {
			x += 190;
			y = 4;
		}
		if (x > c.screenWidth() / 2) return;
		c.text(s, x, y, color);
		y += 10;
	}

	private String at(double x, double py, double z) {
		return on(Module.HIDE_COORDS) ? "[hidden]" : (int) Math.floor(x) + " " + (int) Math.floor(py) + " " + (int) Math.floor(z);
	}

	public static String arrow(double dx, double dz, float yaw) {
		double to = Math.toDegrees(Math.atan2(-dx, dz)) - yaw;
		return ARROWS[Math.floorMod((int) Math.round(to / 45), 8)];
	}

	private String toward(double x, double py, double z) {
		return arrow(x - g.x(), z - g.z(), g.yaw()) + " " + (int) core.distance(x, py, z) + "m";
	}

	/** Saved point in the current dimension, or null. */
	private double[] pointAt(String key) {
		String saved = core.config.points.get(key);
		if (saved == null) return null;
		String[] p = saved.split(" ");
		if (p.length != 4 || !p[3].equals(g.dimension())) return null;
		try {
			return new double[] {Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])};
		} catch (NumberFormatException e) {
			Log.error("point " + key, e);
			return null;
		}
	}

	private static String compass(double dx, double dz) {
		double deg = Math.toDegrees(Math.atan2(-dx, dz));
		return new String[] {"S", "SW", "W", "NW", "N", "NE", "E", "SE"}[Math.floorMod((int) Math.round(deg / 45), 8)];
	}

	private static String bearing(double dx, double dz) {
		double deg = Math.toDegrees(Math.atan2(-dx, dz));
		if (deg < 0) deg += 360;
		return compass(dx, dz) + " " + (int) Math.round(deg) % 360 + " deg";
	}

	private static String dimName(String dim) {
		return switch (dim) {
			case "overworld" -> "Overworld";
			case "the_nether" -> "Nether";
			case "the_end" -> "End";
			default -> dim;
		};
	}

	private void info() {
		if (on(Module.WATERMARK)) line("QuantzMod", 0xFF000000 | core.accent());
		String dim = g.dimension();
		if (on(Module.COORDS)) line("XYZ " + at(g.x(), g.y(), g.z()), WHITE);
		if (on(Module.NETHER_COORDS) && !dim.equals("the_end")) {
			boolean nether = dim.equals("the_nether");
			double k = nether ? 8 : 0.125;
			line((nether ? "Overworld " : "Nether ") + at(g.x() * k, g.y(), g.z() * k), GREY);
		}
		if (on(Module.DIRECTION)) line("Facing " + FACING[Math.floorMod(Math.round(g.yaw() / 45), 8)], GREY);
		if (on(Module.SPAWN_DISTANCE) && !on(Module.HIDE_COORDS)) line("From 0,0: " + (int) Math.hypot(g.x(), g.z()) + "m", GREY);
		if (on(Module.FPS)) line(g.fps() + " FPS", GREY);
		if (on(Module.PING)) line(g.ping() + " ms", GREY);
		if (on(Module.SPEED)) line(String.format("%.1f m/s", core.speed), GREY);
		if (on(Module.CLOCK)) line("Time " + core.clock(), GREY);
		long s = core.sessionSeconds();
		if (on(Module.SESSION_TIME)) line(String.format("Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), GREY);
		if (on(Module.WORLD_DAY)) line("Day " + g.worldTime() / 24000, GREY);
		if (on(Module.VITALS)) line(String.format("HP %.1f  Food %d", g.health(), g.food()), WHITE);
		if (on(Module.ARMOR)) {
			for (int i = 39; i >= 36; i--) item(core.item(i));
		}
		if (on(Module.HELD_ITEM)) item(core.item(g.selectedSlot()));
		if (on(Module.DIMENSION)) line("Dimension " + dimName(dim), GREY);
		long dayTicks = Math.floorMod(g.worldTime(), 24000L);
		if (on(Module.TIME_OF_DAY)) {
			int hh = (int) ((dayTicks / 1000 + 6) % 24);
			int mm = (int) ((dayTicks % 1000) * 60 / 1000);
			line(String.format("World time %02d:%02d", hh, mm), GREY);
		}
		if (on(Module.DAYLIGHT_TIMER)) {
			long left = dayTicks < 13000 ? 13000 - dayTicks : 24000 - dayTicks;
			long secs = left / 20;
			line((dayTicks < 13000 ? "Night in " : "Day in ") + String.format("%d:%02d", secs / 60, secs % 60), GREY);
		}
		if (on(Module.ARMOR_PERCENT)) {
			double sum = 0;
			int pieces = 0;
			for (int i = 36; i <= 39; i++) {
				Item it = core.item(i);
				if (!it.empty() && it.max() > 0) {
					pieces++;
					sum += Math.max(0, it.left()) / (double) it.max();
				}
			}
			int pct = (int) Math.round(sum * 25);
			line("Armor " + pct + "% (" + pieces + "/4)", pct <= 25 ? RED : GREY);
		}
		if (on(Module.TOTEM_STATUS)) {
			boolean off = core.item(40).id().equals("minecraft:totem_of_undying");
			int spare = Math.max(0, core.count("minecraft:totem_of_undying") - (off ? 1 : 0));
			line("Totem: " + (off ? "offhand" : "NOT offhand") + ", spare " + spare, off ? WHITE : RED);
		}
		if (on(Module.COMBAT_TIMER)) {
			long since = System.currentTimeMillis() - core.hitAt;
			if (core.hitAt > 0 && since < 10000) line(String.format(Locale.ROOT, "Last hit %.1fs ago (-%.0f)", since / 1000.0, core.lastHit), GREY);
			else line("Last hit: none in 10s", GREY);
		}
		if (on(Module.NEAREST_PLAYER)) {
			Ent p = core.entities.stream().filter(e -> e.kind() == Kind.PLAYER).findFirst().orElse(null);
			line(p == null ? "Nearest player: none" : "Nearest player " + p.name() + (core.isFriend(p.name()) ? " [friend]" : "") + " " + toward(p.x(), p.y(), p.z()), p == null ? GREY : WHITE);
		}
		if (on(Module.NEAREST_HOSTILE)) {
			Ent e = core.entities.stream().filter(x -> x.kind() == Kind.HOSTILE).findFirst().orElse(null);
			line(e == null ? "Nearest hostile: none" : "Nearest hostile " + name(e.type()) + " " + toward(e.x(), e.y(), e.z()), e == null ? GREY : RED);
		}
		if (on(Module.NEAREST_ITEM)) {
			Ent e = core.entities.stream().filter(x -> x.kind() == Kind.ITEM).findFirst().orElse(null);
			line(e == null ? "Nearest item: none" : "Nearest item " + e.name() + " " + toward(e.x(), e.y(), e.z()), e == null ? GREY : GOLD);
		}
		if (on(Module.PLAYER_COUNT)) {
			int players = 0, friends = 0;
			for (Ent e : core.entities) {
				if (e.kind() != Kind.PLAYER) continue;
				players++;
				if (core.isFriend(e.name())) friends++;
			}
			line("Players " + players + (friends > 0 ? " (" + friends + " friend)" : ""), WHITE);
		}
		if (on(Module.VERTICAL_SPEED)) line(String.format(Locale.ROOT, "Vertical %+.1f m/s", core.fall), GREY);
	}

	private static String name(String id) { return id.substring(id.indexOf(':') + 1).replace('_', ' '); }

	private void item(Item it) {
		if (it.empty() || it.max() <= 0) return;
		line(name(it.id()) + " " + it.left() + "/" + it.max(), it.left() * 10 <= it.max() ? RED : GREY);
	}

	private void counter(Module m, String label, String... ids) {
		if (!on(m)) return;
		int n = 0;
		for (String id : ids) n += core.count("minecraft:" + id);
		line(label + " " + n, n == 0 ? RED : WHITE);
	}

	private void items() {
		counter(Module.TOTEM_COUNT, "Totems", "totem_of_undying");
		counter(Module.GAPPLE_COUNT, "Gapples", "golden_apple", "enchanted_golden_apple");
		counter(Module.PEARL_COUNT, "Pearls", "ender_pearl");
		counter(Module.CRYSTAL_COUNT, "Crystals", "end_crystal");
		counter(Module.ARROW_COUNT, "Arrows", "arrow", "spectral_arrow", "tipped_arrow");
		counter(Module.ROCKET_COUNT, "Rockets", "firework_rocket");
		counter(Module.XP_COUNT, "XP bottles", "experience_bottle");
		counter(Module.OBSIDIAN_COUNT, "Obsidian", "obsidian");
		counter(Module.COBWEB_COUNT, "Cobwebs", "cobweb");
		counter(Module.ECHEST_COUNT, "Ender Chests", "ender_chest");
		counter(Module.CHORUS_COUNT, "Chorus Fruit", "chorus_fruit");
		counter(Module.DIAMOND_COUNT, "Diamonds", "diamond");
		counter(Module.NETHERITE_COUNT, "Netherite Ingots", "netherite_ingot");
		counter(Module.ANCHOR_COUNT, "Respawn Anchors", "respawn_anchor");
		counter(Module.GLOWSTONE_COUNT, "Glowstone", "glowstone");
		counter(Module.WATER_COUNT, "Water Buckets", "water_bucket");
		counter(Module.TORCH_COUNT, "Torches", "torch");
		counter(Module.TNT_COUNT, "TNT", "tnt");
		counter(Module.IRON_COUNT, "Iron Ingots", "iron_ingot");
		counter(Module.GOLD_COUNT, "Gold Ingots", "gold_ingot");
		counter(Module.WIND_COUNT, "Wind Charges", "wind_charge");
		if (on(Module.FREE_SLOTS)) line("Free slots " + core.freeSlots(), WHITE);
	}

	private void list(String title, int color, Predicate<Ent> filter, boolean names) {
		List<Ent> found = core.entities.stream().filter(filter).toList();
		line(title + ": " + found.size(), color);
		for (Ent e : found.stream().limit(5).toList()) {
			line("  " + toward(e.x(), e.y(), e.z()) + " " + (names ? e.name() : name(e.type())) + "  " + at(e.x(), e.y(), e.z()), WHITE);
		}
	}

	private void blockList(String title, Predicate<Block> filter) {
		List<Block> found = new ArrayList<>(core.blocks.stream().filter(filter).toList());
		found.sort(Comparator.comparingDouble((Block b) -> core.distance(b.x(), b.y(), b.z())));
		line(title + ": " + found.size(), GOLD);
		for (Block b : found.stream().limit(5).toList()) {
			line("  " + toward(b.x() + 0.5, b.y(), b.z() + 0.5) + " " + name(b.id()) + "  " + at(b.x(), b.y(), b.z()), WHITE);
		}
	}

	private void world() {
		if (on(Module.PLAYER_FINDER)) list("Players", 0xFF000000 | core.accent(), e -> e.kind() == Kind.PLAYER, true);
		if (on(Module.MOB_COUNT)) {
			Map<Kind, Integer> n = new EnumMap<>(Kind.class);
			core.entities.forEach(e -> n.merge(e.kind(), 1, Integer::sum));
			line("Hostile " + n.getOrDefault(Kind.HOSTILE, 0) + "  Animals " + n.getOrDefault(Kind.PASSIVE, 0)
					+ "  Items " + n.getOrDefault(Kind.ITEM, 0), GREY);
		}
		if (on(Module.ITEM_FINDER)) list("Dropped items", GOLD, e -> e.kind() == Kind.ITEM, true);
		if (on(Module.STORAGE_FINDER)) blockList("Storage", b -> b.id().contains("chest") || b.id().contains("shulker") || b.id().contains("barrel"));
		if (on(Module.CHEST_FINDER)) blockList("Chests", b -> b.id().equals("minecraft:chest"));
		if (on(Module.BARREL_FINDER)) blockList("Barrels", b -> b.id().equals("minecraft:barrel"));
		if (on(Module.TRAPPED_CHEST_FINDER)) blockList("Trapped Chests", b -> b.id().equals("minecraft:trapped_chest"));
		if (on(Module.DISPENSER_FINDER)) blockList("Dispensers", b -> b.id().equals("minecraft:dispenser"));
		if (on(Module.DROPPER_FINDER)) blockList("Droppers", b -> b.id().equals("minecraft:dropper"));
		if (on(Module.CRAFTER_FINDER)) blockList("Crafters", b -> b.id().equals("minecraft:crafter"));
		if (on(Module.LECTERN_FINDER)) blockList("Lecterns", b -> b.id().equals("minecraft:lectern"));
		if (on(Module.JUKEBOX_FINDER)) blockList("Jukeboxes", b -> b.id().equals("minecraft:jukebox"));
		if (on(Module.CONDUIT_FINDER)) blockList("Conduits", b -> b.id().equals("minecraft:conduit"));
		if (on(Module.CAMPFIRE_FINDER)) blockList("Campfires", b -> b.id().endsWith("campfire"));
		if (on(Module.TRIAL_SPAWNER_FINDER)) blockList("Trial Spawners", b -> b.id().contains("trial_spawner"));
		if (on(Module.BANNER_FINDER)) blockList("Banners", b -> b.id().contains("banner"));
		if (on(Module.SKULL_FINDER)) blockList("Skulls & Heads", b -> b.id().contains("skull") || b.id().contains("head"));
		if (on(Module.BED_FINDER)) blockList("Beds", b -> b.id().endsWith("_bed"));
		if (on(Module.BELL_FINDER)) blockList("Bells", b -> b.id().equals("minecraft:bell"));
		if (on(Module.COMPARATOR_FINDER)) blockList("Comparators", b -> b.id().equals("minecraft:comparator"));
		if (on(Module.DAYLIGHT_FINDER)) blockList("Daylight Detectors", b -> b.id().equals("minecraft:daylight_detector"));
		if (on(Module.CHISELED_BOOKSHELF_FINDER)) blockList("Chiseled Bookshelves", b -> b.id().equals("minecraft:chiseled_bookshelf"));
		if (on(Module.POT_FINDER)) blockList("Decorated Pots", b -> b.id().equals("minecraft:decorated_pot"));
		if (on(Module.KITCHEN_FINDER)) blockList("Smokers & Blast Furnaces", b -> b.id().equals("minecraft:smoker") || b.id().equals("minecraft:blast_furnace"));
		if (on(Module.SPAWNER_FINDER)) blockList("Spawners", b -> b.id().contains("spawner"));
		if (on(Module.BEACON_FINDER)) blockList("Beacons", b -> b.id().equals("minecraft:beacon"));
		if (on(Module.ENDERCHEST_FINDER)) blockList("Placed Ender Chests", b -> b.id().contains("ender_chest"));
		if (on(Module.SHULKER_FINDER)) blockList("Placed Shulkers", b -> b.id().contains("shulker"));
		if (on(Module.HOPPER_FINDER)) blockList("Hoppers", b -> b.id().contains("hopper"));
		if (on(Module.FURNACE_FINDER)) blockList("Furnaces", b -> b.id().contains("furnace"));
		if (on(Module.SIGN_FINDER)) blockList("Signs", b -> b.id().contains("sign"));
		if (on(Module.BREWING_FINDER)) blockList("Brewing Stands", b -> b.id().contains("brewing"));
		if (on(Module.VAULT_FINDER)) blockList("Vaults", b -> b.id().contains("vault"));
		if (on(Module.BASE_DETECTOR)) {
			// Eight or more containers in one chunk usually means someone built there.
			Map<String, Integer> chunks = new HashMap<>();
			for (Block b : core.blocks) {
				if (b.id().contains("chest") || b.id().contains("shulker") || b.id().contains("barrel") || b.id().contains("hopper"))
					chunks.merge((b.x() >> 4) + " " + (b.z() >> 4), 1, Integer::sum);
			}
			chunks.entrySet().stream().filter(e -> e.getValue() >= 8).limit(3).forEach(e -> {
				String[] p = e.getKey().split(" ");
				int bx = Integer.parseInt(p[0]) * 16 + 8, bz = Integer.parseInt(p[1]) * 16 + 8;
				line("Possible base " + toward(bx, g.y(), bz) + "  " + at(bx, g.y(), bz) + " (" + e.getValue() + ")", GOLD);
			});
		}
		if (on(Module.RARE_DROPS)) list("Rare drops", GOLD, e -> e.kind() == Kind.ITEM
				&& List.of("Shulker", "Netherite", "Totem", "Elytra", "Enchanted Golden").stream().anyMatch(e.name()::contains), true);
		if (on(Module.LOGOUT_SPOTS)) {
			for (Ent e : core.logoutSpots()) line("Logged out: " + e.name() + " " + toward(e.x(), e.y(), e.z()) + "  " + at(e.x(), e.y(), e.z()), GOLD);
		}
		if (on(Module.WAYPOINTS)) point("Waypoint", "waypoint");
		if (on(Module.DEATH_POINT)) point("Last death", "death");
	}

	private void point(String label, String key) {
		String saved = core.config.points.get(key);
		if (saved == null) return;
		String[] p = saved.split(" ");
		if (p.length != 4 || !p[3].equals(g.dimension())) return;
		try {
			int x = Integer.parseInt(p[0]), py = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]);
			line(label + " " + toward(x + 0.5, py, z + 0.5) + "  " + at(x, py, z), GREY);
		} catch (NumberFormatException e) {
			Log.error("waypoint", e);
		}
	}

	private boolean near(String type, int range) {
		return core.entities.stream().anyMatch(e -> e.type().equals(type) && core.distance(e.x(), e.y(), e.z()) < range);
	}

	private void travel() {
		if (on(Module.NAVIGATOR)) line(core.navigatorStatus(), GREY);
		if (on(Module.ETA)) {
			String saved = core.config.points.get("waypoint");
			String[] p = saved == null ? new String[0] : saved.split(" ");
			if (p.length == 4 && p[3].equals(g.dimension()) && core.speed > 1) {
				try {
					long s = (long) (Math.hypot(Integer.parseInt(p[0]) - g.x(), Integer.parseInt(p[2]) - g.z()) / core.speed);
					line(String.format("ETA %d:%02d", s / 60, s % 60), GREY);
				} catch (NumberFormatException e) {
					Log.error("eta", e);
				}
			}
		}
		double[] wp = pointAt("waypoint");
		double[] dp = pointAt("death");
		if (wp != null) {
			if (on(Module.WAYPOINT_DISTANCE)) line("Waypoint " + (int) core.distance(wp[0] + 0.5, wp[1], wp[2] + 0.5) + "m away", GREY);
			if (on(Module.WAYPOINT_DY)) line(String.format(Locale.ROOT, "Waypoint dy %+dm", Math.round(wp[1] - g.y())), GREY);
			if (on(Module.WAYPOINT_BEARING)) {
				double dx = wp[0] + 0.5 - g.x(), dz = wp[2] + 0.5 - g.z();
				line("Waypoint heading " + bearing(dx, dz), GREY);
			}
		}
		if (dp != null) {
			if (on(Module.DEATH_DISTANCE)) line("Death " + (int) core.distance(dp[0] + 0.5, dp[1], dp[2] + 0.5) + "m away", GREY);
			if (on(Module.DEATH_BEARING)) {
				double dx = dp[0] + 0.5 - g.x(), dz = dp[2] + 0.5 - g.z();
				line("Death heading " + bearing(dx, dz), GREY);
			}
		}
		if (on(Module.AVG_SPEED)) line(String.format(Locale.ROOT, "Avg %.1f m/s", core.travelled / Math.max(1, core.sessionSeconds())), GREY);
		if (on(Module.REGION_COORDS) && !on(Module.HIDE_COORDS)) {
			line("Region r." + ((int) Math.floor(g.x()) >> 9) + "." + ((int) Math.floor(g.z()) >> 9), GREY);
		}
		if (on(Module.TRAVELLED)) line("Travelled " + (long) core.travelled + "m", GREY);
		if (on(Module.TOP_SPEED)) line(String.format("Top %.1f m/s", core.topSpeed), GREY);
		if (on(Module.HIGHWAY) && !on(Module.HIDE_COORDS)) {
			double ax = Math.abs(g.x()), az = Math.abs(g.z());
			line(String.format("Off axis %.0f  diagonal %.0f", Math.min(ax, az), Math.abs(ax - az) / Math.sqrt(2)), GREY);
		}
		Item chest = core.item(38);
		// Elytra lose about one durability per second (more with Unbreaking).
		if (on(Module.ELYTRA_TIME) && chest.id().equals("minecraft:elytra")) line("Elytra at least " + chest.left() / 60 + " min", GREY);
		if (on(Module.CHUNK_POS) && !on(Module.HIDE_COORDS)) {
			int bx = (int) Math.floor(g.x()), bz = (int) Math.floor(g.z());
			line("Chunk " + (bx >> 4) + " " + (bz >> 4) + " at " + (bx & 15) + " " + (bz & 15), GREY);
		}
		if (on(Module.PORTAL_CALC)) {
			String saved = core.config.points.get("waypoint");
			String[] p = saved == null ? new String[0] : saved.split(" ");
			if (p.length == 4 && !p[3].equals("the_end")) {
				try {
					double k = p[3].equals("the_nether") ? 8 : 0.125;
					line("Portal for waypoint " + at(Integer.parseInt(p[0]) * k, Integer.parseInt(p[1]), Integer.parseInt(p[2]) * k), GREY);
				} catch (NumberFormatException e) {
					Log.error("portal", e);
				}
			}
		}
	}

	private void alerts() {
		List<String> a = new ArrayList<>();
		if (on(Module.LOW_HEALTH) && g.health() <= 8) a.add("LOW HEALTH");
		if (on(Module.LOW_FOOD) && g.food() <= 6) a.add("LOW FOOD");
		if (on(Module.LOW_TOTEMS) && core.count("minecraft:totem_of_undying") <= 1) a.add("NO SPARE TOTEM");
		if (on(Module.INVENTORY_FULL) && core.freeSlots() == 0) a.add("INVENTORY FULL");
		if (on(Module.VOID_ALERT) && (g.dimension().equals("overworld") ? g.y() < -64 : g.y() < 0)) a.add("VOID BELOW");
		if (on(Module.CREEPER_ALERT) && core.entities.stream().anyMatch(e -> e.type().equals("minecraft:creeper") && core.distance(e.x(), e.y(), e.z()) < 8)) a.add("CREEPER NEARBY");
		if (on(Module.TNT_ALERT) && near("minecraft:tnt", 16)) a.add("TNT NEARBY");
		if (on(Module.CRYSTAL_ALERT) && near("minecraft:end_crystal", 10)) a.add("CRYSTAL NEARBY");
		if (on(Module.WARDEN_ALERT) && near("minecraft:warden", 40)) a.add("WARDEN NEARBY");
		if (on(Module.PHANTOM_ALERT) && near("minecraft:phantom", 24)) a.add("PHANTOM NEARBY");
		if (on(Module.GHAST_ALERT) && near("minecraft:ghast", 64)) a.add("GHAST NEARBY");
		if (on(Module.WITHER_ALERT) && near("minecraft:wither", 64)) a.add("WITHER NEARBY");
		boolean elytra = core.item(38).id().equals("minecraft:elytra");
		if (on(Module.NO_WATER) && g.dimension().equals("overworld") && core.count("minecraft:water_bucket") == 0) a.add("NO WATER BUCKET");
		if (on(Module.NO_FOOD) && java.util.stream.IntStream.range(0, 36).noneMatch(i -> core.item(i).food())) a.add("OUT OF FOOD");
		if (on(Module.NO_ROCKETS) && elytra && core.count("minecraft:firework_rocket") == 0) a.add("NO ROCKETS");
		if (on(Module.STRANGER_CLOSE) && core.entities.stream().anyMatch(e -> e.kind() == Kind.PLAYER && !core.isFriend(e.name())
				&& core.distance(e.x(), e.y(), e.z()) < 16)) a.add("STRANGER CLOSE");
		if (on(Module.ARMOR_MISSING) && java.util.stream.IntStream.range(36, 40).anyMatch(i -> core.item(i).empty())) a.add("MISSING ARMOR");
		if (on(Module.BIG_HIT) && System.currentTimeMillis() - core.hitAt < 2000) a.add("TOOK " + (int) core.lastHit + " DAMAGE");
		if (on(Module.FALLING) && core.fall > 15) a.add("FALLING FAST");
		boolean offhandTotem = core.item(40).id().equals("minecraft:totem_of_undying");
		Item held = core.item(g.selectedSlot());
		if (on(Module.NO_PEARLS) && core.count("minecraft:ender_pearl") == 0) a.add("NO ENDER PEARLS");
		if (on(Module.NO_CRYSTALS) && core.count("minecraft:end_crystal") == 0) a.add("NO END CRYSTALS");
		if (on(Module.NO_GAPPLES) && core.count("minecraft:golden_apple") + core.count("minecraft:enchanted_golden_apple") == 0) a.add("NO GOLDEN APPLES");
		if (on(Module.LOW_ROCKETS) && elytra && core.count("minecraft:firework_rocket") < 8) a.add("LOW ROCKETS");
		if (on(Module.SHIELD_LOW)) {
			Item sh = core.item(40);
			if (sh.id().endsWith("shield") && sh.max() > 0 && sh.left() * 6 <= sh.max()) a.add("SHIELD ALMOST BROKEN");
		}
		if (on(Module.BOW_NO_ARROWS) && held.id().endsWith("bow")
				&& core.count("minecraft:arrow") + core.count("minecraft:spectral_arrow") + core.count("minecraft:tipped_arrow") == 0) a.add("NO ARROWS");
		if (on(Module.FRIEND_NEARBY) && core.entities.stream().anyMatch(e -> e.kind() == Kind.PLAYER && core.isFriend(e.name())
				&& core.distance(e.x(), e.y(), e.z()) < 16)) a.add("FRIEND NEARBY");
		double[] wpNear = pointAt("waypoint");
		if (on(Module.WAYPOINT_NEAR) && wpNear != null && core.distance(wpNear[0] + 0.5, wpNear[1], wpNear[2] + 0.5) < 48) a.add("WAYPOINT NEARBY");
		if (on(Module.LOGOUT_NEARBY) && core.logoutSpots().stream().anyMatch(e -> core.distance(e.x(), e.y(), e.z()) < 32)) a.add("LOGOUT SPOT NEARBY");
		if (on(Module.LOW_OBSIDIAN) && core.count("minecraft:obsidian") < 16) a.add("LOW OBSIDIAN");
		if (on(Module.LOW_XP) && core.count("minecraft:experience_bottle") < 16) a.add("LOW XP BOTTLES");
		if (on(Module.OFFHAND_NO_TOTEM) && !offhandTotem && core.count("minecraft:totem_of_undying") > 0) a.add("TOTEM NOT IN OFFHAND");
		if (on(Module.DURABILITY)) {
			for (int i : new int[] {g.selectedSlot(), 36, 37, 38, 39, 40}) {
				Item it = core.item(i);
				if (it.max() > 0 && it.left() * 10 <= it.max()) a.add(name(it.id()).toUpperCase(Locale.ROOT) + " ALMOST BROKEN");
			}
		}
		int ay = c.screenHeight() / 2 + 20;
		for (String s : a) {
			c.text("⚠ " + s, (c.screenWidth() - c.width("⚠ " + s)) / 2, ay, RED);
			ay += 11;
			if (ay > c.screenHeight() - 60) break;
		}
	}

	private void moduleList() {
		if (!on(Module.MODULE_LIST)) return;
		List<String> names = new ArrayList<>(core.config.enabled.stream().map(m -> m.label).toList());
		names.sort(Comparator.comparingInt((String s) -> c.width(s)).reversed());
		int ry = 4;
		for (String s : names) {
			if (ry > c.screenHeight() - 20) break;
			c.text(s, c.screenWidth() - c.width(s) - 4, ry, 0xFF000000 | core.accent());
			ry += 10;
		}
	}
}
