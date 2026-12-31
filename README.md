# QuantzMod v2.0.0

QuantzMod is a client-side Fabric utility mod for anarchy servers and singleplayer worlds.
This version keeps the supplied QuantzMod base layout and improves it with a new menu,
**107 new working modules**, per-module keybinds and a Coordinates quick toggle. Total:
**219 modules** (112 from the base + 107 new). No placeholder modules. The full list is in
[MODULES.md](MODULES.md).

## Latest update (current build)

### Anarchy modules (batch 5): Elytra Fly on the ground + 13 anarchy modules

**Elytra Fly** now also works on the ground. On the ground it hovers in place, Space lifts
off, W/A/S/D or the arrow keys move along the camera yaw, Shift goes down; in the air the
same keys work with or without the elytra open. While the module steers, `ElytraPhysicsMixin`
skips the glide branch (`travelFallFlying` / 1.21.11 `travelGliding`) and the normal air
branch (`travelInAir` / 1.21.11 `travelMidAir`), so the vanilla physics no longer pulls or
slows the player and the camera pitch does not steer. Strict caps the speed at 1.4 b/t,
Relaxed uses `elytraSpeed` (1.8 b/t default, up to 2.5 b/t).

**13 new anarchy modules** (common anarchy client set): `NUKER` (mines every breakable block
in a 5 block cube around you, nearest first, through the vanilla destroy loop), `AUTO_CITY`
(mines the feet and head level blocks around the nearest enemy), `FAST_BREAK` (keeps the
destroy loop on the crosshair block while attack is held), `ANTI_TRAP` (mines the block
above your head, then the head-level sides, when boxed in), `BURROW` (places obsidian in
your own feet cell), `BLOCKER` (places obsidian in the enemy's feet and head cells),
`AUTO_WEB` (places a cobweb at the enemy's feet), `BED_AURA` (Nether/End: places a bed
beside the enemy and uses it on the next tick), `LIQUID_FILLER` (fills nearby water and
lava cells with solid blocks), `AUTO_BOW_RELEASE` (releases a bow at 20 ticks, a crossbow at
25 ticks), `NO_SLOW` (no item-use movement slowdown, `NoSlowMixin`), `ANTI_VOID` (teleports
back to the last ground position under y = -62) and `CHEST_AURA` (opens the nearest chest,
barrel or shulker box in reach).

New `Game` hooks on all 7 versions: `breakBlock`, `stopBreaking`, `useTicks`, `releaseUse`.
Mixin targets were checked with `javap` on every version.

**What was checked for batch 5:** the plain-Java harness now runs 99 checks and all pass
(including on-ground Elytra Fly hover, arrow-key move and Space lift-off, Auto City, Nuker
with the stop call and the bedrock filter, Fast Break, Anti Trap, Burrow, Blocker, Auto Web,
Bed Aura place and use in the Nether plus no action in the Overworld, Liquid Filler, Auto Bow
Release for bow and crossbow, Chest Aura and Anti Void). `./gradlew build` passed for all 7
versions. The batch was **not** run in a live game yet; test it on your server first.

### Movement and utility update (batch 4): 14 new modules and a fixed Elytra Fly

**Elytra Fly (both modes).** The module now only steers a player who is gliding in the air:
if you stand on the ground (even with the module on) nothing happens, so you first jump off a
ledge and open the elytra or boost with a firework. In the air W/A/S/D or the arrow keys move
horizontally along the camera yaw (level), Space goes up, Shift goes down and holding no key
hovers in place. The camera pitch no longer steers. While the module steers, the vanilla
glide physics is cancelled (`ElytraPhysicsMixin` on `LivingEntity.travelFallFlying` /
`travelGliding`) and the move is applied by the core and carried by the normal position
packet, so the player stops exactly when no key is held. Strict caps the speed at 1.4 b/t,
Relaxed flies at `elytraSpeed` (1.8 b/t default, up to 2.5 b/t).

**New modules (14).** `XRAY` (only ores, raw ore blocks, ancient debris, containers, spawners
and vaults are drawn; chunk meshes reload on toggle), `NAMETAGS`, `TRAJECTORIES`, `HITBOXES`,
`PACKET_FLY` (no-clip flight: 0.25 b/t Strict, 0.45 b/t Relaxed), `AUTO_FIREWORK`,
`NAVIGATOR` (path finder with chat commands `!goto <x> <z>`, `!goto <x> <y> <z>`, `!goto`
for the saved waypoint and `!stop`; A* over walkable cells, turns the camera yaw, holds the
keys, replans when stuck and turns off at the target), `AUTO_TRAP`, `SELF_TRAP`,
`HOLE_FILLER`, `FAST_PLACE`, `CHEST_STEALER`, `TRIGGER_BOT` and `PING_SPOOF` (holds every
keep-alive reply for `pingSpoofMs`, 0 to 5000 ms in steps of 250, default 750, 0 = off).
`SETTINGS` has a new **Ping spoof delay** row for it.

**New mixins on all 7 versions:** `XRayBlockStateMixin`, `XRayFaceMixin`, `PingSpoofMixin`,
`MinecraftAccessor`, `ElytraPhysicsMixin`.

**What was checked for batch 4:** a plain-Java test harness (`coretest/CoreTest.java`) ran 73
checks against the shared core (Elytra Fly ground/no-glide/hover/WASD/arrow keys/Space/Shift/
pitch independence/Strict 1.4 cap/Relaxed 1.8-2.5, Packet Fly, Ping Spoof queue and delay,
XRay list and reload, Trigger Bot with friend skip, Auto Firework, path finder commands, A*
step-over of a wall and partial path), all passed; `./gradlew build` passed for all 7 versions
(1.21.11, 26.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1). Mixin targets and field names were checked
with `javap` against the deobfuscated jars of every version. The batch was **not** yet run in a
live game; test on your server before relying on it.

### Anti-cheat bypass depth (batch 3): Strict (2b2t/Grim) and Relaxed (6b6t/Vanilla)

A new **Anti-Cheat Mode** in `SETTINGS` switches the combat, flight and placement helpers
between two profiles. The mode is saved in `quantzmod.properties` as `acMode=0` (Strict,
default) or `acMode=1` (Relaxed).

| Setting (`quantzmod.properties`) | Strict (2b2t/Grim) | Relaxed (6b6t/Vanilla) |
| --- | --- | --- |
| `acMode` | `0` | `1` |
| `elytraSpeed` (Elytra Speed stepper, 0.8 to 2.5 b/t) | `1.35` b/t by default, effective speed capped at 1.4 b/t | `1.8` b/t by default, up to 2.5 b/t |
| `velocityPercent` (Velocity % stepper, 0 to 100 %) | `15` % horizontal, vertical kept at 100 % | `0` % horizontal (knockback packets are dropped), vertical kept at 100 % |
| `crystalDelay` (ticks between Crystal Aura actions) | `2` | `1` |
| Blocks placed per tick (Scaffold, Surround, Crystal Aura) | 1 | 2 |

Cycling Anti-Cheat Mode follows the new defaults for Elytra Speed and Velocity % when they
still hold the old mode's default, sets the crystal delay, saves the file and logs for example
`anti-cheat mode: Relaxed (6b6t/Vanilla) (elytra 1.8 b/t, velocity 0%, crystal delay 1t)`.

**Silent server-side rotations.** `Player Aura`, `Crystal Aura`, `Surround`, `Scaffold` and
`Auto XP` aim the server at the target without moving your camera. In Strict mode on 26.x the
aim rotation rides inside the regular movement packet of the next tick (computed from the eye
position of that tick) and the action (block use, attack, hand swing) goes out at the start of
the tick after that, right before that tick's movement packet, in the same order as a vanilla
click. There is at most one movement packet per tick, no extra rotation packet and no repeated
look: when a queued aim has the same angles as the last one sent, the packet carries the
position only. The next tick sends your real look again. The visible camera does not snap.
A Use Item packet carries the player rotation and the server turns the player to it before the
raycast, so for that one call the aim rotation is put on the player and the next movement
packet repeats it once, like a vanilla click and movement packet in one tick (`BadPacketsJ`,
`ElytraInput` and `AimDuplicateLook` stay quiet).
Relaxed mode and 1.21.11 use the earlier flow (a `ServerboundMovePlayerPacket.Rot` /
`PlayerMoveC2SPacket.LookAndOnGround` packet before and after the action). `Auto XP` no longer
holds the Use key.

**Elytra Fly.** Strict never writes the velocity: Grim predicts vanilla 26.4.1 glide movement
from the last movement and the sent rotation, so the glide is played by the vanilla physics
alone and nothing flags. The glide holds about 1.5 b/t level (it builds up over a few
seconds), more when looking down and less when looking up. Jump tips the view pitch up
(3 degrees per tick, limit -60) for a slower, flatter glide and Sneak tips it down (limit
+45) for a faster dive; the mouse steers the yaw. `elytraSpeed` applies to Relaxed mode only.
When the server drops the flight in mid-air (the player must be falling, vertical speed under
-0.2) the module taps the jump key for one tick: the vanilla client opens the elytra itself
and sends `START_FALL_FLYING` together with the jump input, which is what Grim's elytra input
check expects. The tap repeats at most once every 8 ticks and only for 40 missed ticks.
Relaxed: zero-gravity directional flight along your look direction at 1.8 b/t (up to 2.5 b/t).

**No Fall.** Strict: no mid-air ground spoofing at all (a 26.4.x server applies the full fall
distance to any on-ground sync in mid-air). Once `fallDistance` is above 2 blocks and the
ground is within about 6 blocks below, it places a clutch: with a water bucket in the hotbar
it aims straight down at the ground block and sends the Use Item packet with the aim rotation
on the player (the packet carries the player rotation, the server turns the player to it and
raycasts the water onto the ground block), otherwise with cobwebs it places a cobweb in
the cell above the ground against the ground block. Relaxed: the old behaviour (ground-sync
once `fallDistance` is above 2.5 blocks).

**Scaffold and Surround.** Blocks are placed only against a solid adjacent block face (an
adjacent block that is not air, not replaceable and not a fluid), with the silent rotation
aimed at the centre of that face, a hand swing packet, and at most 1 placement per tick in
Strict mode (2 in Relaxed mode). In Strict mode the line of sight check accepts a ray that
hits the clicked block on another face (for example the top of the floor block whose side
face is clicked). `Scaffold` bridges ahead: while on the ground it places into the next cell
in the direction of travel about two ticks before you reach it, so the block is on the
server while you are still on the ground. In the air it places in the cell below the feet,
or in the feet cell when the feet are near that cell's top. `Surround` fills the four
foot-level cells next to you and switches off on a jump or a step out of the hole.

**Crystal Aura.** Attacking and placing need line of sight to the crystal's bounding box (six
sample points across the hitbox); placement also needs line of sight to the crystal position.
Every attack and placement is preceded by a silent rotation toward the crystal or the obsidian
face and followed by a hand swing. Attacks and placements wait `crystalDelay` ticks (2 in
Strict mode, 1 in Relaxed mode) between actions.

