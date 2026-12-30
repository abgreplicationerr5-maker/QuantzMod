# QuantzMod v2.0.0

QuantzMod is a client-side Fabric utility mod for anarchy servers and singleplayer worlds.
This version keeps the supplied QuantzMod base layout and improves it with a new menu and
**59 new working modules**. Total: **171 modules** (112 from the base + 59 new). No placeholder
modules. The full list is in [MODULES.md](MODULES.md).

## Supported versions

| Folder | Minecraft | Java | Mappings |
| --- | --- | --- | --- |
| `1.21.11` | 1.21.11 | 21+ | Yarn `1.21.11+build.6` |
| `26.1` | 26.1 | 25 | Mojang (no remap) |
| `26.1.2` | 26.1.2 | 25 | Mojang (no remap) |
| `26.2` | 26.2 | 25 | Mojang (no remap) |
| `26.3` | 26.3 | 25 | Mojang (no remap) |
| `26.4` | 26.4 | 25 | Mojang (no remap) |
| `26.4.1` | 26.4.1 | 25 | Mojang (no remap) |

All folders use Fabric Loader `0.20.1`, Fabric Loom `1.20.2`, and the matching Fabric API.
Each folder is a standalone Gradle project.

## What is new in v2.0.0

### 59 new real modules

- **AUTO (9)**: `Player Aura` (hits the nearest non-friend player in 3.5-block reach when the
  attack is ready), `Player Aura: Pick Weapon`, and 7 refill modules: firework rockets, ender
  pearls, golden apples, food, XP bottles, ender chests and obsidian. Refill only moves a stack
  into an **empty** hotbar slot, so items you put in the hotbar are never displaced.
- **ALERTS (12)**: no ender pearls, no end crystals, no golden apples, low rockets while wearing
  an elytra, shield almost broken, bow/crossbow without arrows, friend nearby, waypoint nearby,
  logout spot nearby, low obsidian, low XP bottles, totem missing from offhand.
- **HUD (11)**: in-game clock, daylight countdown, dimension, nearest player, nearest hostile,
  nearest dropped item, player count, armor durability percentage, totem status, last-hit timer,
  vertical speed.
- **WORLD (20)**: finders for chests, barrels, trapped chests, dispensers, droppers, crafters,
  lecterns, jukeboxes, conduits, campfires, trial spawners, banners, skulls/heads, beds, bells,
  comparators, daylight detectors, chiseled bookshelves, decorated pots, and smokers/blast
  furnaces. Each finder scans loaded block entities and lists the nearest five with direction,
  distance and coordinates.
- **TRAVEL (7)**: waypoint distance, waypoint height difference, waypoint heading, death
  distance, death heading, average speed, region file coordinates.

The base modules also remain, including glow highlighting, Fullbright, Zoom, HUD readouts,
item counters, storage/base/spawner finders, logout spots, alerts, Auto Totem, Auto Eat,
Hotbar Refill, Auto Disconnect, Auto Sprint/Walk/Jump/Swim, Mob Aura, Auto Gapple, hotbar spare
totem, highway yaw lock and travel calculators.

### New Click GUI (Right Alt)

- Window resizes with the screen, so it also fits small GUI scales.
- Sidebar with all 7 categories and a SETTINGS tab. Each category shows `on/total`.
- Search box: click it and type to filter modules. Backspace deletes, Esc clears the search first
  and closes on the next press. Wheel or the `<` / `>` buttons flip pages.
- Module cards with on/off toggle switches. Click a card to toggle it; the change is saved at once.
- SETTINGS tab: accent color (8 swatches), disconnect health threshold, zoom FOV, debug logging
  toggle, and live diagnostics (glow hook status, active module count, waypoint/friend counts).
- Hovering a card shows its state in the footer. Hovering a search/clear button or pager works
  with the same hit boxes.

### Clearer debug logs

- With **Debug Logging** on, a summary line is logged every 200 ticks:
  `entities=... blockEntities=... players=... speed=... glowHook=... colorHook=...`.
- Every automatic refill logs item name, source slot and hotbar slot.
- Module toggles, accent color, disconnect health, zoom FOV, waypoint and death point changes
  are logged with the `[QuantzMod]` prefix.
- If glow modules are on but the mixin hook never ran, the log says so after 600 ticks.

### Real in-game screenshots (Minecraft 26.4.1)

These screenshots were not drawn or mocked. They were captured from the real dev client
(`./gradlew runClient`, Fabric Loader 0.20.1) running Minecraft 26.4.1 with QuantzMod loaded
in a singleplayer world. The virtual machine had no GPU, so the game rendered through Mesa
lavapipe (software Vulkan) on a 1920x1080 virtual X display; the game window was 854x480 at
about 4 FPS. Each image is the game window cropped from the 1920x1080 screen capture (854x480, GUI scale 2).
The PNG files are in `docs/screenshots/` in the project folder; the list below names them.

