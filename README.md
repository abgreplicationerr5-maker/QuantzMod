# QuantzMod v2.0.0

QuantzMod is a client-side Fabric utility mod for anarchy servers and singleplayer worlds.
This version keeps the supplied QuantzMod base layout and improves it with a new menu and
**59 new working modules**. Total: **171 modules** (112 from the base + 59 new). No placeholder
modules. The full list is in [MODULES.md](MODULES.md).

## UI and anarchy update (current build)

### UI rework

- Search now looks in **all 7 tabs** at once. Each result shows a coloured tab tag (for example
  `AUTO`), so typing `aura` in any tab finds the Aura modules. Clicking a result toggles it.
- New visual hierarchy: darker sidebar and panel, cards with a status dot, enabled cards get an
  accent tint, accent border and lit toggle. The selected category gets a tint of its colour.
- The sidebar shrinks its row height on short windows, so all 8 entries stay visible at 427x240.
- The footer shows the hovered module and its state (`Player Highlighter · OFF`), or a short hint.
- The pager only appears when a tab has more than one page.
- SETTINGS fits every control on small windows: accent color, disconnect health, zoom FOV,
  debug logging, and a hooks / waypoint / friends status area. Nothing overlaps the footer now.

### Anarchy module fixes

- `Player Aura` and `Mob Aura` use the real attack reach from the game (not a fixed 3.5 blocks)
  and skip targets without line of sight, so attacks are not wasted behind walls or out of reach.
- `Player Aura: Pick Weapon` and `Mob Aura: Pick Weapon` select the best sword, axe or mace in
  the hotbar (netherite sword > diamond sword > ...), not the first weapon they find.
- All 7 refill modules now work with a full hotbar: they swap the smallest matching hotbar stack
  with a larger stack from the main inventory. Empty hotbar slots are still filled first, and a
  hotbar that does not have the item is still left alone.
- `Auto Eat` picks safe food by saturation order and pulls it from the main inventory into the
  held slot when the hotbar has none. It skips chorus fruit (teleports you), pufferfish, spider
  eye, poisonous potato, rotten flesh, raw chicken and suspicious stew. Golden apples are left
  for `Gapple at Low HP`.
- `Gapple at Low HP` uses an enchanted golden apple before a normal one. If no golden apple is
  left and `Auto Eat` is on, it eats normal food instead.
- `Auto Totem` does nothing in creative or spectator mode. Only one inventory swap runs per
  tick across Auto Totem, Hotbar Totem, Hotbar Refill, the refill modules and Auto Eat.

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

- **AUTO (9)**: `Player Aura` (hits the nearest non-friend player inside the real attack reach
  when the attack is ready and the target is in line of sight), `Player Aura: Pick Weapon` (best
  sword, axe or mace), and 7 refill modules: firework rockets, ender pearls, golden apples, food,
  XP bottles, ender chests and obsidian. Refill fills an **empty** hotbar slot, or swaps a low
  hotbar stack with a larger stack from the main inventory. A hotbar without the item is left alone.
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

### Click GUI (Right Alt)

- Window resizes with the screen, so it also fits small GUI scales.
- Darker surfaces with clear levels: sidebar, panel, cards. The selected category gets a tint of
  its own colour. Enabled modules get a tinted card, a coloured border, a bright status dot and
  a lit toggle.
- Sidebar with all 7 categories and a SETTINGS tab. Each category shows `on/total`. Row height
  shrinks on short windows, so all 8 entries stay visible.
- Search box: click it and type. Search looks in **all 7 tabs** and puts a coloured tab tag on
  each result (for example `AUTO`), so `aura` finds the Aura modules from any tab. Clicking a
  result toggles that module. Backspace deletes, Esc clears the search first and closes on the
  next press. Wheel or the `<` / `>` buttons flip pages; the pager only shows when needed.
- Module cards with on/off toggle switches. Click a card to toggle it; the change is saved at once.
- The footer shows the hovered module and its state (`Player Highlighter · OFF`).
- SETTINGS tab: accent color (8 swatches), disconnect health threshold, zoom FOV, debug logging
  toggle, and live diagnostics (glow hook status, waypoint and friend counts). On small windows
  the rows become compact and the diagnostics become two plain lines, so nothing overlaps the
  footer.

### Clearer debug logs

- With **Debug Logging** on, a summary line is logged every 200 ticks:
  `entities=... blockEntities=... players=... speed=... glowHook=... colorHook=...`.
- Every automatic refill logs item name, source slot and hotbar slot.
- Module toggles, accent color, disconnect health, zoom FOV, waypoint and death point changes
  are logged with the `[QuantzMod]` prefix.