**Criticals.** The packet mini-hop runs only when you are on the ground, not in water, a
ladder, vines, scaffolding or a cobweb, and moving cleanly (vertical speed at most 0.2 b/t,
horizontal speed at most 0.7 b/t).

- 1.21.11, 26.1, 26.1.2, 26.2: Strict sends three position packets in one tick (`y + 0.0625`,
then `y + 0.04`, then back to `y`, all with `onGround=false`) right before a melee attack;
Relaxed sends the shorter two-packet hop (`y + 0.0625`, then `y`).
- 26.3, 26.4, 26.4.1: the vanilla server kicks with `Invalid move player packet received` when
two position packets arrive in the same tick (`ServerGamePacketListenerImpl` keeps a
`receivedPositionThisTick` flag). The same mini-hop therefore runs across three ticks through
the normal movement packet: `CriticalsSendMixin` replaces `LocalPlayer.sendPosition` while the
hop is active, so the server gets `y + 0.0625` with `onGround=false` on tick 1, `y + 0.04` with
`onGround=false` on tick 2, the aura attack at the end of tick 2 (the server has now seen a
0.0225 block fall off the ground), and `y` with the real `onGround` on tick 3. Exactly one
position packet is sent per tick. `Player Aura` and `Mob Aura` wait for this hop; a manual click
is left unchanged because the server would drop the crit or kick.

