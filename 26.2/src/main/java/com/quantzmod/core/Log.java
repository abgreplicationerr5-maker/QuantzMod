package com.quantzmod.core;

import java.util.*;
import java.util.function.Consumer;

/** All lines start with [QuantzMod] so they are easy to search in latest.log. */
public final class Log {
	public static Consumer<String> out = System.out::println;
	public static boolean verbose;
	private static final Map<String, Long> lastError = new HashMap<>();

	public static void info(String s) { out.accept("[QuantzMod] " + s); }
	public static void debug(String s) { if (verbose) out.accept("[QuantzMod/debug] " + s); }

	/** Repeats of the same error are limited to one every 10 seconds. */
	public static void error(String where, Throwable t) {
		long now = System.currentTimeMillis();
		if (now - lastError.getOrDefault(where, 0L) < 10_000) return;
		lastError.put(where, now);
		StringBuilder b = new StringBuilder("ERROR in " + where + ": " + t);
		Arrays.stream(t.getStackTrace()).limit(8).forEach(e -> b.append("\n    at ").append(e));
		out.accept("[QuantzMod] " + b);
	}
}