- If glow modules are on but the mixin hook never ran, the log says so after 600 ticks.

### Real in-game screenshots (Minecraft 26.4.1)

These screenshots were not drawn or mocked. They were captured from the real dev client
(`./gradlew runClient`, Fabric Loader 0.20.1) running Minecraft 26.4.1 with QuantzMod loaded:
01-16 are the UI session and 17-21 the module test in a singleplayer world, and 22-25 are the
Player Aura test on a local dedicated 26.4.1 server with a second player (see below). The
virtual machine had no GPU, so the game rendered through Mesa lavapipe (software Vulkan) on a
1920x1080 virtual X display; the game window was 854x480 at about 4 FPS. Each image is the
game window cropped from the 1920x1080 screen capture (854x480, GUI scale 2). The PNG files
are in `docs/screenshots/` in the repository and are shown below.

| Screenshot | Screenshot |
| --- | --- |
| **01_title.png**<br>Title screen, `Minecraft 26.4.1 (Modded)`<br>![01_title](docs/screenshots/01_title.png) | **02_world_select.png**<br>Singleplayer world list<br>![02_world_select](docs/screenshots/02_world_select.png) |
| **03_ingame_hud.png**<br>In a world: QuantzMod watermark and XYZ readout (top left) with the vanilla hotbar<br>![03_ingame_hud](docs/screenshots/03_ingame_hud.png) | **04_menu_visual.png**<br>Click GUI, VISUAL tab, new layout<br>![04_menu_visual](docs/screenshots/04_menu_visual.png) |
| **05_menu_hover.png**<br>Hover on a card: footer shows `Player Highlighter · OFF`<br>![05_menu_hover](docs/screenshots/05_menu_hover.png) | **06_menu_hud.png**<br>HUD tab, Coordinates and FPS on (tinted cards, lit toggles)<br>![06_menu_hud](docs/screenshots/06_menu_hud.png) |
| **07_menu_items.png**<br>ITEMS tab<br>![07_menu_items](docs/screenshots/07_menu_items.png) | **08_menu_world.png**<br>WORLD tab (1 / 7 pages), hover on the next-page button<br>![08_menu_world](docs/screenshots/08_menu_world.png) |
| **09_menu_alerts.png**<br>ALERTS tab, Durability card on<br>![09_menu_alerts](docs/screenshots/09_menu_alerts.png) | **10_menu_auto.png**<br>AUTO tab<br>![10_menu_auto](docs/screenshots/10_menu_auto.png) |
| **11_menu_travel.png**<br>TRAVEL tab<br>![11_menu_travel](docs/screenshots/11_menu_travel.png) | **12_menu_search_all_tabs.png**<br>Global search: `aura` typed, `4 results in all tabs`, AUTO tag on each result while VISUAL is open<br>![12_menu_search_all_tabs](docs/screenshots/12_menu_search_all_tabs.png) |
| **13_menu_settings_gold.png**<br>SETTINGS tab on the 854x480 window: all rows plus diagnostics fit, Gold accent selected<br>![13_menu_settings_gold](docs/screenshots/13_menu_settings_gold.png) | **14_menu_settings_rainbow.png**<br>SETTINGS tab with the Rainbow accent<br>![14_menu_settings_rainbow](docs/screenshots/14_menu_settings_rainbow.png) |
| **15_ingame_hud_fps.png**<br>Back in the world: HUD shows `4 FPS`, watermark uses the Rainbow accent<br>![15_ingame_hud_fps](docs/screenshots/15_ingame_hud_fps.png) | **16_death_screen.png**<br>Death screen while a zombie killed the idle player; the HUD still draws<br>![16_death_screen](docs/screenshots/16_death_screen.png) |
| **17_live_refill_on.png**<br>Live test: search `firework`, `Refill: Firework Rockets` switched on<br>![17_live_refill_on](docs/screenshots/17_live_refill_on.png) | **18_live_refill_done.png**<br>Live test: after the refill, hotbar slot 1 shows 64 rockets<br>![18_live_refill_done](docs/screenshots/18_live_refill_done.png) |
| **19_live_auto_eat.png**<br>Live test: Auto Eat holds cooked beef moved from slot 22 to the held slot<br>![19_live_auto_eat](docs/screenshots/19_live_auto_eat.png) | **20_live_auto_gapple.png**<br>Live test: at 3.5 hearts, eating the enchanted golden apple with its effect icons<br>![20_live_auto_gapple](docs/screenshots/20_live_auto_gapple.png) |
| **21_live_mob_aura.png**<br>Live test: Mob Aura killed the zombie, diamond sword picked, advancement shown<br>![21_live_mob_aura](docs/screenshots/21_live_mob_aura.png) | **22_live_player_aura_hit.png**<br>Player Aura test: the hit lands on Player124 (red, knocked back); Pick Weapon has moved the hotbar selection to the diamond sword<br>![22_live_player_aura_hit](docs/screenshots/22_live_player_aura_hit.png) |
| **23_live_player_aura_victim.png**<br>Player Aura test, victim view (Player124): Player892 mid-swing and the health bar down to 7 hearts<br>![23_live_player_aura_victim](docs/screenshots/23_live_player_aura_victim.png) | **24_live_player_aura_after.png**<br>Player Aura test: Player124 about 2 blocks away right after the hit; the diamond sword is held and selected<br>![24_live_player_aura_after](docs/screenshots/24_live_player_aura_after.png) |
| **25_live_player_aura_friend.png**<br>Player Aura test: `Added friend Player124`, the friend stands in front and takes no damage<br>![25_live_player_aura_friend](docs/screenshots/25_live_player_aura_friend.png) | |