**Anti Knockback.** Strict never edits the knockback packet: Grim measures the share of the
knockback taken and flags every other value (`AntiKB`, `AntiExplosion`). Instead the module
presses the movement keys against the impulse: the nearest of the eight movement directions
to the direction opposite the impulse, for as long as the horizontal speed still goes with
the impulse and until it has turned around a little (at most 45 ticks). That is an ordinary
counter-strafe made of vanilla input, which every Grim prediction allows. In the bench the
TNT hit (impulse -0.56 b/t) moved the player -3.17 blocks without the module and -0.96 blocks
with it. Vertical knockback is not touched. Relaxed: **Velocity %** scales the horizontal
part of each knockback packet by that percentage, keeps the vertical part at 100 %, and at
0 % cancels the packet.

### 21 more working modules

- **AUTO (7)**: `Crystal Aura` (attacks End Crystals near non-friend players when the hit is
  strong for them and safe for you, and places a crystal on obsidian or bedrock when you hold
  one), `Surround` (fills the four sides around your feet with obsidian while you stand still),
  `Auto XP` (throws XP Bottles while worn armor is under 95%), `Criticals` (jumps before each
  melee hit), `Auto Armor` (moves the best armor piece into an empty armor slot, keeps an
  equipped elytra), `Auto Tool` (selects the fastest hotbar tool for the block you mine) and
  `Auto Reconnect` (counts down the Reconnect Delay on the disconnect screen, then joins the
  last server again).
