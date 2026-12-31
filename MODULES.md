# QuantzMod modules

Total: **219 modules** (112 from the base project + 107 new in v2.0.0). Every module has working logic; there are no placeholder entries.

New in v2.0.0 is marked with **NEW**. Hover a card in the menu to see its current ON/OFF state, or use the search box.

## Module list

### VISUAL (14)

- `PLAYER_GLOW` — Player Highlighter
- `FRIEND_GLOW` — Friend Highlighter
- `HOSTILE_GLOW` — Hostile Highlighter
- `PASSIVE_GLOW` — Animal Highlighter
- `ITEM_GLOW` — Item Highlighter
- `FULLBRIGHT` — Fullbright
- `ZOOM` — Zoom (hold C)
- `WATERMARK` — Watermark
- `MODULE_LIST` — Module List
- `TRACERS` — Tracers **NEW**: Draws a line from the screen center to every player within 128 blocks (green for friends, red for others). Players behind you get an edge marker.
- `BREADCRUMBS` — Breadcrumbs **NEW**: Draws a trail of your last 400 positions (one point every 4 ticks) as an orange line in the world view.
- `SHULKER_PEEK` — Shulker Peek **NEW**: While you hover a Shulker Box in an open container, draws a 27-slot preview grid of the box's contents next to the inventory.
- `FREECAM` — Freecam **NEW**: Detaches your movement from your body: you fly through blocks (WASD, Jump/Sneak for up/down, Sprint is faster) with no gravity and your body stays put. Turning it off puts you back at your body.
- `NO_RENDER` — No Render **NEW**: Hides the portal overlay, the nausea (confusion) overlay, camera overlays and the hurt view bob, and drops explosion, weather and thick smoke particles.

### HUD (25)

- `COORDS` — Coordinates (off by default; press F9 or the Coords key to toggle)
- `NETHER_COORDS` — Nether Coords
- `DIRECTION` — Direction
- `SPAWN_DISTANCE` — Distance From 0,0
- `FPS` — FPS
- `PING` — Ping
- `SPEED` — Speed
- `CLOCK` — Clock
- `SESSION_TIME` — Session Timer
- `WORLD_DAY` — World Day
- `VITALS` — Health and Food
- `ARMOR` — Armor Status
- `HELD_ITEM` — Held Durability
- `HIDE_COORDS` — Hide Coordinates
- `TIME_OF_DAY` — In-Game Time **NEW**: Shows the Minecraft day clock as HH:MM (day starts at 06:00).
- `DAYLIGHT_TIMER` — Daylight Countdown **NEW**: Counts down to night (tick 13000) or to day (tick 24000).
- `DIMENSION` — Dimension **NEW**: Shows Overworld, Nether, End or the raw dimension id.
- `NEAREST_PLAYER` — Nearest Player **NEW**: Shows the closest player with direction, distance and a friend marker.
- `NEAREST_HOSTILE` — Nearest Hostile **NEW**: Shows the closest hostile mob with direction and distance.
- `NEAREST_ITEM` — Nearest Dropped Item **NEW**: Shows the closest dropped item entity with direction and distance.
- `PLAYER_COUNT` — Players In Range **NEW**: Counts players in range and how many of them are friends.
- `ARMOR_PERCENT` — Armor Durability % **NEW**: Shows total remaining armor durability as a percentage and how many pieces are worn.
- `TOTEM_STATUS` — Totem Status **NEW**: Shows whether a totem is in the offhand and how many spare totems are carried.
- `COMBAT_TIMER` — Last Hit Timer **NEW**: Shows how long ago the last heavy hit landed and how much health it took.
- `VERTICAL_SPEED` — Vertical Speed **NEW**: Shows vertical speed in m/s from the change in Y each tick.

### ITEMS (22)

- `TOTEM_COUNT` — Totem Count
- `GAPPLE_COUNT` — Gapple Count
- `PEARL_COUNT` — Pearl Count
- `CRYSTAL_COUNT` — Crystal Count
- `ARROW_COUNT` — Arrow Count
- `ROCKET_COUNT` — Rocket Count
- `XP_COUNT` — XP Bottle Count
- `OBSIDIAN_COUNT` — Obsidian Count
- `FREE_SLOTS` — Free Slots
- `COBWEB_COUNT` — Cobwebs
- `ECHEST_COUNT` — Ender Chests
- `CHORUS_COUNT` — Chorus Fruit
- `DIAMOND_COUNT` — Diamonds
- `NETHERITE_COUNT` — Netherite Ingots
- `ANCHOR_COUNT` — Respawn Anchors
- `GLOWSTONE_COUNT` — Glowstone
- `WATER_COUNT` — Water Buckets
- `TORCH_COUNT` — Torches
- `TNT_COUNT` — TNT
- `IRON_COUNT` — Iron Ingots
- `GOLD_COUNT` — Gold Ingots
- `WIND_COUNT` — Wind Charges

### WORLD (40)