### Live test in Minecraft 26.4.1 (real game)

The fixed modules were tested in the real 26.4.1 client (`./gradlew runClient`) in the
singleplayer world `New World`, with commands enabled, Debug Logging on, on a 17x17 stone
platform in the air at Y=78. Mobs were spawned with `/summon`. What happened:

| Module | Setup | What the game did |
| --- | --- | --- |
| Refill: Firework Rockets | Full hotbar; slot 1 held 3 rockets, slot 10 in the main inventory held 64; slot 1 selected | Log: `auto refill firework rockets from slot 19 to hotbar slot 0`. Hotbar slot 1 changed from 3 to 64 rockets. |
| Auto Eat | No food in the hotbar; main inventory had cooked beef, bread and chorus fruit; 3 s of Hunger effect lowered the food bar | Log: `auto eat: move minecraft:cooked_beef from slot 22 to slot 8`. It picked cooked beef (not bread, not chorus fruit), ate one (stack 16 -> 15) and the food bar went back to full. |
| Gapple at Low HP | Normal and enchanted golden apples in the main inventory, none in the hotbar; `/damage @s 13` left 7 HP | Log: `auto eat: move minecraft:enchanted_golden_apple from slot 24 to slot 8`. It picked the enchanted apple over the normal one, ate one (stack 4 -> 3), the effect icons showed, and health went back to 10 hearts. |
| Auto Totem | Offhand empty, one totem in the main inventory | Log: `auto totem from slot 29`. The totem moved to the offhand slot. |
| Mob Aura + Pick Weapon | Slot 1: wooden sword (selected), slot 2: diamond sword; a NoAI zombie spawned 2 blocks away | The hotbar highlight moved to the diamond sword, the zombie died in about 2 s, and the Monster Hunter advancement appeared. |
| Mob Aura reach | A NoAI zombie spawned 5 blocks away | After 6 s it still had 20.0 HP and had not been hit. |
| Mob Aura line of sight | A NoAI creeper 2.7 blocks away behind a 1-block stone wall, clear of the wall | After 11 s it still had 20.0 HP. After the wall was removed it was killed within seconds. |

Notes from the test:

- The first wall tests looked like a failure: the spawned mob stood exactly on a block edge and
  its hit box overlapped the wall block by 0.3, so it took suffocation damage. With the mob
  placed clear of the wall, it took no damage behind the wall. This was a test setup error,
  not a mod bug.
- `Player Aura` was tested later with a second player on a local dedicated 26.4.1 server; see
  the next section.

### Player Aura test with a second player (local 26.4.1 server)

Setup: a vanilla 26.4.1 dedicated server on this machine (`online-mode=false`, superflat
world, difficulty Peaceful, PvP on) and two dev clients (`./gradlew runClient`) joined to it:
Player892 with QuantzMod (`PLAYER_AURA` and `PLAYER_WEAPON` on, Debug Logging on) and Player124
with only `WATERMARK` on. Player892 held a wooden sword in hotbar slot 1 (selected) and a
diamond sword in slot 2. The victim was moved with `/tp Player124 Player892` and the server
console was asked for `data get entity ... Health` and `data get entity ... SelectedItemSlot`.