- **TRAVEL (7)**: `Flight` (creative-style flight, speed from `flightSpeed`), `Elytra Fly`
  (elytra flight without fireworks, speed from `elytraSpeed`), `No Fall`, `Anti Knockback`,
  `Jesus / Water Walk`, `Step` (1.0 block step height) and `Scaffold` (places hotbar blocks under
  your feet while you move in the air).
- **VISUAL (5)**: `Tracers` (lines to players within 128 blocks), `Breadcrumbs` (orange trail of
  your last 400 positions), `Shulker Peek` (27-slot preview of the hovered Shulker Box in an open
  container), `Freecam` (fly through blocks with your body left behind; movement packets are
  cancelled) and `No Render` (hides portal, nausea, camera overlays and hurt bob, drops
  explosion, weather and smoke particles).
- **WORLD (2)**: `New Chunks` (marks chunks whose packet has no block entities and draws them
  within 80 blocks) and `Hole ESP` (marks obsidian/bedrock holes in a 13x13 area around you;
  green = bedrock, gold = obsidian, red = mixed).

### Per-module keybinds

- Hover a module card and use the trigger to bind a key: the footer shows
  `Press a key...  (Esc to clear)`. Press any key to bind it, Esc to clear it.
- The trigger is set in SETTINGS -> **Keybind Trigger**: Middle-Click (default), Right-Click,
  Shift + Left-Click, or Hover key (K).
- A bound card shows `[KEY]` next to its name; the footer shows it too
  (`Player Highlighter · OFF · [K]`). Press the bound key in game to toggle that module.
- Keys are saved in `quantzmod.properties` as `bind.<MODULE_ID>=<key code>` (for example
  `bind.PLAYER_GLOW=80`). Key codes are normalized GLFW-style codes; the core translates them
  for Minecraft 26.3+ (SDL scancodes), so one binding works on all 7 versions.

### Coordinates off by default, F9 toggle

- `COORDS` is **off by default** on a fresh config; the HUD shows only what you turn on.
- Press **F9** (or the key in SETTINGS -> **Coords key**) in game to toggle `COORDS` without
  opening the menu. The click GUI toggle and F3 behave as before. `HIDE_COORDS` still masks the
  readout.
- SETTINGS has three new rows: **Keybind Trigger**, **Coords key** (click, then press a key) and
  **Reconnect delay** (1 to 30 s, default 5 s).

## UI and anarchy update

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

### 59 new real modules (first batch)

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
- The footer shows the hovered module and its state (`Player Highlighter · OFF`), a bound key
  (`Player Highlighter · OFF · [K]`) or the keybind prompt (`Press a key...  (Esc to clear)`).
