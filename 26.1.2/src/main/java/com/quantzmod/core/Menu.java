package com.quantzmod.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Click GUI. The window follows the screen size, so it also fits small GUI scales.
 * Every control is registered as a hit box while drawing; clicks use those boxes.
 */
public final class Menu {
	private static final int TEXT = 0xFFF1F3FA, MUTED = 0xFF8A90A8, DIM = 0xFF5D6380;
	private static final int CARD = 0xFF1A1D2C, HOVER = 0xFF2A2E44, TRACK = 0xFF3A3F55;
	private static final int BORDER = 0xFF272B40, PANEL = 0xFF12141F, SIDEBAR = 0xFF0E1018;
	private static final String[] NAV = {"VISUAL", "HUD", "ITEMS", "WORLD", "ALERTS", "AUTO", "TRAVEL", "SETTINGS"};
	private static final int[] NAV_COLORS = {0xFFA78BFA, 0xFF6EC6FF, 0xFFFFD166, 0xFF4ADE80, 0xFFFF6B6B, 0xFF35F2C0, 0xFFFFA657, 0xFFB9BFD4};

	private final Core core;
	private final Module[] all = Module.values();
	private final List<Hit> hits = new ArrayList<>();
	private Module.Tab tab = Module.Tab.VISUAL;
	private boolean settings, searchFocused;
	private String query = "";
	private int page, pages = 1;
	private int winX, winY, winW, winH;
	private String hovered = "";
	public double mouseX, mouseY;

	private record Hit(int x, int y, int w, int h, Runnable action) {}

	public Menu(Core core) { this.core = core; }