- `PLAYER_FINDER` — Player Finder
- `MOB_COUNT` — Entity Counts
- `ITEM_FINDER` — Dropped Item Finder
- `STORAGE_FINDER` — Storage Finder
- `SPAWNER_FINDER` — Spawner Finder
- `LOGOUT_SPOTS` — Logout Spots
- `WAYPOINTS` — Waypoints (B)
- `DEATH_POINT` — Death Point
- `BEACON_FINDER` — Beacons
- `ENDERCHEST_FINDER` — Placed Ender Chests
- `SHULKER_FINDER` — Placed Shulkers
- `HOPPER_FINDER` — Hoppers
- `FURNACE_FINDER` — Furnaces
- `SIGN_FINDER` — Signs
- `BREWING_FINDER` — Brewing Stands
- `VAULT_FINDER` — Vaults
- `BASE_DETECTOR` — Base Detector
- `RARE_DROPS` — Rare Drop Finder
- `CHEST_FINDER` — Chests **NEW**: Finds normal chests in loaded chunks and shows the nearest five with direction, distance and coordinates.
- `BARREL_FINDER` — Barrels **NEW**: Finds barrels in loaded chunks with direction, distance and coordinates.
- `TRAPPED_CHEST_FINDER` — Trapped Chests **NEW**: Finds trapped chests in loaded chunks with direction, distance and coordinates.
- `DISPENSER_FINDER` — Dispensers **NEW**: Finds dispensers in loaded chunks with direction, distance and coordinates.
- `DROPPER_FINDER` — Droppers **NEW**: Finds droppers in loaded chunks with direction, distance and coordinates.
- `CRAFTER_FINDER` — Crafters **NEW**: Finds crafters in loaded chunks with direction, distance and coordinates.
- `LECTERN_FINDER` — Lecterns **NEW**: Finds lecterns in loaded chunks with direction, distance and coordinates.
- `JUKEBOX_FINDER` — Jukeboxes **NEW**: Finds jukeboxes in loaded chunks with direction, distance and coordinates.
- `CONDUIT_FINDER` — Conduits **NEW**: Finds conduits in loaded chunks with direction, distance and coordinates.
- `CAMPFIRE_FINDER` — Campfires **NEW**: Finds campfires and soul campfires in loaded chunks with direction, distance and coordinates.
- `TRIAL_SPAWNER_FINDER` — Trial Spawners **NEW**: Finds trial spawners in loaded chunks with direction, distance and coordinates.
- `BANNER_FINDER` — Banners **NEW**: Finds banners in loaded chunks with direction, distance and coordinates.
- `SKULL_FINDER` — Skulls & Heads **NEW**: Finds player heads and skulls in loaded chunks with direction, distance and coordinates.
- `BED_FINDER` — Beds **NEW**: Finds beds in loaded chunks with direction, distance and coordinates.
- `BELL_FINDER` — Bells **NEW**: Finds bells in loaded chunks with direction, distance and coordinates.
- `COMPARATOR_FINDER` — Comparators **NEW**: Finds comparators in loaded chunks with direction, distance and coordinates.
- `DAYLIGHT_FINDER` — Daylight Detectors **NEW**: Finds daylight detectors in loaded chunks with direction, distance and coordinates.
- `CHISELED_BOOKSHELF_FINDER` — Chiseled Bookshelves **NEW**: Finds chiseled bookshelves in loaded chunks with direction, distance and coordinates.
- `POT_FINDER` — Decorated Pots **NEW**: Finds decorated pots in loaded chunks with direction, distance and coordinates.
- `KITCHEN_FINDER` — Smokers & Blast Furnaces **NEW**: Finds smokers and blast furnaces in loaded chunks with direction, distance and coordinates.
- `NEW_CHUNKS` — New Chunks **NEW**: Marks chunks whose packet has no block entities (a sign of freshly generated terrain) and draws them as a faint teal overlay within 80 blocks. Stores up to 4096 chunks.
- `HOLE_ESP` — Hole ESP **NEW**: Scans a 13x13 area around you for 1x2 holes with an obsidian, ancient debris, crying obsidian or bedrock floor and four solid sides, and marks each one. Green = bedrock only, gold = obsidian only, red = mixed. Up to 64 holes.

### ALERTS (34)

- `PLAYER_ALERT` — Player Alert
- `LOW_HEALTH` — Low Health
- `LOW_FOOD` — Low Food
- `LOW_TOTEMS` — No Spare Totem
- `DURABILITY` — Durability
- `INVENTORY_FULL` — Inventory Full
- `CREEPER_ALERT` — Creeper Nearby
- `VOID_ALERT` — Void Warning
- `TOTEM_POP` — Totem Used
- `TNT_ALERT` — TNT Nearby
- `CRYSTAL_ALERT` — Crystal Nearby
- `WARDEN_ALERT` — Warden Nearby
- `PHANTOM_ALERT` — Phantom Nearby
- `GHAST_ALERT` — Ghast Nearby
- `WITHER_ALERT` — Wither Nearby
- `NO_WATER` — No Water Bucket
- `NO_FOOD` — Out of Food
- `NO_ROCKETS` — Elytra: No Rockets
- `STRANGER_CLOSE` — Stranger Close
- `ARMOR_MISSING` — Missing Armor
- `BIG_HIT` — Heavy Damage
- `FALLING` — Falling Fast
- `NO_PEARLS` — No Ender Pearls **NEW**: Alerts when no ender pearls are carried.
- `NO_CRYSTALS` — No End Crystals **NEW**: Alerts when no end crystals are carried.
- `NO_GAPPLES` — No Golden Apples **NEW**: Alerts when no golden or enchanted golden apples are carried.
- `LOW_ROCKETS` — Low Rockets (Elytra) **NEW**: Alerts when an elytra is equipped and fewer than 8 firework rockets remain.
- `SHIELD_LOW` — Shield Almost Broken **NEW**: Alerts when the offhand shield is at 16% durability or below.
- `BOW_NO_ARROWS` — Bow Without Arrows **NEW**: Alerts when a bow or crossbow is held with no arrows in the inventory.
- `FRIEND_NEARBY` — Friend Nearby **NEW**: Alerts when a friend on your friend list is within 16 blocks.
- `WAYPOINT_NEAR` — Waypoint Nearby **NEW**: Alerts when your saved waypoint is within 48 blocks in this dimension.
- `LOGOUT_NEARBY` — Logout Nearby **NEW**: Alerts when a recorded logout spot is within 32 blocks.
- `LOW_OBSIDIAN` — Low Obsidian **NEW**: Alerts when fewer than 16 obsidian are carried.
- `LOW_XP` — Low XP Bottles **NEW**: Alerts when fewer than 16 XP bottles are carried.
- `OFFHAND_NO_TOTEM` — Offhand Totem Missing **NEW**: Alerts when a totem is carried but none is in the offhand.

### AUTO (36)