- SETTINGS tab: accent color (8 swatches), Anti-Cheat Mode (`Strict (2b2t/Grim)` / `Relaxed (6b6t/Vanilla)`), Elytra Speed stepper (0.8 to 2.5 b/t), Velocity % stepper (0 to 100 %), disconnect health threshold, zoom FOV, debug logging toggle, Keybind Trigger, Coords key, Reconnect delay (1 to 30 s), and live diagnostics (glow hook status, waypoint and friend counts). On small windows the rows become compact and the diagnostics become plain lines, so nothing overlaps the footer.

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
01-16 are the UI session and 17-21 the module test in a singleplayer world, 22-25 are the
Player Aura test on a local dedicated 26.4.1 server with a second player (see below), and
26-32 are the Crystal Aura hit and the latest update on a 26.4.1 client joined to the local
server: F9 coordinates, keybinding, SETTINGS, search and the fresh default HUD, and 33-34 are
the batch 3 Anti-Cheat Mode rows on the final 26.4.1 build. The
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
| **25_live_player_aura_friend.png**<br>Player Aura test: `Added friend Player124`, the friend stands in front and takes no damage<br>![25_live_player_aura_friend](docs/screenshots/25_live_player_aura_friend.png) | **26_live_crystal_aura.png**<br>Crystal Aura: an End Crystal placed on obsidian next to the target, selected in the hotbar<br>![26_live_crystal_aura](docs/screenshots/26_live_crystal_aura.png) |
| **27_live_keybind_prompt.png**<br>Middle-click on a card: footer shows `Press a key...  (Esc to clear)`<br>![27_live_keybind_prompt](docs/screenshots/27_live_keybind_prompt.png) | **28_live_keybind_badge.png**<br>After pressing K: `Player Highlighter [K]` badge and footer `Player Highlighter · OFF · [K]`<br>![28_live_keybind_badge](docs/screenshots/28_live_keybind_badge.png) |
| **29_live_settings_batch2.png**<br>SETTINGS: Keybind Trigger `Hover key (K)`, Coords key `[F9]`, Reconnect delay `- 5 s +`<br>![29_live_settings_batch2](docs/screenshots/29_live_settings_batch2.png) | **30_live_search_hole_esp.png**<br>Global search `hole`: `Hole ESP` result with its WORLD tag, switched ON (WORLD 1/40)<br>![30_live_search_hole_esp](docs/screenshots/30_live_search_hole_esp.png) |
| **31_live_f9_coords.png**<br>After pressing F9 in game: the HUD shows `XYZ 9 -60 -19` next to the watermark<br>![31_live_f9_coords](docs/screenshots/31_live_f9_coords.png) | **32_live_fresh_default_hud.png**<br>Fresh config: only the `QuantzMod` watermark, no XYZ readout (COORDS off by default)<br>![32_live_fresh_default_hud](docs/screenshots/32_live_fresh_default_hud.png) |
| **33_live_settings_ac_strict.png**<br>Batch 3 SETTINGS: Anti-Cheat Mode `Strict (2b2t/Grim)`, Elytra Speed `1.35 b/t`, Velocity `15 %`<br>![33_live_settings_ac_strict](docs/screenshots/33_live_settings_ac_strict.png) | **34_live_settings_ac_relaxed.png**<br>One click later: `Relaxed (6b6t/Vanilla)`, Elytra Speed `1.8 b/t`, Velocity `0 %`<br>![34_live_settings_ac_relaxed](docs/screenshots/34_live_settings_ac_relaxed.png) |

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

### Latest update live check in Minecraft 26.4.1 (real game)

A dev client (`./gradlew runClient`) was joined to the local 26.4.1 dedicated server with a
fresh config file, a 192-module build and Debug Logging on. What happened:

| Check | What happened |
| --- | --- |
| Fresh config defaults | Log: `loaded 192 modules, enabled: [ZOOM, WATERMARK, DURABILITY]`. The HUD showed only the watermark, no XYZ (screenshot 32). Config: `coordsKey=F9`, `bindTrigger=0`, `reconnectDelay=5`. |
| Menu count | The menu showed 192 modules over the 7 tabs (14 + 25 + 22 + 40 + 34 + 36 + 21), SETTINGS rows included Keybind Trigger `Middle-Click`, Coords key `[F9]` and Reconnect delay `- 5 s +`. |
| F9 toggle | F9 key press in game: log `COORDS enabled`, HUD showed `XYZ 9 -60 -19` (screenshot 31). Second F9: log `COORDS disabled`, XYZ gone. |
| Keybind from menu | Middle-click on the `Player Highlighter` card: footer showed `Press a key...  (Esc to clear)` (screenshot 27). Pressing `K`: log `keybind: PLAYER_GLOW = K`, card showed `Player Highlighter [K]` and the footer `Player Highlighter · OFF · [K]` (screenshot 28), config `bind.PLAYER_GLOW=75`. |
| Bound key in game | Menu closed, `K` pressed twice: log `PLAYER_GLOW enabled`, then `PLAYER_GLOW disabled`. |
| Keybind trigger cycle | Clicked the Keybind Trigger row in SETTINGS: logs `keybind trigger: Shift + Left-Click`, `keybind trigger: Hover key (K)`, `keybind trigger: Middle-Click` (config `bindTrigger=0`). Screenshot 29 shows `Hover key (K)`. |
| Coords key capture | Clicked the Coords key row and pressed `F10`: log `coords key: F10`, config `coordsKey=F10`. Menu closed, F10: log `COORDS enabled`. With F9 restored (`coords key: F9`), F9 logged `COORDS disabled`. |
| Reconnect delay | Clicked `+` then `-` on the Reconnect delay row: logs `reconnect delay: 6s`, `reconnect delay: 5s` (config `reconnectDelay=5`). |
| Freecam | `FREECAM` switched on from the search box: log `freecam: on at 8 -60 -9`. Switched off: log `freecam: off at 8 -60 -9`. |
| New modules from search | Search `hole` -> `Hole ESP` result with the WORLD tag, clicked it: log `HOLE_ESP enabled` (screenshot 30), WORLD counter `1/40`. Search `tracers` -> `TRACERS enabled`. |