	public void draw(Canvas c) {
		hits.clear();
		hovered = "";
		int sw = c.screenWidth(), sh = c.screenHeight();
		winW = Math.min(Math.min(760, sw - 12), sw);
		winH = Math.min(Math.min(470, sh - 12), sh);
		winW = Math.max(260, winW);
		winH = Math.max(210, winH);
		winX = (sw - winW) / 2;
		winY = (sh - winH) / 2;
		int sbW = winW < 560 ? 112 : 148;
		int headerH = 34, footerH = 24;
		int contentX = winX + sbW + 12;
		int contentW = winW - sbW - 24;
		int topY = winY + headerH + 10;
		int footerY = winY + winH - footerH;
		int accent = 0xFF000000 | core.accent();

		c.fill(0, 0, sw, sh, 0x66000000);
		rrect(c, winX + 2, winY + 4, winW, winH, 10, 0x55000000);
		box(c, winX, winY, winW, winH, 9, PANEL, 0xFF303552);
		rrect(c, winX + 1, winY + 1, sbW - 1, winH - 2, 8, SIDEBAR);
		c.fill(winX + sbW, winY + 1, winX + sbW + 1, winY + winH - 1, 0xFF252A40);

		// Brand
		int brandY = winY + 9;
		rrect(c, winX + 10, brandY, 17, 17, 5, accent);
		String q = "Q";
		c.text(q, winX + 10 + (17 - c.width(q)) / 2, brandY + 5, 0xFF0E1018);
		int bx = winX + 32;
		c.text("QUANTZ", bx, brandY + 5, TEXT);
		c.text("MOD", bx + c.width("QUANTZ") + 3, brandY + 5, accent);

		// Header: search or view title, plus active counter
		int searchY = winY + 7;
		if (settings) {
			c.text("Client settings", contentX, searchY + 6, MUTED);
		} else {
			int statW = c.width((core.config.enabled.size() + " on"));
			int searchW = Math.min(230, Math.max(80, contentW - statW - 16));
			drawSearch(c, contentX, searchY, searchW, 20);
		}
		String stat = winW < 430 ? core.config.enabled.size() + " on" : core.config.enabled.size() + " ON  /  " + all.length;
		c.text(stat, winX + winW - 12 - c.width(stat), searchY + 6, MUTED);

		// Sidebar navigation
		int navX = winX + 8, navW = sbW - 16;
		int capY = winY + headerH + 3;
		c.text("CATEGORIES", navX + 4, capY, DIM);
		int navY = capY + 11;
		int navH = winH < 260 ? 18 : (winH < 370 ? 22 : 25);
		int navGap = winH < 260 ? 2 : 3;
		for (int i = 0; i < NAV.length; i++) {
			int ny = navY + i * (navH + navGap);
			boolean isSettings = i == NAV.length - 1;
			boolean selected = isSettings ? settings : (!settings && tab.ordinal() == i);
			boolean hov = inside(navX, ny, navW, navH);
			int color = NAV_COLORS[i];
			if (selected) {
				rrect(c, navX, ny, navW, navH, 5, 0xFF20263A);
				c.fill(navX + 2, ny + 5, navX + 4, ny + navH - 5, color);
			} else if (hov) {
				rrect(c, navX, ny, navW, navH, 5, 0xFF181C2B);
			}
			if (!isSettings) c.fill(navX + 10, ny + navH / 2 - 2, navX + 14, ny + navH / 2 + 2, color);
			c.text(NAV[i], navX + (isSettings ? 10 : 19), ny + (navH - 8) / 2, selected ? TEXT : (hov ? TEXT : MUTED));
			if (!isSettings) {
				Module.Tab tt = Module.Tab.values()[i];
				int on = 0, total = 0;
				for (Module m : all) if (m.tab == tt) {
					total++;
					if (core.on(m)) on++;
				}
				String cnt = on + "/" + total;
				c.text(cnt, navX + navW - 6 - c.width(cnt), ny + (navH - 8) / 2, selected ? color : DIM);
			}
			final int idx = i;
			final boolean settingsItem = isSettings;
			hit(navX, ny, navW, navH, () -> {
				settings = settingsItem;
				if (!settingsItem) tab = Module.Tab.values()[idx];
				page = 0;
				searchFocused = false;
			});
		}
		if (winH >= 350) {
			int ky = winY + winH - footerH - 63;
			c.text("KEYS", navX + 4, ky, DIM);
			String[][] keys = {{"RAlt", "Menu"}, {"C", "Zoom"}, {"B", "Waypoint"}, {"N", "Friend"}};
			for (int i = 0; i < keys.length; i++) {
				c.text(keys[i][0], navX + 4, ky + 11 + i * 10, MUTED);
				c.text(keys[i][1], navX + 38, ky + 11 + i * 10, DIM);
			}
		}

		// Main area
		if (settings) {
			drawSettings(c, contentX, topY, contentW, footerY - topY - 8, accent);
		} else {
			int tc = NAV_COLORS[tab.ordinal()];
			c.text(tab.name(), contentX, topY, tc);
			int total = 0, on = 0;
			for (Module m : all) if (m.tab == tab) {
				total++;
				if (core.on(m)) on++;
			}
			c.text(total + " modules  /  " + on + " on", contentX + c.width(tab.name()) + 8, topY, DIM);

			String filter = query.trim().toLowerCase(Locale.ROOT);
			List<Module> list = new ArrayList<>();
			for (Module m : all) {
				if (m.tab == tab && (filter.isEmpty() || m.label.toLowerCase(Locale.ROOT).contains(filter))) list.add(m);
			}
			int listX = contentX, listY = topY + 17;
			int listH = footerY - 8 - listY;
			int cols = contentW >= 430 ? 2 : 1;
			int gapX = 6, gapY = 4, cardH = 22;
			int rows = Math.max(1, (listH + gapY) / (cardH + gapY));
			int pageSize = rows * cols;
			pages = Math.max(1, (list.size() + pageSize - 1) / pageSize);
			page = Math.max(0, Math.min(page, pages - 1));
			int cardW = (contentW - gapX * (cols - 1)) / cols;

			int nextX = contentX + contentW - 18, btnY = topY - 4, btnH = 16;
			int prevX = nextX - 18 - 40;
			drawPageBtn(c, prevX, btnY, "<", page > 0, () -> { if (page > 0) page--; });
			drawPageBtn(c, nextX, btnY, ">", page < pages - 1, () -> { if (page < pages - 1) page++; });
			String pg = (page + 1) + " / " + pages;
			c.text(pg, prevX + 18 + (40 - c.width(pg)) / 2, topY, MUTED);

			if (list.isEmpty()) {
				int my = listY + 24;
				String msg = "No modules match \"" + query.trim() + "\"";
				c.text(msg, contentX + (contentW - c.width(msg)) / 2, my, MUTED);
				int bw = 86, bxx = contentX + (contentW - bw) / 2, byy = my + 16;
				boolean bh = inside(bxx, byy, bw, 20);
				box(c, bxx, byy, bw, 20, 5, bh ? HOVER : CARD, BORDER);
				String bl = "Clear search";
				c.text(bl, bxx + (bw - c.width(bl)) / 2, byy + 6, TEXT);
				hit(bxx, byy, bw, 20, () -> {
					query = "";
					searchFocused = false;
					page = 0;
				});
			}

			int start = page * pageSize;
			for (int idx = start; idx < Math.min(list.size(), start + pageSize); idx++) {
				int rel = idx - start;
				int col = rel % cols, row = rel / cols;
				int cx = listX + col * (cardW + gapX), cy = listY + row * (cardH + gapY);
				Module m = list.get(idx);
				boolean enabled = core.on(m);
				boolean hov = inside(cx, cy, cardW, cardH);
				if (hov) hovered = m.label + (enabled ? "  ON" : "  OFF");
				int fill = enabled ? (hov ? 0xFF232B45 : 0xFF1C2337) : (hov ? HOVER : CARD);
				int border = enabled ? (hov ? 0xFF3D4A72 : 0xFF2B3654) : (hov ? 0xFF3D4360 : BORDER);
				box(c, cx, cy, cardW, cardH, 6, fill, border);
				rrect(c, cx + 7, cy + cardH / 2 - 3, 6, 6, 3, enabled ? accent : 0xFF3A3F55);
				c.text(m.label, cx + 17, cy + (cardH - 8) / 2, enabled ? TEXT : MUTED);
				int tx = cx + cardW - 28, ty = cy + 6;
				rrect(c, tx, ty, 20, 10, 5, enabled ? accent : TRACK);
				rrect(c, enabled ? tx + 12 : tx + 2, ty + 2, 6, 6, 3, enabled ? 0xFF11131E : MUTED);
				hit(cx, cy, cardW, cardH, () -> core.toggle(m));
			}
		}

		// Footer
		c.fill(winX + 1, footerY, winX + winW - 1, footerY + 1, 0xFF252A40);
		String hint = settings ? "Settings save instantly" : "Click to toggle  |  Wheel flips pages";
		c.text(hint, contentX, footerY + 8, DIM);
		if (!hovered.isEmpty() && contentX + c.width(hint) + 14 + c.width(hovered) <= winX + winW - 10) {
			c.text(hovered, winX + winW - 10 - c.width(hovered), footerY + 8, accent);
		}
	}