| Check | Setup | What happened |
| --- | --- | --- |
| Out of reach (player) | Player124 stood 16 blocks away | Health stayed 20.0. The debug line of Player892 showed `players=1`: the other player was visible but not attacked. |
| Hit on a real player | Player124 teleported to 1.7 blocks in front of Player892; both idle | Health of Player124 fell from 20.0 to 14.0 in about 1 s. The hit frame shows the victim red and in the air (knockback), and the victim's view shows Player892 swinging with the health bar at 7 hearts. |
| Pick Weapon | Slot 1 wooden sword selected, slot 2 diamond sword | `SelectedItemSlot` changed from 0 to 1 on the first attack; the hotbar highlight and the held item moved to the diamond sword. The first hit still did the lower wooden sword damage (20.0 -> 17.0, about 3); the next hit did about 6. |
| Reach after knockback | Same pair, no further teleport | The knockback moved Player124 from 1.7 to 3.7 blocks away (another run: 4.8 blocks). Past the 3.0 attack reach the attacks stopped and health stayed at 20.0 (Peaceful regeneration filled it back from 17.0). |
| Friend skip | Pressed `N` on Player892: chat `Added friend Player124`, config `friends=Player124`; Player124 teleported to 1.7 blocks in front | Health stayed 20.0 for 3.3 s; no attack. |
| Friend removed | Pressed `N` again: `friends=` empty; Player124 teleported to 1.7 blocks in front | Attacks came back: 20.0 -> 17.0 (1 s) -> 13.0 (2 s), then regeneration to 16.0 (3 s). |

Notes from this test:

- The dedicated server started with `white-list=true` and night fell; slimes killed both idle
  players before the test. The server was set to Peaceful with `/difficulty peaceful` and the
  test was repeated. This was a test setup issue, not a mod bug.
- `pauseOnLostFocus` was set to `false` in both clients. With any screen open (pause menu),
  Player Aura does nothing by design (`screenOpen()` check); the default option opens the pause
  menu when the window loses focus.
- The hits did a little less damage than the weapon attribute (diamond sword shows Attack
  Damage 7.0, hits did about 6). The software-rendered clients ran slowly and the server saw
  the attack strength a little below 1.0. The mod attacks only when the client says the attack
  is ready.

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

- All 7 version folders were built with Gradle in this workspace (`./gradlew build`, jars created).
- Minecraft 26.4.1 was started for real with `./gradlew runClient` and QuantzMod loaded
  (`[QuantzMod] loaded 171 modules`, `[QuantzMod] client ready on 26.4.1`). The latest session
  confirmed the reworked UI: all 7 tabs, the SETTINGS tab with every row and both diagnostic
  lines visible at 854x480, Gold and Rainbow accent changes, enabled cards for Coordinates, FPS
  and Durability, hover text in the footer, the pager, and global search (`aura` -> 4 results
  with the AUTO tag). SETTINGS showed `outline OK` for the glow hook in the world. The earlier
  session confirmed HUD drawing, the FPS readout and the HUD on the death screen. See
  `docs/screenshots/`.
- The new module logic (refill on a full hotbar, safe-food Auto Eat from the inventory,
  enchanted-gapple priority, aura reach and line of sight, weapon choice) was checked with the
  Java smoke harness against a fake game: all checks pass, 171 modules, no error logs. Most of
  it was then exercised in the live 26.4.1 world; see "Live test in Minecraft 26.4.1" above.
  `Player Aura` and `Player Aura: Pick Weapon` were then tested with a second player on a
  local dedicated 26.4.1 server; see "Player Aura test with a second player" above.
- The GitHub Actions `build` workflow passed all 7 matrix jobs (1.21.11, 26.1, 26.1.2, 26.2,
  26.3, 26.4, 26.4.1) for this update on `main`.
- Only 26.4.1 was run in-game. The 1.21.11 / 26.1 / 26.1.2 / 26.2 / 26.3 / 26.4 folders were
  compiled and statically checked against their Minecraft jars, but not launched in a game
  session here. Test them in a local world first and keep backups.
- Glow hooks: the 26.4.1 sessions showed `Hooks  outline OK` in SETTINGS and
  `glowHook=true colorHook=false` in the debug line, so the outline hook ran in the world. A glow
  module was not switched on, so actual highlight rendering and the color hook were not seen.
  Keep in mind that mixin behavior can differ between versions.
- Finders only see block entities in loaded chunks inside render distance.
- The client only knows what the vanilla client knows; modules do not bypass server-side checks.
- `Player Aura` attacks players who are not on your friend list. Use it only where allowed.
- Glow modules need the outline/color mixin hooks. If highlights do not show, turn on Debug
  Logging and search `latest.log` for `[QuantzMod]`; SETTINGS shows hook status live.