Notes from this check:

- Not tested live in this session: the full behavior of `Crystal Aura`, `Surround`, `Auto XP`,
  `Criticals`, `Auto Armor`, `Auto Tool`, `Auto Reconnect`, `No Fall`, `Anti Knockback`,
  `Jesus`, `Step`, `Scaffold`, `Flight`, `Elytra Fly`, `New Chunks`, `Breadcrumbs`,
  `Shulker Peek` and `No Render` beyond switching on (`Tracers`, `Hole ESP`) and the
  `Freecam` on/off logs. Their logic is covered by the Java smoke harness; see
  "Verification and limits".
- The earlier dev client build (before the SDL key fix) did not react to F9; 26.4.1 reads SDL
  scancodes, so the core now translates key codes (`Core.toSdl` / `Core.fromSdl`). After the
  fix F9, F10 and the bound keys worked in the real client.

### Master Grim bench (26.4.1, Strict mode)

One master script (external test harness, not part of the mod) builds an arena around the
joined player, turns the tested modules on and off through the menu and checks the server side
with commands. Last run against Grim 2.3.76 on 26.4.1 with `acMode=0`, `elytraSpeed=1.35`,
`velocityPercent=15`, `crystalDelay=2`, `enabled=WATERMARK,DEBUG_LOG,ELYTRA_FLY,SCAFFOLD`
plus the modules the bench switches on:

| Test | Server-side check | Result | Grim flags |
| --- | --- | --- | --- |
| Scaffold | sneak-walk off a bedrock edge over a 3 block pit: obsidian at both bridge cells, player stays at y=-60 | pass (cells AZ+1 and AZ+2) | Simulation x16: two 8 tick bursts, offset 0.035 down to 0.001 after each placed block |
| Elytra Fly | elytra equipped, jump + jump: `FallFlying` true on 4 samples | pass (keeps gliding; speed 9.2 b/s at the start of the glide) | none |
| No Fall, water | drop from 100 blocks with a water bucket: water at the landing cell, no health lost | pass: water at the landing cell, health 20.0 | none |
| No Fall, cobweb | drop from 100 blocks with cobwebs: cobweb at the feet cell, no health lost | pass: cobweb placed, health 20.0 | none |
| Surround | stand still: obsidian at all four side cells; jump switches it off | pass: all four cells, off after the jump, server rotation back at 0,0 | none |
| Anti Knockback | TNT 1.5 blocks to the side, baseline then 15 %: compare the x displacement | pass: dx -0.96 against baseline -3.17 (30 %) | Simulation x16: offset up to 0.063 while the counter keys are held |

What changed after the first bench pass:
- Elytra Fly on Grim: Strict used to write a constant 1.35 b/t velocity, which Grim's
  `PredictionEngineElytra` cannot predict; it flagged `Simulation` every tick, set the player
  back and the measured speed rose to about 40 b/s. Strict now plays the vanilla glide only
  (see Elytra Fly above); the elytra test has no flags. The real 1.35 b/t speed is Relaxed
  mode only.
- No Fall water clutch: the Use Item packet carries the player rotation and the server turns
  the player to it before the raycast, so the aim was lost and the raycast went along the
  camera. The aim rotation is now on the player for the use (`useItemAt`). Water appears at
  the landing cell. A first fix flagged `BadPacketsJ` (use item rotation did not match the
  tick rotation); the movement packet now repeats the aim rotation once, which clears it.
- Elytra restart: the old code sent `START_FALL_FLYING` itself, also when the player had
  only just landed, which flagged `ElytraInput` (started gliding without jumping) and a short
  `Simulation` burst. The restart is now a real one tick jump key tap while falling.
- Anti Knockback: the 15 % explosion scaling flagged `AntiExplosion` and `Simulation` (Grim
  measures the share taken). Strict now leaves the packet alone and counter-strafes with the
  movement keys; the flags are gone and the displacement drops to 30 %.