	private void drawSearch(Canvas c, int x, int y, int w, int h) {
		boolean hov = inside(x, y, w, h);
		box(c, x, y, w, h, 6, searchFocused ? 0xFF171B2B : (hov ? 0xFF161A29 : 0xFF11131E),
				searchFocused ? (0xFF000000 | core.accent()) : (hov ? 0xFF3A4160 : BORDER));
		int ty = y + (h - 8) / 2;
		if (query.isEmpty() && !searchFocused) {
			c.text("Search modules...", x + 8, ty, DIM);
		} else {
			c.text(query, x + 8, ty, TEXT);
			if (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
				int cur = x + 8 + c.width(query) + 1;
				c.fill(cur, y + 5, cur + 1, y + h - 5, 0xFF000000 | core.accent());
			}
		}
		hit(x, y, w, h, () -> searchFocused = true);
		if (!query.isEmpty()) {
			int cw = 12, bx = x + w - cw - 4, by = y + (h - 10) / 2;
			boolean ch = inside(bx, by, cw, 10);
			rrect(c, bx, by, cw, 10, 3, ch ? 0xFF3D4360 : 0xFF262B40);
			String xs = "x";
			c.text(xs, bx + (cw - c.width(xs)) / 2, ty, ch ? TEXT : MUTED);
			hit(bx - 2, y, cw + 4, h, () -> {
				query = "";
				page = 0;
				searchFocused = true;
			});
		}
	}

	private void drawPageBtn(Canvas c, int x, int y, String label, boolean active, Runnable action) {
		boolean hov = active && inside(x, y, 18, 16);
		box(c, x, y, 18, 16, 5, hov ? HOVER : CARD, hov ? 0xFF3D4A72 : BORDER);
		c.text(label, x + (18 - c.width(label)) / 2, y + 4, active ? (hov ? TEXT : MUTED) : 0xFF3A3F55);
		if (active) hit(x, y, 18, 16, action);
	}

