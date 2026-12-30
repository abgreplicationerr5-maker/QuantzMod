package com.quantzmod.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Plain .properties file, so there is nothing extra to depend on. */
public final class Config {
	public final Set<Module> enabled = EnumSet.of(Module.WATERMARK, Module.ZOOM, Module.DURABILITY, Module.COORDS);
	public final Set<String> friends = new LinkedHashSet<>();
	public final Map<String, String> points = new LinkedHashMap<>();
	public int color = 0, disconnectHealth = 6, zoomFov = 30;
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

	public void save() {
		Properties p = new Properties();
		p.setProperty("enabled", String.join(",", enabled.stream().map(Enum::name).toList()));
		p.setProperty("friends", String.join(",", friends));
		points.forEach((k, v) -> p.setProperty("point." + k, v));
		p.setProperty("color", "" + color);
		p.setProperty("disconnectHealth", "" + disconnectHealth);
		p.setProperty("zoomFov", "" + zoomFov);
		try (Writer w = Files.newBufferedWriter(file)) {
			p.store(w, "QuantzMod");
		} catch (IOException e) {
			Log.error("config save", e);
		}
	}
}
