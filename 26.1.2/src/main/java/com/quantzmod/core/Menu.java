package com.quantzmod.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Click GUI. The window follows the screen size, so it also fits small GUI scales.
 * Every control is registered as a hit box while drawing; clicks use those boxes.
 * Typing in the search box looks at modules in every tab, not only the open tab.
 */
public final class Menu {
	private static final int TEXT = 0xFFF3F5FC, MUTED = 0xFF98A0BC, DIM = 0xFF606886;
	private static final int CARD = 0xFF171A28, HOVER = 0xFF222740, TRACK = 0xFF343A52;
	private static final int BORDER = 0xFF232840, PANEL = 0xFF0F111B, SIDEBAR = 0xFF0A0C14, LINE = 0xFF1F2438, OUTLINE = 0xFF2E3450;
	private static final int GOLD = 0xFFFFD166;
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
	private int hoveredColor;
	private Module binding, hoverCard;
	private boolean coordsBinding;
	private int hoverX, hoverY, hoverW, hoverH, btn = 16;
	public double mouseX, mouseY;

	private record Hit(int x, int y, int w, int h, Runnable action) {}

	public Menu(Core core) { this.core = core; }

	public void draw(Canvas c) {
		hits.clear();
		hovered = "";
		hoverCard = null;
		int sw = c.screenWidth(), sh = c.screenHeight();
		winW = Math.min(Math.min(760, sw - 12), sw);
		winH = Math.min(Math.min(470, sh - 12), sh);
		winW = Math.max(260, winW);
		winH = Math.max(210, winH);
		winX = (sw - winW) / 2;
		winY = (sh - winH) / 2;
		int sbW = winW < 600 ? 116 : 152;
		int headerH = 32, footerH = winH < 260 ? 20 : 24;
		int contentX = winX + sbW + 12;
		int contentW = winW - sbW - 24;
		int topY = winY + headerH + 10;
		int footerY = winY + winH - footerH;
		int accent = 0xFF000000 | core.accent();
		int onCount = core.config.enabled.size();
		hoveredColor = accent;

		c.fill(0, 0, sw, sh, 0x88000000);
		rrect(c, winX + 2, winY + 5, winW, winH, 11, 0x55000000);
		box(c, winX, winY, winW, winH, 10, PANEL, OUTLINE);
		rrect(c, winX + 1, winY + 1, sbW - 1, winH - 2, 9, SIDEBAR);
		c.fill(winX + sbW / 2, winY + 1, winX + sbW, winY + winH - 1, SIDEBAR);
		c.fill(winX + sbW, winY + 1, winX + sbW + 1, winY + winH - 1, LINE);

		// Brand
		int brandY = winY + 10;
		rrect(c, winX + 12, brandY, 16, 16, 4, accent);
		String q = "Q";
		c.text(q, winX + 12 + (16 - c.width(q)) / 2, brandY + 4, SIDEBAR);
		int bx = winX + 33;
		c.text("QUANTZ", bx, brandY + 4, TEXT);
		c.text("MOD", bx + c.width("QUANTZ") + 3, brandY + 4, accent);

		// Header: search box (or the settings title), then the active count
		int searchY = winY + 7;
		String stat = winW < 430 ? onCount + " on" : onCount + " / " + all.length + " ON";
		int statW = c.width(stat);
		if (settings) {
			c.text("Client settings", contentX, searchY + 6, MUTED);
		} else {
			boolean dot = contentW - statW - 20 >= 130;
			int searchW = Math.min(240, Math.max(80, contentW - statW - (dot ? 20 : 12)));
			drawSearch(c, contentX, searchY, searchW, 20);
			if (dot) rrect(c, winX + winW - 12 - statW - 9, searchY + 8, 5, 5, 2, accent);
		}
		c.text(stat, winX + winW - 12 - statW, searchY + 6, MUTED);

		// Sidebar navigation: item height shrinks so all 8 entries always fit
		int navX = winX + 8, navW = sbW - 16;
		int keysH = winH >= 330 ? 56 : 0;
		int navGap = 2;
		int capY = winY + headerH + 6;
		int navY = capY + 11;
		int navH = Math.min(25, (footerY - 6 - keysH - navY - 7 * navGap) / 8);
		boolean cap = navH >= 16;
		if (!cap) {
			navY = winY + headerH + 4;
			navH = Math.min(25, (footerY - 6 - keysH - navY - 7 * navGap) / 8);
		}
		if (cap) c.text("CATEGORIES", navX + 4, capY, DIM);
		for (int i = 0; i < NAV.length; i++) {
			int ny = navY + i * (navH + navGap);
			boolean isSettings = i == NAV.length - 1;
			boolean selected = isSettings ? settings : (!settings && tab.ordinal() == i);
			boolean hov = inside(navX, ny, navW, navH);
			int color = NAV_COLORS[i];
			if (selected) {
				box(c, navX, ny, navW, navH, 5, mix(SIDEBAR, color, 0.16), mix(SIDEBAR, color, 0.55));
				c.fill(navX + 2, ny + 4, navX + 4, ny + navH - 4, color);
			} else if (hov) {
				rrect(c, navX, ny, navW, navH, 5, 0xFF141827);
			}
			int labelY = ny + (navH - 8) / 2;
			rrect(c, navX + 10, ny + navH / 2 - 2, 4, 4, 1, isSettings ? 0xFFB9BFD4 : color);
			c.text(NAV[i], navX + 19, labelY, selected || hov ? TEXT : MUTED);
			if (!isSettings) {
				Module.Tab tt = Module.Tab.values()[i];
				int on = 0, total = 0;
				for (Module m : all) if (m.tab == tt) {
					total++;
					if (core.on(m)) on++;
				}
				String cnt = on + "/" + total;
				c.text(cnt, navX + navW - 6 - c.width(cnt), labelY, selected ? mix(color, 0xFFFFFF, 0.15) : DIM);
			}
			final int idx = i;
			final boolean settingsItem = isSettings;
			hit(navX, ny, navW, navH, () -> {
				settings = settingsItem;
				if (!settingsItem) tab = Module.Tab.values()[idx];
				page = 0;
				searchFocused = false;
				query = "";
			});
		}
		if (keysH > 0) {
			int ky = footerY - keysH - 2;
			c.text("KEYS", navX + 4, ky, DIM);
			String[][] keys = {{"RAlt", "Menu"}, {"C", "Zoom"}, {"B", "Waypoint"}, {"N", "Friend"}};
			for (int i = 0; i < keys.length; i++) {
				int rowY = ky + 11 + i * 10;
				c.text(keys[i][0], navX + 4, rowY, MUTED);
				c.text(keys[i][1], navX + 40, rowY, DIM);
			}
		}

		// Main area
		if (settings) {
			drawSettings(c, contentX, topY, contentW, footerY - topY - 8, accent);
		} else {
			String filter = query.trim().toLowerCase(Locale.ROOT);
			boolean searching = !filter.isEmpty();
			int tc = searching ? accent : NAV_COLORS[tab.ordinal()];
			int total = 0, on = 0;
			List<Module> list = new ArrayList<>();
			for (Module m : all) {
				if (m.tab == tab) {
					total++;
					if (core.on(m)) on++;
				}
				if (searching ? matches(m, filter) : m.tab == tab) list.add(m);
			}
			String title = searching ? "SEARCH" : tab.name();
			String sub = searching ? list.size() + (list.size() == 1 ? " result" : " results") + " in all tabs"
					: total + (total == 1 ? " module  /  " : " modules  /  ") + on + " on";
			int listX = contentX, listY = topY + 17;
			int listH = footerY - 8 - listY;
			int cols = contentW >= 430 ? 2 : 1;
			int gapX = 6, gapY = 3, cardH = 21;
			int rows = Math.max(1, (listH + gapY) / (cardH + gapY));
			int pageSize = rows * cols;
			pages = Math.max(1, (list.size() + pageSize - 1) / pageSize);
			page = Math.max(0, Math.min(page, pages - 1));
			int cardW = (contentW - gapX * (cols - 1)) / cols;
			int pagerW = pages > 1 ? 80 : 0;

			c.text(title, contentX, topY, tc);
			int titleW = c.width(title);
			if (titleW + 8 + c.width(sub) <= contentW - pagerW - 4) c.text(sub, contentX + titleW + 8, topY, DIM);
			else if (searching) c.text(list.size() + "", contentX + titleW + 8, topY, DIM);

			if (pages > 1) {
				int nextX = contentX + contentW - 18, btnY = topY - 4;
				int prevX = nextX - 18 - 40;
				drawPageBtn(c, prevX, btnY, "<", page > 0, () -> { if (page > 0) page--; });
				drawPageBtn(c, nextX, btnY, ">", page < pages - 1, () -> { if (page < pages - 1) page++; });
				String pg = (page + 1) + " / " + pages;
				c.text(pg, prevX + 18 + (40 - c.width(pg)) / 2, topY, MUTED);
			}

			if (list.isEmpty()) {
				int my = listY + 22;
				String msg = "No module matches \"" + query.trim() + "\"";
				c.text(msg, contentX + Math.max(0, (contentW - c.width(msg)) / 2), my, MUTED);
				String tip = "Search looks in all 7 tabs";
				if (searching && c.width(tip) <= contentW) c.text(tip, contentX + (contentW - c.width(tip)) / 2, my + 11, DIM);
				int bw = 88, bxx = contentX + (contentW - bw) / 2, byy = my + 24;
				boolean bh = inside(bxx, byy, bw, 20);
				box(c, bxx, byy, bw, 20, 5, bh ? HOVER : CARD, bh ? OUTLINE : BORDER);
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
				int mcol = NAV_COLORS[m.tab.ordinal()];
				if (hov) {
					hoverCard = m;
					hoverX = cx;
					hoverY = cy;
					hoverW = cardW;
					hoverH = cardH;
					hovered = m.label + (enabled ? "  ·  ON" : "  ·  OFF");
					int boundNow = core.bound(m);
					if (boundNow >= 0) hovered += "  ·  [" + Core.keyName(boundNow) + "]";
					hoveredColor = enabled ? mcol : MUTED;
				}
				int fill = enabled ? mix(CARD, accent, hov ? 0.18 : 0.11) : (hov ? HOVER : CARD);
				int border = enabled ? mix(BORDER, accent, hov ? 0.65 : 0.38) : (hov ? OUTLINE : BORDER);
				box(c, cx, cy, cardW, cardH, 6, fill, border);
				int mid = cy + (cardH - 8) / 2;
				rrect(c, cx + 8, cy + cardH / 2 - 2, 5, 5, 2, enabled ? accent : 0xFF3E4560);
				c.text(m.label, cx + 18, mid, enabled ? TEXT : MUTED);
				int tx = cx + cardW - 29, ty = cy + (cardH - 10) / 2;
				int boundKey = core.bound(m);
				if (boundKey >= 0) {
					String badge = "[" + Core.keyName(boundKey) + "]";
					int lx = cx + 18 + c.width(m.label) + 5;
					int limit = searching ? tx - 7 - c.width(m.tab.name()) - 4 : tx - 4;
					if (lx + c.width(badge) <= limit) c.text(badge, lx, mid, enabled ? GOLD : MUTED);
				}
				if (searching) {
					String tag = m.tab.name();
					int tagW = c.width(tag);
					int tagX = tx - 7 - tagW;
					if (cx + 18 + c.width(m.label) + 4 <= tagX) c.text(tag, tagX, mid, mix(fill, mcol, 0.85));
				}
				rrect(c, tx, ty, 20, 10, 5, enabled ? accent : TRACK);
				rrect(c, enabled ? tx + 12 : tx + 2, ty + 2, 6, 6, 3, enabled ? PANEL : 0xFFA5ACC7);
				hit(cx, cy, cardW, cardH, () -> core.toggle(m));
			}
		}

		// Footer: hovered module info, or the current hint
		c.fill(winX + sbW + 1, footerY, winX + winW - 1, footerY + 1, LINE);
		int fy = footerY + (footerH - 8) / 2;
		if (binding != null) {
			c.text("Press a key...  (Esc to clear)", contentX, fy, GOLD);
		} else if (!hovered.isEmpty() && c.width(hovered) <= contentW) {
			c.text(hovered, contentX, fy, hoveredColor);
		} else {
			String hint = settings ? "Changes save at once"
					: searchFocused ? "Type to search all tabs  ·  Esc clears" : "Click to toggle  ·  Wheel flips pages";
			c.text(hint, contentX, fy, DIM);
		}
	}