- `AUTO_TOTEM` — Auto Totem
- `AUTO_EAT` — Auto Eat
- `HOTBAR_REFILL` — Hotbar Refill
- `AUTO_DISCONNECT` — Disconnect: Low HP
- `PLAYER_DISCONNECT` — Disconnect: Stranger
- `AUTO_SPRINT` — Auto Sprint
- `AUTO_WALK` — Auto Walk
- `AUTO_JUMP` — Hold Jump
- `AUTO_SWIM` — Auto Swim
- `SNEAK_TOGGLE` — Hold Sneak
- `AUTO_MINE` — Hold Mine
- `ANTI_AFK` — Anti AFK
- `YAW_LOCK` — Highway Yaw Lock
- `AUTO_RESPAWN` — Auto Respawn
- `DEBUG_LOG` — Debug Logging
- `MOB_AURA` — Mob Aura (no players)
- `AUTO_WEAPON` — Mob Aura: Pick Weapon
- `AUTO_GAPPLE` — Gapple at Low HP
- `HOTBAR_TOTEM` — Hotbar Spare Totem
- `NO_TOTEM_LOG` — Disconnect: No Totem
- `PLAYER_AURA` — Player Aura **NEW**: Attacks the nearest non-friend player inside the real attack reach when the attack is ready and the target is in line of sight. Friends are skipped. Aims with a silent server-side look packet (no camera snap).
- `PLAYER_WEAPON` — Player Aura: Pick Weapon **NEW**: While Player Aura is on, selects the best sword, axe or mace in the hotbar before attacking.
- `AUTO_REFILL_ROCKETS` — Refill: Firework Rockets **NEW**: Fills an empty hotbar slot, or swaps the smallest firework rocket stack in the hotbar with a larger stack from the main inventory. A full hotbar without rockets is left alone.
- `AUTO_REFILL_PEARLS` — Refill: Ender Pearls **NEW**: Fills an empty hotbar slot, or swaps a low ender pearl stack in the hotbar with a larger stack from the main inventory.
- `AUTO_REFILL_GAPS` — Refill: Golden Apples **NEW**: Fills an empty hotbar slot, or swaps a low golden or enchanted golden apple stack in the hotbar with a larger stack from the main inventory.
- `AUTO_REFILL_FOOD` — Refill: Food **NEW**: Fills an empty hotbar slot, or swaps a low food stack in the hotbar with a larger stack from the main inventory.
- `AUTO_REFILL_XP` — Refill: XP Bottles **NEW**: Fills an empty hotbar slot, or swaps a low XP bottle stack in the hotbar with a larger stack from the main inventory.
- `AUTO_REFILL_ECHEST` — Refill: Ender Chests **NEW**: Fills an empty hotbar slot, or swaps a low ender chest stack in the hotbar with a larger stack from the main inventory.
- `AUTO_REFILL_OBSIDIAN` — Refill: Obsidian **NEW**: Fills an empty hotbar slot, or swaps a low obsidian stack in the hotbar with a larger stack from the main inventory.
- `CRYSTAL_AURA` — Crystal Aura **NEW**: Attacks End Crystals near non-friend players when the hit is strong for them and safe for you. With an End Crystal in the main hand or offhand it also places one on obsidian or bedrock next to a target. Needs line of sight to the crystal, aims and swings with silent packets and waits the crystal delay (2 ticks Strict, 1 tick Relaxed).
- `SURROUND` — Surround **NEW**: Moves obsidian into the hotbar and fills the four sides around your feet while you stand still. Turns off when you jump or leave the hole, and gives back your hotbar slot. Places only against solid neighbour block faces with a silent rotation, hand swing and 1 placement per tick in Strict mode.
- `AUTO_XP` — Auto XP **NEW**: Throws XP Bottles while worn armor is under 95% after one piece drops under 85%. Pulls bottles from the main inventory into an empty hotbar slot, throws every 4 ticks with a silent look-down packet and gives back the hotbar slot when done.
- `CRITICALS` — Criticals **NEW**: Packet mini-hop instead of a jump: Strict `0.0625 -> 0.04 -> 0.0` Y offsets, Relaxed `0.0625 -> 0.0`. On 26.3+ the offsets run across three ticks through the normal movement packet (one position packet per tick). Skips water, ladders, vines, scaffolding, cobwebs, sneaking, elytra and fast movement.
- `AUTO_ARMOR` — Auto Armor **NEW**: Moves the best armor piece (netherite, diamond, iron, chainmail/turtle helmet, golden, leather) from the main inventory into an empty armor slot. Keeps an equipped elytra. One swap per tick.
- `AUTO_TOOL` — Auto Tool **NEW**: While the attack key is held, selects the hotbar tool with the highest break speed for the block you look at, and restores your old slot when you let go.
- `AUTO_RECONNECT` — Auto Reconnect **NEW**: On the disconnect screen, counts down the Reconnect Delay (default 5 s, set in SETTINGS) and joins the last server again. The countdown is drawn on the screen.

### TRAVEL (21)

- `ETA` — Waypoint ETA
- `TRAVELLED` — Distance Travelled
- `TOP_SPEED` — Top Speed
- `HIGHWAY` — Highway Offset
- `ELYTRA_TIME` — Elytra Time Left
- `CHUNK_POS` — Chunk Position
- `PORTAL_CALC` — Portal Coords
- `WAYPOINT_DISTANCE` — Waypoint Distance **NEW**: Shows distance to your waypoint in the current dimension.
- `WAYPOINT_DY` — Waypoint Height Diff **NEW**: Shows height difference to your waypoint in blocks.
- `DEATH_DISTANCE` — Death Distance **NEW**: Shows distance to your last recorded death point in the current dimension.
- `WAYPOINT_BEARING` — Waypoint Bearing **NEW**: Shows compass heading and degrees from you to your waypoint.
- `DEATH_BEARING` — Death Bearing **NEW**: Shows compass heading and degrees from you to your death point.
- `AVG_SPEED` — Average Speed **NEW**: Shows total distance divided by session time in m/s.
- `REGION_COORDS` — Region File **NEW**: Shows the region file coordinates (r.X.Z) for your position. Respects Hide Coordinates.
- `FLIGHT` — Flight **NEW**: Creative-style flight: WASD and yaw at the Flight Speed setting (`flightSpeed`, default 1.0), Jump up, Sneak down, hover otherwise.
- `ELYTRA_FLY` — Elytra Fly **NEW**: Works in the air and on the ground: on the ground press Space to lift off, or jump off a ledge and use a firework to glide as usual. W/A/S/D or the arrow keys move along the camera yaw (level), Space goes up, Shift goes down and no key held hovers in place; the camera pitch does not steer. While the module steers, the vanilla travel movement (glide and normal air) is skipped (`ElytraPhysicsMixin`), the move is sent by the normal position packet. Strict caps the speed at 1.4 b/t; Relaxed flies at `elytraSpeed` (0.8 to 2.5 b/t, 1.8 default).
- `NO_FALL` — No Fall **NEW**: Strict: never spoofs the ground in mid-air; when `fallDistance > 2` and the ground is within about 6 blocks it sends the Use Item packet for the water bucket with the downward aim rotation on the player (the packet carries the player rotation, the server raycasts along it), or places a cobweb at the feet cell from the hotbar. Relaxed: ground-sync while falling more than 2.5 blocks.
- `ANTI_KB` — Anti Knockback **NEW**: Strict never edits the knockback packet (Grim measures the share taken); it presses the movement keys against the impulse (nearest of the eight directions, up to 45 ticks) like a counter-strafe: the TNT bench hit drops from -3.17 to -0.96 blocks. Relaxed: keeps Velocity % of the horizontal server velocity and 100% of the vertical part (0% = packet dropped).
- `JESUS` — Jesus / Water Walk **NEW**: Lets you walk on water: keeps you at the surface with forward speed. Jump rises; Sneak still sinks and swims normally.
- `STEP` — Step **NEW**: Raises step height to 1.0 block while on (vanilla 0.6), so you walk up full blocks.
- `SCAFFOLD` — Scaffold **NEW**: While you walk it bridges ahead (the next cell in the direction of travel, placed while you are still on the ground); in the air it places a hotbar block under your feet (obsidian, ender chest, netherrack first, then any block), then gives back your hotbar slot. Places only against solid neighbour block faces with a silent rotation and hand swing, at most 1 block per tick in Strict mode.

