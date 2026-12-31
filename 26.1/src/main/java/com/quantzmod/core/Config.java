package com.quantzmod.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Plain .properties file, so there is nothing extra to depend on. */
public final class Config {
	public final Set<Module> enabled = EnumSet.of(Module.WATERMARK, Module.ZOOM, Module.DURABILITY);
	public final Set<String> friends = new LinkedHashSet<>();
	public final Map<String, String> points = new LinkedHashMap<>();
	public int color = 0, disconnectHealth = 6, zoomFov = 30;
	/** GLFW key code that toggles COORDS in game (F9 by default). */
	public int coordsKey = 298, bindTrigger = 0, reconnectDelay = 5;
	/** Per-module keybinds: module -> GLFW key code. Saved as bind.<MODULE_ID>=<KEY_CODE>. */
	public final Map<Module, Integer> binds = new EnumMap<>(Module.class);
	public double flightSpeed = 1.0, elytraSpeed = 1.35;
	/** Anti-cheat profile: 0 = Strict (2b2t/Grim), 1 = Relaxed (6b6t/Vanilla). Saved as acMode=. */
	public int acMode = 0;
	/** Percentage of horizontal knockback kept by Anti Knockback; vertical is always kept. */
	public int velocityPercent = 15;
	/** Ticks between Crystal Aura attack/place actions (2 in Strict mode, 1 in Relaxed mode). */
	public int crystalDelay = 2;
	/** Delay of keep-alive replies in milliseconds for Ping Spoof; 0 turns the delay off. */
	public int pingSpoofMs = 750;
	private final Path file;

	public Config(Path file) {
		this.file = file;
		if (!Files.exists(file)) return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(file)) {
			p.load(r);
			if (p.containsKey("enabled")) {
				enabled.clear();
				for (String s : p.getProperty("enabled").split(",")) {
					for (Module m : Module.values()) if (m.name().equals(s)) enabled.add(m);
				}
			}
			for (String s : p.getProperty("friends", "").split(",")) if (!s.isBlank()) friends.add(s);
			for (String k : p.stringPropertyNames()) if (k.startsWith("point.")) points.put(k.substring(6), p.getProperty(k));
			color = number(p, "color", color, 0, 7);
			disconnectHealth = number(p, "disconnectHealth", disconnectHealth, 2, 18);
			zoomFov = number(p, "zoomFov", zoomFov, 30, 60);
			flightSpeed = decimal(p, "flightSpeed", flightSpeed, 0.1, 10.0);
			elytraSpeed = decimal(p, "elytraSpeed", elytraSpeed, 0.8, 2.5);
			acMode = number(p, "acMode", acMode, 0, 1);
			velocityPercent = number(p, "velocityPercent", velocityPercent, 0, 100);
			crystalDelay = number(p, "crystalDelay", crystalDelay, 1, 10);
			pingSpoofMs = number(p, "pingSpoofMs", pingSpoofMs, 0, 5000);
			coordsKey = Core.keyCode(p.getProperty("coordsKey", ""), coordsKey);
			bindTrigger = number(p, "bindTrigger", bindTrigger, 0, 3);
			reconnectDelay = number(p, "reconnectDelay", reconnectDelay, 1, 60);
			for (String k : p.stringPropertyNames()) {
				if (!k.startsWith("bind.")) continue;
				try {
					Module m = Module.valueOf(k.substring(5).trim());
					int code = Integer.parseInt(p.getProperty(k).trim());
					if (code > 0 && code < 1000) binds.put(m, code);
				} catch (IllegalArgumentException ignored) {
					// unknown module id or bad key code: skip this line
				}
			}
		} catch (IOException | IllegalArgumentException e) {
			Log.error("config load", e);
		}
	}

	private static int number(Properties p, String key, int fallback, int min, int max) {
		try {
			return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, "" + fallback).trim())));
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static double decimal(Properties p, String key, double fallback, double min, double max) {
		try {
			double v = Double.parseDouble(p.getProperty(key, "" + fallback).trim());
			return Double.isFinite(v) ? Math.max(min, Math.min(max, v)) : fallback;
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	public void save() {
		Properties p = new Properties();
		p.setProperty("enabled", String.join(",", enabled.stream().map(Enum::name).toList()));
		p.setProperty("friends", String.join(",", friends));
		points.forEach((k, v) -> p.setProperty("point." + k, v));
		p.setProperty("color", "" + color);
		p.setProperty("disconnectHealth", "" + disconnectHealth);
		p.setProperty("zoomFov", "" + zoomFov);
		p.setProperty("flightSpeed", "" + flightSpeed);
		p.setProperty("elytraSpeed", "" + elytraSpeed);
		p.setProperty("coordsKey", Core.keyName(coordsKey));
		p.setProperty("bindTrigger", "" + bindTrigger);
		p.setProperty("reconnectDelay", "" + reconnectDelay);
		p.setProperty("acMode", "" + acMode);
		p.setProperty("velocityPercent", "" + velocityPercent);
		p.setProperty("crystalDelay", "" + crystalDelay);
		p.setProperty("pingSpoofMs", "" + pingSpoofMs);
		for (Map.Entry<Module, Integer> e : binds.entrySet()) p.setProperty("bind." + e.getKey().name(), "" + e.getValue());
		try (Writer w = Files.newBufferedWriter(file)) {
			p.store(w, "QuantzMod");
		} catch (IOException e) {
			Log.error("config save", e);
		}
	}
}