	private static boolean matches(Module m, String filter) {
		return m.label.toLowerCase(Locale.ROOT).contains(filter)
				|| m.name().toLowerCase(Locale.ROOT).contains(filter)
				|| m.tab.name().toLowerCase(Locale.ROOT).contains(filter);
	}

	private void drawSearch(Canvas c, int x, int y, int w, int h) {
		boolean hov = inside(x, y, w, h);
		box(c, x, y, w, h, 6, searchFocused ? 0xFF171B2B : (hov ? 0xFF161A29 : 0xFF11131E),
				searchFocused ? (0xFF000000 | core.accent()) : (hov ? 0xFF3A4160 : BORDER));
		int ty = y + (h - 8) / 2;
		if (query.isEmpty() && !searchFocused) {
			c.text("Search all modules...", x + 8, ty, DIM);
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
		box(c, x, y, 18, 16, 5, hov ? HOVER : CARD, hov ? OUTLINE : BORDER);
		c.text(label, x + (18 - c.width(label)) / 2, y + 4, active ? (hov ? TEXT : MUTED) : 0xFF3A3F55);
		if (active) hit(x, y, 18, 16, action);
	}

	private void miniBtn(Canvas c, int x, int y, String label, boolean active, Runnable action) {
		boolean hov = active && inside(x, y, btn, btn);
		box(c, x, y, btn, btn, 5, hov ? HOVER : CARD, hov ? OUTLINE : BORDER);
		c.text(label, x + (btn - c.width(label)) / 2, y + (btn - 8) / 2, active ? (hov ? TEXT : MUTED) : 0xFF3A3F55);
		if (active) hit(x, y, btn, btn, action);
	}

	private void drawSettings(Canvas c, int x, int y, int w, int h, int accent) {
		int onCount = core.config.enabled.size();
		c.text("SETTINGS", x, y, accent);
		String sub = "Saved automatically";
		if (c.width("SETTINGS") + 8 + c.width(sub) <= w) c.text(sub, x + c.width("SETTINGS") + 8, y, DIM);
		int top = y + 17;
		int bottom = y + h;
		int avail = bottom - top;
		int rows = 11;
		boolean tight = avail < 250;
		boolean full = avail >= 360;
		int accentH = tight ? 18 : (full ? 34 : 28);
		int gap = tight ? 0 : (full ? 3 : 2);
		int diag = tight || avail < 380 ? 22 : 44;
		int rowH = Math.max(tight ? 8 : 12, Math.min(tight ? 14 : 26, (avail - accentH - gap - diag - rows * gap) / rows));
		int cy = top;
		btn = tight ? 12 : 16;
		if (rowH < btn + 2) btn = Math.max(8, rowH - 2);
		boolean narrow = w < 230;
		int valW = full ? 56 : (tight ? 42 : 50);
		int plusX = x + w - 10 - btn, valX = plusX - 4 - valW, minusX = valX - 4 - btn;

		// Accent color
		box(c, x, cy, w, accentH, 6, CARD, BORDER);
		c.text(narrow ? "Accent" : "Accent color", x + 10, cy + (full ? 8 : tight ? (accentH - 8) / 2 : 5), TEXT);
		if (!tight) c.text(Core.COLOR_NAMES[core.config.color], x + 10, cy + (full ? 21 : 16), MUTED);
		int sw = full ? 15 : tight ? 10 : 12;
		int sgap = full ? 4 : 3;
		int total = 8 * sw + 7 * sgap;
		int sx = x + w - total - 10, sy = cy + (accentH - sw) / 2;
		for (int i = 0; i < 8; i++) {
			int bx = sx + i * (sw + sgap);
			boolean sel = core.config.color == i;
			boolean hov = inside(bx - 2, sy - 2, sw + 4, sw + 4);
			if (sel || hov) rrect(c, bx - 2, sy - 2, sw + 4, sw + 4, 5, sel ? TEXT : 0xFF3E4560);
			swatch(c, bx, sy, sw, i);
			final int idx = i;
			hit(bx - 2, sy - 2, sw + 4, sw + 4, () -> {
				core.config.color = idx;
				core.config.save();
				Log.info("accent color: " + Core.COLOR_NAMES[idx]);
			});
		}
		cy += accentH + gap;

		// Anti-cheat mode
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		String amLabel = narrow ? "Anti-Cheat" : "Anti-Cheat Mode";
		c.text(amLabel, x + 10, cy + (rowH - 8) / 2, TEXT);
		int amMode = core.config.acMode == 0 ? 0 : 1;
		int amMax = Math.max(20, w - 10 - (8 + c.width(amLabel)) - 6);
		String amFull = Core.AC_MODE_NAMES[amMode];
		String amValue = fit(c, c.width(amFull) <= amMax ? amFull : Core.AC_MODE_SHORT[amMode], amMax);
		c.text(amValue, x + w - 10 - c.width(amValue), cy + (rowH - 8) / 2, accent);
		hit(x, cy, w, rowH, core::cycleAcMode);
		cy += rowH + gap;

		// Elytra speed
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text(narrow ? "Elytra" : "Elytra Speed", x + 10, cy + (rowH - 8) / 2, TEXT);
		int by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.elytraSpeed > 0.8 + 1e-9, () -> core.setElytraSpeed(core.config.elytraSpeed - 0.05));
		String es = Core.speedText(core.config.elytraSpeed) + " b/t";
		c.text(es, valX + (valW - c.width(es)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.elytraSpeed < 2.5 - 1e-9, () -> core.setElytraSpeed(core.config.elytraSpeed + 0.05));
		cy += rowH + gap;

		// Ping Spoof delay
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text(narrow ? "Ping spoof" : "Ping spoof delay", x + 10, cy + (rowH - 8) / 2, TEXT);
		by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.pingSpoofMs > 0, () -> core.setPingSpoofMs(core.config.pingSpoofMs - 250));
		String ps = core.config.pingSpoofMs + " ms";
		c.text(ps, valX + (valW - c.width(ps)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.pingSpoofMs < 5000, () -> core.setPingSpoofMs(core.config.pingSpoofMs + 250));
		cy += rowH + gap;

		// Velocity %
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text("Velocity %", x + 10, cy + (rowH - 8) / 2, TEXT);
		by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.velocityPercent > 0, () -> core.setVelocityPercent(core.config.velocityPercent - 5));
		String vp = core.config.velocityPercent + " %";
		c.text(vp, valX + (valW - c.width(vp)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.velocityPercent < 100, () -> core.setVelocityPercent(core.config.velocityPercent + 5));
		cy += rowH + gap;

		// Disconnect health
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text(narrow ? "Low HP" : "Disconnect at low health", x + 10, cy + (rowH - 8) / 2, TEXT);
		by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.disconnectHealth > 2, () -> {
			core.config.disconnectHealth = Math.max(2, core.config.disconnectHealth - 2);
			core.config.save();
			Log.info("disconnect health: " + core.config.disconnectHealth);
		});
		String hp = core.config.disconnectHealth + " HP";
		c.text(hp, valX + (valW - c.width(hp)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.disconnectHealth < 18, () -> {
			core.config.disconnectHealth = Math.min(18, core.config.disconnectHealth + 2);
			core.config.save();
			Log.info("disconnect health: " + core.config.disconnectHealth);
		});
		cy += rowH + gap;

		// Zoom FOV
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text("Zoom FOV", x + 10, cy + (rowH - 8) / 2, TEXT);
		by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.zoomFov > 30, () -> {
			core.config.zoomFov = Math.max(30, core.config.zoomFov - 5);
			core.config.save();
			Log.info("zoom fov: " + core.config.zoomFov);
		});
		String fov = core.config.zoomFov + " FOV";
		c.text(fov, valX + (valW - c.width(fov)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.zoomFov < 60, () -> {
			core.config.zoomFov = Math.min(60, core.config.zoomFov + 5);
			core.config.save();
			Log.info("zoom fov: " + core.config.zoomFov);
		});
		cy += rowH + gap;

		// Debug logging
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text("Debug logging", x + 10, cy + (rowH - 8) / 2, TEXT);
		boolean dbg = core.on(Module.DEBUG_LOG);
		int tx = x + w - 30, ty = cy + (rowH - 10) / 2;
		rrect(c, tx, ty, 20, 10, 5, dbg ? accent : TRACK);
		rrect(c, dbg ? tx + 12 : tx + 2, ty + 2, 6, 6, 3, dbg ? PANEL : 0xFFA5ACC7);
		hit(x, cy, w, rowH, () -> core.toggle(Module.DEBUG_LOG));
		cy += rowH + gap;

		// Keybind trigger
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		String tl = narrow ? "Trigger" : "Keybind Trigger";
		c.text(tl, x + 10, cy + (rowH - 8) / 2, TEXT);
		String tFull = Core.triggerName(core.config.bindTrigger, true);
		String tv = Core.triggerName(core.config.bindTrigger, c.width(tFull) <= w - 10 - (8 + c.width(tl)) - 6);
		c.text(tv, x + w - 10 - c.width(tv), cy + (rowH - 8) / 2, accent);
		hit(x, cy, w, rowH, () -> {
			core.config.bindTrigger = (core.config.bindTrigger + 1) % Core.TRIGGER_NAMES.length;
			core.config.save();
			Log.info("keybind trigger: " + Core.TRIGGER_NAMES[core.config.bindTrigger]);
		});
		cy += rowH + gap;

		// Coordinates key
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text("Coords key", x + 10, cy + (rowH - 8) / 2, TEXT);
		String ck = fit(c, coordsBinding ? "Press a key..." : "[" + Core.keyName(core.config.coordsKey) + "]",
				w - 10 - (8 + c.width("Coords key")) - 6);
		c.text(ck, x + w - 10 - c.width(ck), cy + (rowH - 8) / 2, coordsBinding ? GOLD : accent);
		hit(x, cy, w, rowH, () -> {
			binding = null;
			coordsBinding = true;
		});
		cy += rowH + gap;

		// Reconnect delay
		box(c, x, cy, w, rowH, 6, CARD, BORDER);
		c.text(narrow ? "Reconnect" : "Reconnect delay", x + 10, cy + (rowH - 8) / 2, TEXT);
		by = cy + (rowH - btn) / 2;
		miniBtn(c, minusX, by, "-", core.config.reconnectDelay > 1, () -> {
			core.config.reconnectDelay = Math.max(1, core.config.reconnectDelay - 1);
			core.config.save();
			Log.info("reconnect delay: " + core.config.reconnectDelay + "s");
		});
		String rd = core.config.reconnectDelay + " s";
		c.text(rd, valX + (valW - c.width(rd)) / 2, cy + (rowH - 8) / 2, accent);
		miniBtn(c, plusX, by, "+", core.config.reconnectDelay < 60, () -> {
			core.config.reconnectDelay = Math.min(60, core.config.reconnectDelay + 1);
			core.config.save();
			Log.info("reconnect delay: " + core.config.reconnectDelay + "s");
		});
		cy += rowH + gap;

		// Live diagnostics: a full card when there is room, two plain lines on small screens
		int left = bottom - cy;
		boolean hooksOk = Core.glowHookRan || Core.colorHookRan;
		if (left >= 42) {
			box(c, x, cy, w, 42, 6, CARD, BORDER);
			String hooks = "Glow hooks: outline " + (Core.glowHookRan ? "OK" : "not run") + ", color " + (Core.colorHookRan ? "OK" : "not run");
			c.text(hooks, x + 10, cy + 8, hooksOk ? MUTED : GOLD);
			String info = "Active: " + onCount + " / " + all.length
					+ "   Waypoint: " + (core.config.points.containsKey("waypoint") ? "set" : "not set")
					+ "   Friends: " + core.config.friends.size();
			c.text(info, x + 10, cy + 21, DIM);
			String tip = "Mode " + Core.AC_MODE_SHORT[core.config.acMode == 0 ? 0 : 1] + "  ·  Glow modules need the outline hook. Missing hooks are logged once.";
			if (c.width(tip) <= w - 20) c.text(tip, x + 10, cy + 31, DIM);
		} else if (left >= 10) {
			String hooks = "Hooks  outline " + (Core.glowHookRan ? "OK" : "not run") + "  ·  color " + (Core.colorHookRan ? "OK" : "not run");
			if (c.width(hooks) <= w - 8) c.text(hooks, x + 4, cy + 2, hooksOk ? MUTED : GOLD);
			if (left >= 21) {
				String info = "Waypoint " + (core.config.points.containsKey("waypoint") ? "set" : "not set")
						+ "  ·  Friends " + core.config.friends.size();
				if (c.width(info) <= w - 8) c.text(info, x + 4, cy + 12, DIM);
			}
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

	public boolean capturing() {
		return binding != null || coordsBinding;
	}

	/** Raw key while the menu is open: captures key binds and the hover-key trigger (K). */
	public boolean key(int keyCode) {
		if (binding != null) {
			if (keyCode == 256) core.unbind(binding);
			else core.bind(binding, keyCode);
			binding = null;
			return true;
		}
		if (coordsBinding) {
			coordsBinding = false;
			if (keyCode != 256) {
				core.config.coordsKey = keyCode;
				core.config.save();
				Log.info("coords key: " + Core.keyName(keyCode));
			}
			return true;
		}
		if (keyCode == 75 && hoverCard != null && core.config.bindTrigger == 3 && !searchFocused && !settings) {
			binding = hoverCard;
			return true;
		}
		return false;
	}

	/** Mouse button on a hovered module card. Returns true when the click started key binding mode. */
	public boolean trigger(double mx, double my, int button, boolean shift) {
		if (capturing()) return true;
		if (hoverCard == null || mx < hoverX || mx >= hoverX + hoverW || my < hoverY || my >= hoverY + hoverH) return false;
		int t = core.config.bindTrigger;
		if (!((t == 0 && button == 2) || (t == 1 && button == 1) || (t == 2 && button == 0 && shift))) return false;
		binding = hoverCard;
		Log.debug("bind mode: " + hoverCard.name());
		return true;
	}

	private static String fit(Canvas c, String s, int maxW) {
		if (c.width(s) <= maxW) return s;
		while (s.length() > 1 && c.width(s + "..") > maxW) s = s.substring(0, s.length() - 1);
		return s + "..";
	}

	public void click(int sw, int sh, double mx, double my) {
		if (capturing()) return;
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
		if (!searchFocused || settings || capturing()) return false;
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
		if (binding != null) {
			binding = null;
			return true;
		}
		if (coordsBinding) {
			coordsBinding = false;
			return true;
		}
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

	/** Blends two opaque colors; the result always keeps full alpha. */
	private static int mix(int a, int b, double w) {
		int out = 0xFF000000;
		for (int s = 0; s <= 16; s += 8) out |= (int) Math.round(((a >> s) & 255) * (1 - w) + ((b >> s) & 255) * w) << s;
		return out;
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