## Keybinds

- Every module can have its own keybind. Hover a module card and use the trigger to start binding: the footer shows `Press a key...  (Esc to clear)`.
- The trigger is set in SETTINGS -> Keybind Trigger: Middle-Click (default), Right-Click, Shift + Left-Click, or Hover key (K).
- Press any key to bind it. A bound card shows `[KEY]` next to its name and the footer shows it too (for example `Player Highlighter · OFF · [K]`).
- Press Esc during binding to clear the key. Press the bound key in game (with no menu open) to toggle that module.
- Keys are saved in `quantzmod.properties` as `bind.<MODULE_ID>=<key code>` (for example `bind.PLAYER_GLOW=80` for P). Key codes are normalized GLFW-style codes (A=65, K=75, F9=298, Esc=256). Minecraft 26.3 and newer read SDL scancodes, so the core translates them; the same binding works on every version.

## Coordinates and F9

- `COORDS` is **off by default** on a fresh config. The HUD shows only the modules you turn on.
- Press **F9** (or the key set in SETTINGS -> Coords key) to toggle `COORDS` in game without opening the menu. The click GUI toggle and the keyboth log `COORDS enabled` / `COORDS disabled`.
- F3 is not changed. `HIDE_COORDS` still masks the coordinates readout, and `REGION_COORDS` respects it.
- SETTINGS has three new rows: **Keybind Trigger**, **Coords key** (click, then press a key to change it), and **Reconnect delay** (1 to 30 s, used by Auto Reconnect).

## New module details (v2.0.0)

The 59 new modules from the first batch and what they do:

- **In-Game Time** (`TIME_OF_DAY`, HUD): Shows the Minecraft day clock as HH:MM (day starts at 06:00).
- **Daylight Countdown** (`DAYLIGHT_TIMER`, HUD): Counts down to night (tick 13000) or to day (tick 24000).
- **Dimension** (`DIMENSION`, HUD): Shows Overworld, Nether, End or the raw dimension id.
- **Nearest Player** (`NEAREST_PLAYER`, HUD): Shows the closest player with direction, distance and a friend marker.
- **Nearest Hostile** (`NEAREST_HOSTILE`, HUD): Shows the closest hostile mob with direction and distance.
- **Nearest Dropped Item** (`NEAREST_ITEM`, HUD): Shows the closest dropped item entity with direction and distance.
- **Players In Range** (`PLAYER_COUNT`, HUD): Counts players in range and how many of them are friends.
- **Armor Durability %** (`ARMOR_PERCENT`, HUD): Shows total remaining armor durability as a percentage and how many pieces are worn.
- **Totem Status** (`TOTEM_STATUS`, HUD): Shows whether a totem is in the offhand and how many spare totems are carried.
- **Last Hit Timer** (`COMBAT_TIMER`, HUD): Shows how long ago the last heavy hit landed and how much health it took.
- **Vertical Speed** (`VERTICAL_SPEED`, HUD): Shows vertical speed in m/s from the change in Y each tick.
- **Chests** (`CHEST_FINDER`, WORLD): Finds normal chests in loaded chunks and shows the nearest five with direction, distance and coordinates.
- **Barrels** (`BARREL_FINDER`, WORLD): Finds barrels in loaded chunks with direction, distance and coordinates.
- **Trapped Chests** (`TRAPPED_CHEST_FINDER`, WORLD): Finds trapped chests in loaded chunks with direction, distance and coordinates.
- **Dispensers** (`DISPENSER_FINDER`, WORLD): Finds dispensers in loaded chunks with direction, distance and coordinates.
- **Droppers** (`DROPPER_FINDER`, WORLD): Finds droppers in loaded chunks with direction, distance and coordinates.
- **Crafters** (`CRAFTER_FINDER`, WORLD): Finds crafters in loaded chunks with direction, distance and coordinates.
- **Lecterns** (`LECTERN_FINDER`, WORLD): Finds lecterns in loaded chunks with direction, distance and coordinates.
- **Jukeboxes** (`JUKEBOX_FINDER`, WORLD): Finds jukeboxes in loaded chunks with direction, distance and coordinates.
- **Conduits** (`CONDUIT_FINDER`, WORLD): Finds conduits in loaded chunks with direction, distance and coordinates.
- **Campfires** (`CAMPFIRE_FINDER`, WORLD): Finds campfires and soul campfires in loaded chunks.
- **Trial Spawners** (`TRIAL_SPAWNER_FINDER`, WORLD): Finds trial spawners in loaded chunks.
- **Banners** (`BANNER_FINDER`, WORLD): Finds banners in loaded chunks, which often mark bases and stash rooms.
- **Skulls & Heads** (`SKULL_FINDER`, WORLD): Finds player heads and skulls in loaded chunks.
- **Beds** (`BED_FINDER`, WORLD): Finds beds in loaded chunks.
- **Bells** (`BELL_FINDER`, WORLD): Finds bells in loaded chunks.
- **Comparators** (`COMPARATOR_FINDER`, WORLD): Finds comparators in loaded chunks.
- **Daylight Detectors** (`DAYLIGHT_FINDER`, WORLD): Finds daylight detectors in loaded chunks.
- **Chiseled Bookshelves** (`CHISELED_BOOKSHELF_FINDER`, WORLD): Finds chiseled bookshelves in loaded chunks.
- **Decorated Pots** (`POT_FINDER`, WORLD): Finds decorated pots in loaded chunks.
- **Smokers & Blast Furnaces** (`KITCHEN_FINDER`, WORLD): Finds smokers and blast furnaces in loaded chunks.
- **No Ender Pearls** (`NO_PEARLS`, ALERTS): Alerts when no ender pearls are carried.
- **No End Crystals** (`NO_CRYSTALS`, ALERTS): Alerts when no end crystals are carried.
- **No Golden Apples** (`NO_GAPPLES`, ALERTS): Alerts when no golden or enchanted golden apples are carried.
- **Low Rockets (Elytra)** (`LOW_ROCKETS`, ALERTS): Alerts when an elytra is equipped and fewer than 8 firework rockets remain.
- **Shield Almost Broken** (`SHIELD_LOW`, ALERTS): Alerts when the offhand shield is at 16% durability or below.
- **Bow Without Arrows** (`BOW_NO_ARROWS`, ALERTS): Alerts when a bow or crossbow is held with no arrows in the inventory.
- **Friend Nearby** (`FRIEND_NEARBY`, ALERTS): Alerts when a friend on your friend list is within 16 blocks.
- **Waypoint Nearby** (`WAYPOINT_NEAR`, ALERTS): Alerts when your saved waypoint is within 48 blocks in this dimension.
- **Logout Nearby** (`LOGOUT_NEARBY`, ALERTS): Alerts when a recorded logout spot is within 32 blocks.
- **Low Obsidian** (`LOW_OBSIDIAN`, ALERTS): Alerts when fewer than 16 obsidian are carried.
- **Low XP Bottles** (`LOW_XP`, ALERTS): Alerts when fewer than 16 XP bottles are carried.
- **Offhand Totem Missing** (`OFFHAND_NO_TOTEM`, ALERTS): Alerts when a totem is carried but none is in the offhand.
- **Player Aura** (`PLAYER_AURA`, AUTO): Attacks the nearest non-friend player inside the real attack reach when the attack is ready and the target is in line of sight. Friends are skipped. Aims with a silent server-side look packet (no camera snap).
- **Player Aura: Pick Weapon** (`PLAYER_WEAPON`, AUTO): While Player Aura is on, selects the best sword, axe or mace in the hotbar before attacking.
- **Refill: Firework Rockets** (`AUTO_REFILL_ROCKETS`, AUTO): Fills an empty hotbar slot, or swaps the smallest firework rocket stack in the hotbar with a larger stack from the main inventory. A full hotbar without rockets is left alone.
- **Refill: Ender Pearls** (`AUTO_REFILL_PEARLS`, AUTO): Fills an empty hotbar slot, or tops up a low ender pearl stack from the main inventory.
- **Refill: Golden Apples** (`AUTO_REFILL_GAPS`, AUTO): Fills an empty hotbar slot, or tops up a low golden or enchanted golden apple stack from the main inventory.
- **Refill: Food** (`AUTO_REFILL_FOOD`, AUTO): Fills an empty hotbar slot, or tops up a low food stack from the main inventory.
- **Refill: XP Bottles** (`AUTO_REFILL_XP`, AUTO): Fills an empty hotbar slot, or tops up a low XP bottle stack from the main inventory.
- **Refill: Ender Chests** (`AUTO_REFILL_ECHEST`, AUTO): Fills an empty hotbar slot, or swaps a low ender chest stack for a larger one from the main inventory.
- **Refill: Obsidian** (`AUTO_REFILL_OBSIDIAN`, AUTO): Fills an empty hotbar slot, or swaps a low obsidian stack for a larger one from the main inventory.
- **Waypoint Distance** (`WAYPOINT_DISTANCE`, TRAVEL): Shows distance to your waypoint in the current dimension.
- **Waypoint Height Diff** (`WAYPOINT_DY`, TRAVEL): Shows height difference to your waypoint in blocks.
- **Death Distance** (`DEATH_DISTANCE`, TRAVEL): Shows distance to your last recorded death point in the current dimension.
- **Waypoint Bearing** (`WAYPOINT_BEARING`, TRAVEL): Shows compass heading and degrees from you to your waypoint.
- **Death Bearing** (`DEATH_BEARING`, TRAVEL): Shows compass heading and degrees from you to your death point.
- **Average Speed** (`AVG_SPEED`, TRAVEL): Shows total distance divided by session time in m/s.
- **Region File** (`REGION_COORDS`, TRAVEL): Shows the region file coordinates (r.X.Z) for your position. Respects Hide Coordinates.

The 21 new modules in the latest update:

- **Crystal Aura** (`CRYSTAL_AURA`, AUTO): Attacks End Crystals near non-friend players when the hit is strong for them and safe for you (self-damage stays under the cap and cannot kill you). With an End Crystal in the main hand or offhand it also places one on obsidian or bedrock next to a target. Needs line of sight to the crystal, aims and swings with silent packets and waits the crystal delay (2 ticks Strict, 1 tick Relaxed).
- **Surround** (`SURROUND`, AUTO): Stand still and it fills the four sides around your feet with obsidian (pulling obsidian into the hotbar if needed). It turns off when you jump or leave the hole, and gives back your hotbar slot. Places only against solid neighbour block faces with a silent rotation, hand swing and 1 placement per tick in Strict mode.
- **Auto XP** (`AUTO_XP`, AUTO): Throws XP Bottles while worn armor is under 95% after one piece drops under 85%. It throws every 4 ticks with a silent look-down packet and gives back the hotbar slot when done.
- **Criticals** (`CRITICALS`, AUTO): Packet mini-hop instead of a jump: Strict `0.0625 -> 0.04 -> 0.0` Y offsets, Relaxed `0.0625 -> 0.0`. On 26.3+ the offsets run across three ticks through the normal movement packet (one position packet per tick). Skips water, ladders, vines, scaffolding, cobwebs, sneaking, elytra and fast movement.
- **Auto Armor** (`AUTO_ARMOR`, AUTO): Moves the best armor piece from the main inventory into an empty armor slot (netherite, diamond, iron, chainmail/turtle helmet, golden, leather). It keeps an equipped elytra and does one swap per tick.
- **Auto Tool** (`AUTO_TOOL`, AUTO): While the attack key is held, selects the hotbar tool with the highest break speed for the targeted block, and restores your old slot when you let go.
- **Auto Reconnect** (`AUTO_RECONNECT`, AUTO): On the disconnect screen, counts down the Reconnect Delay and joins the last server again. The countdown text is drawn on the screen.
- **No Fall** (`NO_FALL`, TRAVEL): Strict: never spoofs the ground in mid-air; when `fallDistance > 2` and the ground is within about 6 blocks it places a water bucket (Use Item, straight down at the ground block) or a cobweb at the feet cell from the hotbar. Relaxed: ground-sync while falling more than 2.5 blocks.
- **Anti Knockback** (`ANTI_KB`, TRAVEL): Keeps Velocity % of the horizontal server velocity and 100% of the vertical part (15% horizontal in Strict, 0% = packet dropped in Relaxed).
- **Jesus / Water Walk** (`JESUS`, TRAVEL): Lets you walk on water: keeps you at the surface with forward speed. Jump rises; Sneak still sinks and swims normally.
- **Step** (`STEP`, TRAVEL): Raises step height to 1.0 block while on (vanilla 0.6), so you walk up full blocks.
- **Scaffold** (`SCAFFOLD`, TRAVEL): While you walk it bridges ahead (the next cell in the direction of travel, placed while you are still on the ground); in the air it places a hotbar block under your feet (obsidian, ender chest, netherrack first, then any block), then gives back your hotbar slot. Places only against solid neighbour block faces with a silent rotation and hand swing, at most 1 block per tick in Strict mode.
- **Flight** (`FLIGHT`, TRAVEL): Creative-style flight at the Flight Speed setting (`flightSpeed`, default 1.0): WASD and yaw, Jump up, Sneak down, hover otherwise.
- **Elytra Fly** (`ELYTRA_FLY`, TRAVEL): Elytra flight along the look direction without fireworks at the Elytra Speed setting (`elytraSpeed`, 0.8 to 2.5 b/t). Strict: gravity stays on, horizontal cap 1.4 b/t, glide sink -0.017 b/t when hovering, `START_FALL_FLYING` re-sync once per second. Relaxed: zero-gravity flight at 1.8 b/t (up to 2.5).
- **New Chunks** (`NEW_CHUNKS`, WORLD): Marks chunks whose packet has no block entities (a sign of freshly generated terrain) and draws them as a faint teal overlay within 80 blocks.
- **Hole ESP** (`HOLE_ESP`, WORLD): Scans a 13x13 area around you for 1x2 holes with an obsidian, ancient debris, crying obsidian or bedrock floor and four solid sides, and marks each one (green = bedrock only, gold = obsidian only, red = mixed).
- **Tracers** (`TRACERS`, VISUAL): Draws a line from the screen center to every player within 128 blocks (green for friends, red for others). Players behind you get an edge marker.
- **Breadcrumbs** (`BREADCRUMBS`, VISUAL): Draws a trail of your last 400 positions (one point every 4 ticks) as an orange line in the world view.
- **Shulker Peek** (`SHULKER_PEEK`, VISUAL): While you hover a Shulker Box in an open container, draws a 27-slot preview grid of the box's contents next to the inventory.
- **Freecam** (`FREECAM`, VISUAL): Detaches your movement from your body: you fly through blocks with no gravity and your body stays put (movement packets are cancelled). Turning it off puts you back at your body.
- **No Render** (`NO_RENDER`, VISUAL): Hides the portal overlay, the nausea overlay, camera overlays and the hurt view bob, and drops explosion, weather and thick smoke particles.

## Anarchy fixes (current build)

- `PLAYER_AURA` and `MOB_AURA` use the real attack reach from the game (`entityInteractionRange`) and skip targets without line of sight. `MOB_AURA` still leaves endermen and piglins alone.
- `PLAYER_WEAPON` and `AUTO_WEAPON` pick the best sword, axe or mace in the hotbar (netherite sword, diamond sword, netherite axe, ...), not the first one.
- All 7 refill modules fill an empty hotbar slot first, then swap the smallest matching hotbar stack with a larger stack from the main inventory. A full hotbar without the item is left alone.
- `AUTO_EAT` picks safe food by saturation order (golden carrot, cooked beef, cooked porkchop, rabbit stew, cooked mutton, ...), skips chorus fruit, pufferfish, spider eye, poisonous potato, rotten flesh, raw chicken and suspicious stew, and pulls food from the main inventory into the held slot when the hotbar has none. Golden apples are left for `AUTO_GAPPLE`.
- `AUTO_GAPPLE` uses an enchanted golden apple before a normal golden apple. If no golden apple is left and `AUTO_EAT` is on, it eats normal food instead.
- `AUTO_TOTEM` does nothing in creative or spectator mode. Only one inventory swap runs per tick across `AUTO_TOTEM`, `HOTBAR_TOTEM`, `HOTBAR_REFILL`, the refill modules, `AUTO_EAT`, `AUTO_XP`, `SURROUND`, `AUTO_ARMOR` and `SCAFFOLD`.
- `CRYSTAL_AURA` checks the estimated explosion damage for you and for non-friend players before it attacks or places a crystal; a hit that could kill you is skipped. Friends are never targeted.
- `AUTO_XP`, `SURROUND`, `SCAFFOLD` and `FREECAM` restore what they changed (hotbar slot, view pitch, step height, no-clip) when they turn off.
- `NO_FALL`, `ANTI_KB`, `FREECAM`, `SHULKER_PEEK`, `NO_RENDER` and `NEW_CHUNKS` use small client-side mixins. If a mixin does not match on a version, the module does nothing there; test on your version first.
- Live check in Minecraft 26.4.1: refill on a full hotbar, Auto Eat (cooked beef over bread and chorus fruit), Auto Gapple (enchanted first), Auto Totem, and Mob Aura (reach, line of sight, weapon pick) all worked as described. `PLAYER_AURA` and `PLAYER_WEAPON` were then tested with a second player on a local 26.4.1 dedicated server: the hit landed, a friend in reach was skipped, and the attacks stopped when knockback pushed the target past the reach. `CRYSTAL_AURA` was watched placing a crystal on obsidian and hitting with it. Details and screenshots are in README.md.
- Live check for the latest update (26.4.1): COORDS stays off on a fresh config; F9 turns it on and off (HUD shows `XYZ 9 -60 -19`); binding `PLAYER_GLOW` to `K` from the menu worked (`keybind: PLAYER_GLOW = K`, `bind.PLAYER_GLOW=75`), and `K` in game logged `PLAYER_GLOW enabled` and `PLAYER_GLOW disabled`; the trigger cycled through Shift + Left-Click, Hover key (K) and Middle-Click; the Coords key row captured `F10` and F10 toggled COORDS; Reconnect delay went 5 s -> 6 s -> 5 s; `FREECAM` on/off logged `freecam: on at 8 -60 -9` / `freecam: off at 8 -60 -9`. See README.md for the full list.