Open items from this bench:
- The two Simulation bursts above are small horizontal transients (0.054 and 0.063 blocks at
  most, decaying with ground friction) and are the only flags left in the bench. Every other
  Grim check stayed quiet (`AntiKB`, `AntiExplosion`, `BadPacketsJ`, `ElytraInput`,
  `AimDuplicateLook`, `GroundSpoof`, `Timer`).
- Strict elytra speed is vanilla glide speed (about 1.5 b/t level, building up over a few
  seconds); `elytraSpeed` only applies to Relaxed mode.
- Not covered by this bench: Crystal Aura and Player Aura (need a second player or an entity
  target), Relaxed mode, 1.21.11 and the other versions (compile only).

### Batch 3 live check in Minecraft 26.4.1 (real game)

The final 26.4.1 build was run with `./gradlew runClient` on a local vanilla 26.4.1 dedicated
server (`online-mode=false`, flat world, PvP on), config `enabled=WATERMARK,DEBUG_LOG,MOB_AURA,
PLAYER_AURA,PLAYER_WEAPON,CRITICALS,ANTI_KB,NO_FALL,SCAFFOLD,ELYTRA_FLY,CRYSTAL_AURA,AUTO_XP`,
no `acMode` line yet, so the defaults were loaded. What happened:

| Check | What happened |
| --- | --- |
| Startup | Log: `[QuantzMod] loaded 192 modules`, `[QuantzMod] client ready on 26.4.1`, no mixin errors; config saved `acMode=0`, `crystalDelay=2`, `elytraSpeed=1.35`, `velocityPercent=15`. |
| SETTINGS rows | At 854x480 the tab shows `Anti-Cheat Mode  Strict (2b2t/Grim)`, `Elytra Speed  - 1.35 b/t +`, `Velocity %  - 15 % +` between Accent color and Disconnect at low health (screenshot 33). |
| Anti-Cheat Mode click | Log `anti-cheat mode: Relaxed (6b6t/Vanilla) (elytra 1.8 b/t, velocity 0%, crystal delay 1t)`; config `acMode=1`, `crystalDelay=1`, `elytraSpeed=1.8`, `velocityPercent=0`; the row showed `Relaxed (6b6t/Vanilla)`, `1.8 b/t`, `0 %` (screenshot 34). Second click: `anti-cheat mode: Strict (2b2t/Grim) (elytra 1.35 b/t, velocity 15%, crystal delay 2t)` and the Strict values back. |
| Elytra Speed stepper | Clicked `+` twice: `elytra speed: 1.4 b/t`, `elytra speed: 1.45 b/t` (config `1.45`). Clicked `-` twice: `1.4 b/t`, `1.35 b/t` (config `1.35`). |
| Velocity % stepper | Clicked `+`: `velocity %: 20`; clicked `-`: `velocity %: 15` (config `velocityPercent=15`). |
| Movement | Walked forward, strafed, walked back and jumped twice: the server saw the player move from `[-9.5, -60.0, 3.5]` to `[-10.36, -60.0, 11.37]`; debug line `speed=4.3`. No new log errors. |
| Combat (MOB_AURA + CRITICALS, Strict) | A NoAI husk spawned 2 blocks away: health `18.12 -> 14.36 -> 11.54 -> 8.72 -> 4.96` and `Monster Hunter` appeared. Damage per hit was `2.82` = 1.5 x `1.88`; in a comparison run with `CRITICALS` off the same hits did `1.88`, so the critical hits landed. The client was not kicked and `latest.log` stayed free of new errors. The server saw the player at `y = -59.9375` during the hop and back at `-60.0` after the husk died. |
| Disconnect | Server `kick`: the client showed the disconnect screen. Earlier builds logged `[QuantzMod] ERROR in tick ... MojGame.stepHeight` after a disconnect; on this build `latest.log` has no `[QuantzMod]` error at all (only the usual headless-startup errors: authlib 401, Realms, narrator flite, OpenAL). |

Finding from this check: the first 26.4.1 combat run got the client kicked at once with
`Invalid move player packet received`. The 26.4.1 vanilla server allows one position packet per
tick, so the raw three-packet Strict mini-hop was rejected. `Criticals` was changed to the
tick-spaced hop described above (with `CriticalsSendMixin`); the repeated combat runs after the
change stayed connected. This check ran without a second player, so `Player Aura` was not
exercised live in this session.