| File | What it shows |
| --- | --- |
| `docs/screenshots/01_title.png` | Title screen, `Minecraft 26.4.1 (Modded)` |
| `docs/screenshots/02_world_select.png` | Singleplayer world list |
| `docs/screenshots/03_ingame_hud.png` | In a world: QuantzMod watermark and XYZ readout (top left) with the vanilla hotbar |
| `docs/screenshots/04_menu_visual.png` | Click GUI, VISUAL tab, hover on a card |
| `docs/screenshots/05_menu_hud.png` | HUD tab, Coordinates on, footer hover text |
| `docs/screenshots/06_menu_items.png` | ITEMS tab |
| `docs/screenshots/07_menu_world.png` | WORLD tab (1 / 8 pages) |
| `docs/screenshots/08_menu_alerts.png` | ALERTS tab |
| `docs/screenshots/09_menu_auto.png` | AUTO tab |
| `docs/screenshots/10_menu_travel.png` | TRAVEL tab |
| `docs/screenshots/11_menu_settings.png` | SETTINGS tab (accent color, disconnect health, zoom FOV, debug logging) |
| `docs/screenshots/12_menu_settings_rainbow.png` | Accent color switched to Rainbow in the running game |
| `docs/screenshots/13_menu_search_no_match.png` | Search box focused, `aura` typed, no match in VISUAL tab |
| `docs/screenshots/14_menu_hud_fps_on.png` | HUD tab after clicking FPS: card ON, footer `FPS ON` |
| `docs/screenshots/15_ingame_hud_fps.png` | Back in the world: HUD now shows `4 FPS`, watermark uses the Rainbow accent |
| `docs/screenshots/16_death_screen.png` | Death screen while a zombie killed the idle player; the HUD still draws |

### Build workarounds in this version

- 26.3 / 26.4 / 26.4.1: the `EntityRenderer.shouldRender` mixin hook now takes
  `float partialTick` as the last parameter, matching the new method signature. The old
  descriptor made Minecraft crash while applying the mixin (`Invalid descriptor`).
- 26.1 / 26.1.2 / 26.2 / 26.3 / 26.4 / 26.4.1: `MenuScreen` starts and stops SDL3 text input
  in `added()` / `removed()` (`textInputManager().startTextInput()` on 26.1 - 26.2,
  `startTextInput(this)` / `stopTextInput(this)` on 26.3+). Minecraft 26.x uses SDL3 text
  input, so `charTyped` only fires while text input is started; without this call the search
  box focused but typing did nothing.
- 26.4 / 26.4.1: `LivingEntity.swing` now takes three arguments
  (`swing(hand, SwingAnimation.DEFAULT, false)`); `MojGame.attack` is updated.
- 26.3: uses `InputConstants.Type.KEYBOARD` for key mappings and the three-argument swing call.
- 26.1 / 26.1.2 / 26.2 / 26.3: `MenuScreen` uses the older
  `extractRenderState(graphics, mouseX, mouseY, delta)` signature. 26.4+ uses the one-argument one.
- 26.3 and 26.4 key input uses SDL key codes (`InputConstants.KEY_BACKSPACE` / `KEY_ESCAPE`);
  1.21.11 uses GLFW key codes. Both shells forward typing and wheel events to the shared menu.
- Loom version pinned to `1.20.2`; mod version bumped to `2.0.0`; metadata updated.
- GitHub Actions workflow uses `set -o pipefail`, so a compile failure now fails the job instead
  of being hidden by `tee`.

## Install

1. Install Fabric Loader for your Minecraft version and the matching Fabric API.
2. Pick the jar for that version from `build/libs/quantzmod-2.0.0.jar`, or download it from the
   GitHub Actions artifact for that version.
3. Put the jar in your `mods` folder. QuantzMod is client-side only.

## Keys

- **Right Alt**: open/close the QuantzMod menu.
- **C** (hold): zoom while the Zoom module is on.
- **B**: set waypoint (Waypoints module must be on).
- **N**: add/remove the nearest player from your friend list.

Config file: `.minecraft/config/quantzmod.properties`.

## Build locally

Use JDK 25. JDK 21 is enough for `1.21.11`; this repo was built with JDK 25 for all folders.

```bash
cd 26.4.1
./gradlew build
# jar: build/libs/quantzmod-2.0.0.jar
```

Build every folder:

```bash
for v in 1.21.11 26.1 26.1.2 26.2 26.3 26.4 26.4.1; do
  (cd "$v" && ./gradlew build --console=plain) || break
done
```

On GitHub, the `build` workflow runs the same matrix for all 7 versions and uploads each jar
and build log as workflow artifacts.

## Verification and limits

- All 7 version folders were compiled with Gradle in this workspace.
- Minecraft 26.4.1 was started for real with `./gradlew runClient` and QuantzMod loaded
  (`[QuantzMod] loaded 171 modules`, `[QuantzMod] client ready on 26.4.1`). The session
  confirmed: title screen, world load, HUD drawing, RAlt opening the menu, all 7 module tabs,
  SETTINGS, accent color change, search typing, toggling a module (FPS) and its HUD readout,
  and the HUD surviving the death screen. See `docs/screenshots/`.
- Only 26.4.1 was run in-game. The 1.21.11 / 26.1 / 26.1.2 / 26.2 / 26.3 / 26.4 folders were
  compiled and statically checked against their Minecraft jars, but not launched in a game
  session here. Test them in a local world first and keep backups.
- Glow/highlight rendering and combat modules were not triggered during the 26.4.1 session;
  the SETTINGS tab still showed `Glow hooks: outline not run, color not run` in that short run.
  Test those on a local server. Keep in mind that mixin behavior can differ between versions.
- Finders only see block entities in loaded chunks inside render distance.
- The client only knows what the vanilla client knows; modules do not bypass server-side checks.
- `Player Aura` attacks players who are not on your friend list. Use it only where allowed.
- Glow modules need the outline/color mixin hooks. If highlights do not show, turn on Debug
  Logging and search `latest.log` for `[QuantzMod]`; SETTINGS shows hook status live.