## Anti-cheat bypass update (batch 3)

- `SETTINGS` has three new rows: **Anti-Cheat Mode** (`Strict (2b2t/Grim)` = `acMode=0`, `Relaxed (6b6t/Vanilla)` = `acMode=1`), **Elytra Speed** (`elytraSpeed`, 0.8 to 2.5 b/t in steps of 0.05, default 1.35 Strict / 1.8 Relaxed) and **Velocity %** (`velocityPercent`, 0 to 100 in steps of 5, default 15 Strict / 0 Relaxed). Crystal Aura tick delay is saved as `crystalDelay` (2 Strict / 1 Relaxed). Cycling the mode follows the matching defaults and saves the file.
- Silent server-side aim by `PLAYER_AURA`, `CRYSTAL_AURA`, `SURROUND`, `SCAFFOLD` and `AUTO_XP`: in Strict mode on 26.x the aim rotation rides in the regular movement packet of the next tick and the action goes out at the start of the tick after that, right before that tick's movement packet (no extra rotation packet, no repeated look). Relaxed mode and 1.21.11 send `ServerboundMovePlayerPacket.Rot` / `PlayerMoveC2SPacket.LookAndOnGround` before and after the action. The visible camera does not move.
- `SURROUND`, `SCAFFOLD` and `CRYSTAL_AURA` place only against solid neighbour block faces, send a hand swing packet and are capped at 1 placement per tick in Strict mode (2 in Relaxed mode).
- `CRITICALS` uses the packet mini-hop above; on 26.3, 26.4 and 26.4.1 the vanilla server kicks on a second position packet in one tick (`Invalid move player packet received`), so `CriticalsSendMixin` carries the hop offsets through the normal movement packet on three ticks and `PLAYER_AURA` / `MOB_AURA` wait for that hop before the hit.
- `ANTI_KB` calls `Core.scaleKnockback` from `AntiKnockbackMixin`: vertical velocity always stays at 100%, horizontal velocity is multiplied by Velocity % (at 0% the packet is dropped).
- Live check in 26.4.1 (final build): Anti-Cheat Mode switched Strict -> Relaxed -> Strict with the log lines `anti-cheat mode: Relaxed (6b6t/Vanilla) (elytra 1.8 b/t, velocity 0%, crystal delay 1t)` and `anti-cheat mode: Strict (2b2t/Grim) (elytra 1.35 b/t, velocity 15%, crystal delay 2t)`; Elytra Speed went 1.35 -> 1.4 -> 1.45 -> 1.4 -> 1.35; Velocity % went 15 -> 20 -> 15; a NoAI husk was killed with `MOB_AURA` + `CRITICALS` in Strict mode (hits of 2.82 = 1.5 x 1.88 without criticals), no kick and no new log errors; the disconnect screen showed no `[QuantzMod]` error. See README.md for details and what was not tested live.

## Movement and utility update (batch 4)

New modules (14):

- **XRay** (`XRAY`, VISUAL): Hides every block that is not an ore, raw ore block, ancient debris, storage container (chest, barrel, hopper, shulker box), spawner or vault. Block meshes are reloaded when you toggle it. Client-side only; servers can still see what you mine.
- **Name Tags** (`NAMETAGS`, VISUAL): Draws every player's name and distance above their head up to 128 blocks (green for friends).
- **Trajectories** (`TRAJECTORIES`, VISUAL): Draws the predicted path of the held bow, crossbow, trident, ender pearl, egg, snowball, potion, XP bottle or wind charge until it hits a block.
- **Hitboxes** (`HITBOXES`, VISUAL): Draws the bounding box of players (red, green for friends) and hostile mobs (gold) within 32 blocks.
- **Packet Fly** (`PACKET_FLY`, TRAVEL): Flies without an elytra and through blocks (no clip) at a small step per tick: Strict 0.25 b/t, Relaxed 0.45 b/t. WASD or arrow keys along the camera yaw, Space up, Shift down. Turn off restores block collision.
- **Auto Firework** (`AUTO_FIREWORK`, TRAVEL): While gliding normally (Elytra Fly off), uses a firework rocket from the hotbar when the glide gets slow (horizontal speed under 0.85 b/t or sinking faster than -0.35 b/t), then returns to the old hotbar slot.
- **Path Finder (!goto)** (`NAVIGATOR`, TRAVEL): Baritone-style walker. Chat commands (the line is not sent to the server): `!goto <x> <z>`, `!goto <x> <y> <z>`, `!goto` (saved waypoint), `!stop`. A* search over walkable cells in a 48-block window (eight directions, jumps up one block, drops up to three, avoids water, lava, fire, cactus, cobwebs and powder snow), turns the camera yaw toward the next cell, holds Forward, Jump and Sprint, replans when stuck, and turns itself off with a chat message at the target. `#goto` and `#stop` work too.
- **Auto Trap** (`AUTO_TRAP`, AUTO): Boxes the nearest non-friend player in with blocks on the feet sides, head sides and top cell. Uses obsidian, crying obsidian, ancient debris or bedrock from the hotbar and puts the old slot back.
- **Self Trap** (`SELF_TRAP`, AUTO): Closes the four head-level sides and the cell above your head with the same blocks and restores the hotbar slot.
- **Hole Filler** (`HOLE_FILLER`, AUTO): Finds empty 1x2 holes with an obsidian, crying obsidian, ancient debris or bedrock floor and four such walls within 5 blocks and fills one every 8 ticks.
- **Fast Place** (`FAST_PLACE`, AUTO): Clears the vanilla right-click use delay every tick, so blocks and items can be used every tick.
- **Chest Stealer** (`CHEST_STEALER`, AUTO): Shift-clicks items from an open container (chest, shulker box, barrel, ...) into your inventory, one slot every 2 ticks, and stops when the inventory has no free slot or stack room. Leaves your own inventory screen alone.
- **Trigger Bot** (`TRIGGER_BOT`, AUTO): Attacks the non-friend player or hostile mob under the crosshair (about 9 degrees around it) when the attack is charged, skipping endermen and piglins.
- **Ping Spoof** (`PING_SPOOF`, AUTO): Holds every keep-alive reply for the Ping Spoof Delay setting (`pingSpoofMs`, 0 to 5000 ms, step 250, default 750; 0 = off), so servers that measure ping from keep-alive replies show the larger ping. The reply is sent from the client tick when the delay is over.