Not tested live in this check: elytra flight, no-fall micro-clip and clutch, scaffold/surround
placement, crystal aura line of sight and delay, anti-knockback scaling, auto XP look-down and
the silent rotations. They are covered by the Java smoke harness; see "Verification and
limits".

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
- 26.3, 26.4 and 26.4.1 key input uses SDL scancodes (`InputConstants.KEY_BACKSPACE` /
  `KEY_ESCAPE`, `KEY_A=4`, `KEY_K=14`, `KEY_F9=66`); 26.1, 26.1.2, 26.2 and 1.21.11 use GLFW key
  codes (`A=65`, `K=75`, `F9=298`). Both shells forward typing and wheel events to the shared
  menu. The core keeps bindings in GLFW-style codes and translates them for SDL versions
  (`Core.toSdl` / `Core.fromSdl`), so the same `bind.<MODULE>=<code>` entry works everywhere.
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
- **F9**: toggle the Coordinates module in game (key set in SETTINGS -> Coords key).
- **C** (hold): zoom while the Zoom module is on.
- **B**: set waypoint (Waypoints module must be on).
- **N**: add/remove the nearest player from your friend list.
- **Module keys**: bind any key to any module card (trigger set in SETTINGS -> Keybind Trigger:
  Middle-Click, Right-Click, Shift + Left-Click or Hover key K). Press the bound key in game to
  toggle that module.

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

- All 7 version folders were built with Gradle in this workspace (`./gradlew build`, all 7
  `BUILD SUCCESSFUL`, jars created), including the batch 3 anti-cheat changes
  (`quantzmod-2.0.0.jar` in every `build/libs`).
- The Java smoke harness against a fake game passes with 192 modules
  (`SMOKE OK: modules=192 checks=88 events=0 logs=42`). Besides the earlier checks (all
  modules, keybinds, Coords key, COORDS off by default, HIDE_COORDS, SDL key translation, the
  7 reload modules) it now covers batch 3: default settings, Anti-Cheat Mode cycling and
  persistence, elytra speed and velocity clamps, effective elytra speeds, the SETTINGS rows and
  steppers at 1000x600, silent rotation order for Player Aura / Crystal Aura / Surround /
  Scaffold / Auto XP, crystal aura strict delay and line of sight, field-only placement with
  hand swing and the 1-per-tick budget, elytra strict sink and relaxed zero-gravity flight,
  no-fall strict micro-clip, water clutch and cobweb clutch, anti-knockback 15% / 0% scaling,
  criticals eligibility, the tick-spaced criticals hop (offset order, no early attack, single
  position packet per tick) and its same-tick path on multi-packet servers, Auto XP pitch 90
  and the menu drawing at four screen sizes.
- Batch 3 live check in 26.4.1: see "Batch 3 live check in Minecraft 26.4.1" above. The
  Settings rows, both Anti-Cheat modes (log lines and config), the Elytra Speed and Velocity %
  steppers, movement, the Strict criticals hop on aura hits and a clean disconnect were seen
  in the real client. That check found and fixed one real kick (`Invalid move player packet
  received` from the raw 3-packet hop on the 26.4.1 server) and one disconnect log error
  (`MojGame.stepHeight` after leaving a world).
- Minecraft 26.4.1 was started for real with `./gradlew runClient` and QuantzMod loaded
  (`[QuantzMod] loaded 192 modules`, `[QuantzMod] client ready on 26.4.1`). Sessions confirmed
  the reworked UI (all 7 tabs, SETTINGS with every row and both diagnostic lines at 854x480,
  accent changes, hover text, pager, global search) and the latest update: fresh-config
  defaults, F9 coordinates toggle, keybind flow (prompt, badge, saved key, in-game toggle),
  trigger cycling, Coords key capture, Reconnect delay buttons, Freecam on/off and the menu
  showing 192 modules. See `docs/screenshots/` and "Latest update live check" above.
  `Crystal Aura` was watched placing a crystal on obsidian in an earlier live session
  (screenshot 26).
- The new module logic (refill on a full hotbar, safe-food Auto Eat from the inventory,
  enchanted-gapple priority, aura reach and line of sight, weapon choice) was checked with the
  Java smoke harness against a fake game: all checks pass, 192 modules, no error logs. Most of
  it was then exercised in the live 26.4.1 world; see "Live test in Minecraft 26.4.1" above.
  `Player Aura` and `Player Aura: Pick Weapon` were then tested with a second player on a
  local dedicated 26.4.1 server; see "Player Aura test with a second player" above.
- On GitHub, the `build` workflow runs the same 7-version matrix for each push to `main`; open
  the Actions tab and the latest `build` run to see the result for this commit.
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