	private void miniBtn(Canvas c, int x, int y, String label, boolean active, Runnable action) {
		boolean hov = active && inside(x, y, 16, 16);
		box(c, x, y, 16, 16, 5, hov ? HOVER : CARD, hov ? 0xFF3D4A72 : BORDER);
		c.text(label, x + (16 - c.width(label)) / 2, y + 4, active ? (hov ? TEXT : MUTED) : 0xFF3A3F55);
		if (active) hit(x, y, 16, 16, action);
	}

	private void drawSettings(Canvas c, int x, int y, int w, int h, int accent) {
		c.text("SETTINGS", x, y, accent);
		c.text("Saved to quantzmod.properties", x + c.width("SETTINGS") + 8, y, DIM);
		int cy = y + 17;

		// Accent color
		int cardH = 42;
		box(c, x, cy, w, cardH, 6, CARD, BORDER);
		c.text("Accent color", x + 10, cy + 8, TEXT);
		c.text(Core.COLOR_NAMES[core.config.color], x + 10, cy + 21, MUTED);
		int sw = w < 360 ? 11 : 15;
		int gap = w < 360 ? 3 : 4;
		int total = 8 * sw + 7 * gap;
		int sx = x + w - total - 10, sy = cy + (cardH - sw) / 2;
		for (int i = 0; i < 8; i++) {
			int bx = sx + i * (sw + gap);
			boolean sel = core.config.color == i;
			boolean hov = inside(bx - 2, sy - 2, sw + 4, sw + 4);
			if (sel || hov) rrect(c, bx - 2, sy - 2, sw + 4, sw + 4, 5, sel ? accent : 0xFF4A5274);
			swatch(c, bx, sy, sw, i);
			final int idx = i;
			hit(bx - 2, sy - 2, sw + 4, sw + 4, () -> {
				core.config.color = idx;
				core.config.save();
				Log.info("accent color: " + Core.COLOR_NAMES[idx]);
			});
		}
		cy += cardH + 4;

		// Disconnect health
		cardH = 30;
		box(c, x, cy, w, cardH, 6, CARD, BORDER);
		c.text("Disconnect at low health", x + 10, cy + (cardH - 8) / 2, TEXT);
		int btn = 16, gap2 = 4, valW = 44, by = cy + (cardH - btn) / 2;
		int plusX = x + w - 10 - btn, valX = plusX - gap2 - valW, minusX = valX - gap2 - btn;
		miniBtn(c, minusX, by, "-", core.config.disconnectHealth > 2, () -> {
			core.config.disconnectHealth = Math.max(2, core.config.disconnectHealth - 2);
			core.config.save();
			Log.info("disconnect health: " + core.config.disconnectHealth);
		});
		String hp = core.config.disconnectHealth + " HP";
		c.text(hp, valX + (valW - c.width(hp)) / 2, cy + (cardH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.disconnectHealth < 18, () -> {
			core.config.disconnectHealth = Math.min(18, core.config.disconnectHealth + 2);
			core.config.save();
			Log.info("disconnect health: " + core.config.disconnectHealth);
		});
		cy += cardH + 4;

		// Zoom FOV
		box(c, x, cy, w, cardH, 6, CARD, BORDER);
		c.text("Zoom FOV", x + 10, cy + (cardH - 8) / 2, TEXT);
		by = cy + (cardH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.zoomFov > 30, () -> {
			core.config.zoomFov = Math.max(30, core.config.zoomFov - 5);
			core.config.save();
			Log.info("zoom fov: " + core.config.zoomFov);
		});
		String fov = core.config.zoomFov + " FOV";
		c.text(fov, valX + (valW - c.width(fov)) / 2, cy + (cardH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.zoomFov < 60, () -> {
			core.config.zoomFov = Math.min(60, core.config.zoomFov + 5);
			core.config.save();
			Log.info("zoom fov: " + core.config.zoomFov);
		});
		cy += cardH + 4;

		// Debug logging
		box(c, x, cy, w, cardH, 6, CARD, BORDER);
		c.text("Debug logging", x + 10, cy + (cardH - 8) / 2, TEXT);
		boolean dbg = core.on(Module.DEBUG_LOG);
		int tx = x + w - 30, ty = cy + (cardH - 10) / 2;
		rrect(c, tx, ty, 20, 10, 5, dbg ? accent : TRACK);
		rrect(c, dbg ? tx + 12 : tx + 2, ty + 2, 6, 6, 3, dbg ? 0xFF11131E : MUTED);
		hit(x, cy, w, cardH, () -> core.toggle(Module.DEBUG_LOG));
		cy += cardH + 4;

		// Live diagnostics
		if (cy + 42 <= y + h) {
			box(c, x, cy, w, 42, 6, CARD, BORDER);
			String hooks = "Glow hooks: outline " + (Core.glowHookRan ? "OK" : "not run") + ", color " + (Core.colorHookRan ? "OK" : "not run");
			c.text(hooks, x + 10, cy + 8, Core.glowHookRan || Core.colorHookRan ? MUTED : 0xFFFFD166);
			String info = "Active: " + core.config.enabled.size() + " / " + all.length
					+ "   Waypoint: " + (core.config.points.containsKey("waypoint") ? "set" : "not set")
					+ "   Friends: " + core.config.friends.size();
			c.text(info, x + 10, cy + 21, DIM);
			String tip = "Glow modules need the outline hook. Missing hooks are logged once.";
			if (c.width(tip) <= w - 20) c.text(tip, x + 10, cy + 31, DIM);
		}
	}

	private static void swatch(Canvas c, int x, int y, int s, int i) {
		int[] colors = {0xFF35F2C0, 0xFFFF79C6, 0xFF35F2C0, 0xFFA78BFA, 0xFFFF79C6, 0xFFFFD166, 0xFFFF5C5C, 0xFFFFFFFF};
		rrect(c, x, y, s, s, 4, colors[i]);
		if (i == 0) c.fill(x + s / 2 + 1, y + 2, x + s - 2, y + s - 2, 0xFFA78BFA);
		if (i == 1) {
			c.fill(x + 2, y + 2, x + s / 2, y + s / 2, 0xFF35F2C0);
			c.fill(x + s / 2, y + s / 2, x + s - 2, y + s - 2, 0xFFFFD166);
		}
	}

	public void click(int sw, int sh, double mx, double my) {
		mouseX = mx;
		mouseY = my;
		if (mx < winX || mx >= winX + winW || my < winY || my >= winY + winH) {
			searchFocused = false;
			return;
		}
		searchFocused = false;
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit h = hits.get(i);
			if (mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h) {
				h.action.run();
				return;
			}
		}
	}

	public boolean scroll(double delta) {
		if (settings || delta == 0) return false;
		page = Math.max(0, Math.min(pages - 1, page - (delta > 0 ? 1 : -1)));
		return true;
	}

	public boolean typeChar(char ch) {
		if (!searchFocused || settings) return false;
		if (!(Character.isLetterOrDigit(ch) || ch == ' ' || ch == '-' || ch == '_' || ch == '.')) return false;
		if (query.length() >= 28) return true;
		query += Character.toLowerCase(ch);
		page = 0;
		return true;
	}

	public boolean backspace() {
		if (!searchFocused) return false;
		if (!query.isEmpty()) {
			query = query.substring(0, query.length() - 1);
			page = 0;
		}
		return true;
	}

	/** First Escape clears search, the next one lets the screen close. */
	public boolean escape() {
		if (searchFocused || !query.isEmpty()) {
			searchFocused = false;
			if (!query.isEmpty()) {
				query = "";
				page = 0;
			}
			return true;
		}
		return false;
	}

	private boolean inside(int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	private void hit(int x, int y, int w, int h, Runnable action) {
		hits.add(new Hit(x, y, w, h, action));
	}

	private static void rrect(Canvas c, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) return;
		r = Math.min(r, Math.min(w, h) / 2);
		if (r <= 0) {
			c.fill(x, y, x + w, y + h, color);
			return;
		}
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			int inset = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
			c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			c.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
		}
		c.fill(x, y + r, x + w, y + h - r, color);
	}

	private static void box(Canvas c, int x, int y, int w, int h, int r, int fill, int border) {
		rrect(c, x, y, w, h, r, border);
		rrect(c, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), fill);
	}
}