Fixes and settings:

- `ELYTRA_FLY` works in both modes: it only moves a player who is gliding in the air, on the ground it does nothing; W/A/S/D or arrows move, Space up, Shift down, no key hovers, the camera pitch does not steer; Strict 1.4 b/t cap, Relaxed `elytraSpeed` (1.8 default up to 2.5).
- `SETTINGS` has a new **Ping spoof delay** row (0 to 5000 ms, step 250) and the layout fits the extra row on small windows.
- New mixins on all 7 versions: `XRayBlockStateMixin`, `XRayFaceMixin`, `PingSpoofMixin`, `MinecraftAccessor`, `ElytraPhysicsMixin`.
- Checked so far: core logic test harness in plain Java (73 checks: Elytra Fly ground/air/hover/WASD/arrows/Space/Shift/pitch/Strict/Relaxed, Packet Fly, Ping Spoof queue and delay, XRay list and reload, Trigger Bot, Auto Firework, path finder commands, A* path with wall step-over and partial path) and `./gradlew build` for all 7 versions. Not yet tested in a running game for this batch.

## Anarchy modules (batch 5)

Elytra Fly now also works on the ground: on the ground it hovers in place, Space lifts off, W/A/S/D or the arrow keys move, Shift goes down. The `ElytraPhysicsMixin` skips both the glide branch (`travelFallFlying` / 1.21.11 `travelGliding`) and the normal air branch (`travelInAir` / 1.21.11 `travelMidAir`) while the module steers, so the same keys work with or without the elytra open.

New modules (13), picked from the common anarchy client sets (Nuker, Auto City, Burrow, Blocker, Auto Web, Bed Aura, No Slow, Fast Break, Anti Trap, Liquid Filler, Auto Bow Release, Anti Void, Chest Aura):

- **Nuker** (`NUKER`, AUTO): mines every breakable block in a 5 block cube around you, nearest first, through the normal vanilla destroy loop (held tool and block hardness decide the time). Skips the two body cells, fluids, bedrock, barriers, command blocks, portals and other unbreakable blocks. Turns the destroy loop off when the module is off.
- **Auto City** (`AUTO_CITY`, AUTO): mines the feet-level and head-level blocks (4 sides each) around the nearest non-friend player within 6 blocks, to dig them out of their hole. Same unbreakable filter.
- **Fast Break** (`FAST_BREAK`, AUTO): while the attack key is held, keeps the destroy loop on the block under the crosshair every tick (no start delay between blocks).
- **Anti Trap** (`ANTI_TRAP`, AUTO): when boxed in (block above the head and at least two head-level sides solid, or three head-level sides), mines the block above the head first, then the head-level side blocks, to open an escape.
- **Burrow** (`BURROW`, AUTO): while standing on the ground in an air feet cell, places obsidian (or crying obsidian, ender chest, netherrack from the hotbar) into your own feet cell against the floor below, and restores the hotbar slot.
- **Blocker** (`BLOCKER`, AUTO): places obsidian (same list) in the feet cell, then the head cell, of the nearest non-friend player in block reach, to block movement and crystal or anchor placement.
- **Auto Web** (`AUTO_WEB`, AUTO): places a cobweb from the hotbar into the feet cell of the nearest non-friend player in block reach when that cell is air.
- **Bed Aura** (`BED_AURA`, AUTO): in the Nether and the End only (where beds explode): places a bed from the hotbar in a free cell beside the nearest non-friend player within 5 blocks, then uses the bed on the next tick to detonate it. Waits 25 ticks before the next bed.
- **Liquid Filler** (`LIQUID_FILLER`, AUTO): places a solid block from the hotbar (fill blocks first, then any hotbar block item) into water or lava cells within 3 blocks, one every 5 ticks.
- **Auto Bow Release** (`AUTO_BOW_RELEASE`, TRAVEL): releases a bow after 20 ticks of drawing, or a charged crossbow after 25 ticks, so the arrow or bolt goes at full charge.
- **No Slow** (`NO_SLOW`, TRAVEL): while eating, drinking, blocking with a shield or drawing a bow, movement input is not slowed (`NoSlowMixin` on `LocalPlayer.itemUseSpeedMultiplier` 26.x / `ClientPlayerEntity.getActiveItemSpeedMultiplier` 1.21.11).
- **Anti Void** (`ANTI_VOID`, TRAVEL): remembers your last on-ground position and teleports you back there when you fall under y = -62 (once every 20 ticks, with an action bar message).
- **Chest Aura** (`CHEST_AURA`, AUTO): uses the nearest chest, trapped chest, ender chest, barrel or shulker box in block reach to open it (one try every 10 ticks); pair it with Chest Stealer.

New hooks on all 7 versions: `Game.breakBlock` (one step of the vanilla destroy loop + hand swing), `Game.stopBreaking`, `Game.useTicks`, `Game.releaseUse`. New mixin: `NoSlowMixin`; `ElytraPhysicsMixin` extended. Mixin targets and field names were checked with `javap` on every version. Checked so far: core harness (99 checks, now including on-ground Elytra Fly, Auto City, Nuker, Fast Break, Anti Trap, Burrow, Blocker, Auto Web, Bed Aura, Liquid Filler, Auto Bow Release, Chest Aura, Anti Void) and `./gradlew build` for all 7 versions. Not yet tested in a running game.
