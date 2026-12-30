# QuantzMod modules

Total: **171 modules** (112 from the base project + 59 new in v2.0.0). Every module has working logic; there are no placeholder entries.

New in v2.0.0 is marked with **NEW**. Hover a card in the menu to see its current ON/OFF state, or use the search box.

## Module list

### VISUAL (9)

- `PLAYER_GLOW` — Player Highlighter
- `FRIEND_GLOW` — Friend Highlighter
- `HOSTILE_GLOW` — Hostile Highlighter
- `PASSIVE_GLOW` — Animal Highlighter
- `ITEM_GLOW` — Item Highlighter
- `FULLBRIGHT` — Fullbright
- `ZOOM` — Zoom (hold C)
- `WATERMARK` — Watermark
- `MODULE_LIST` — Module List

### HUD (25)

- `COORDS` — Coordinates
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

### WORLD (38)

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
- `CAMPFIRE_FINDER` — Campfires **NEW**: Finds campfires and soul campfires in loaded chunks.
- `TRIAL_SPAWNER_FINDER` — Trial Spawners **NEW**: Finds trial spawners in loaded chunks.
- `BANNER_FINDER` — Banners **NEW**: Finds banners in loaded chunks, which often mark bases and stash rooms.
- `SKULL_FINDER` — Skulls & Heads **NEW**: Finds player heads and skulls in loaded chunks.
- `BED_FINDER` — Beds **NEW**: Finds beds in loaded chunks.
- `BELL_FINDER` — Bells **NEW**: Finds bells in loaded chunks.
- `COMPARATOR_FINDER` — Comparators **NEW**: Finds comparators in loaded chunks.
- `DAYLIGHT_FINDER` — Daylight Detectors **NEW**: Finds daylight detectors in loaded chunks.
- `CHISELED_BOOKSHELF_FINDER` — Chiseled Bookshelves **NEW**: Finds chiseled bookshelves in loaded chunks.
- `POT_FINDER` — Decorated Pots **NEW**: Finds decorated pots in loaded chunks.
- `KITCHEN_FINDER` — Smokers & Blast Furnaces **NEW**: Finds smokers and blast furnaces in loaded chunks.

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

### AUTO (29)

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
- `PLAYER_AURA` — Player Aura **NEW**: Attacks the nearest non-friend player in 3.5-block reach when the attack is ready. Friends are skipped.
- `PLAYER_WEAPON` — Player Aura: Pick Weapon **NEW**: While Player Aura is on, selects the first sword or axe in the hotbar before attacking.
- `AUTO_REFILL_ROCKETS` — Refill: Firework Rockets **NEW**: If no firework rockets are in the hotbar, moves a stack from the main inventory into an empty hotbar slot.
- `AUTO_REFILL_PEARLS` — Refill: Ender Pearls **NEW**: Keeps ender pearls in the hotbar; only fills empty hotbar slots.
- `AUTO_REFILL_GAPS` — Refill: Golden Apples **NEW**: Keeps golden or enchanted golden apples in the hotbar; only fills empty hotbar slots.
- `AUTO_REFILL_FOOD` — Refill: Food **NEW**: Keeps any food item in the hotbar; only fills empty hotbar slots.
- `AUTO_REFILL_XP` — Refill: XP Bottles **NEW**: Keeps XP bottles in the hotbar; only fills empty hotbar slots.
- `AUTO_REFILL_ECHEST` — Refill: Ender Chests **NEW**: Keeps ender chests in the hotbar; only fills empty hotbar slots.
- `AUTO_REFILL_OBSIDIAN` — Refill: Obsidian **NEW**: Keeps obsidian in the hotbar; only fills empty hotbar slots.

### TRAVEL (14)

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

## New module details (v2.0.0)

All 59 new modules and what they do:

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
- **Player Aura** (`PLAYER_AURA`, AUTO): Attacks the nearest non-friend player in 3.5-block reach when the attack is ready. Friends are skipped.
- **Player Aura: Pick Weapon** (`PLAYER_WEAPON`, AUTO): While Player Aura is on, selects the first sword or axe in the hotbar before attacking.
- **Refill: Firework Rockets** (`AUTO_REFILL_ROCKETS`, AUTO): If no firework rockets are in the hotbar, moves a stack from the main inventory into an empty hotbar slot.
- **Refill: Ender Pearls** (`AUTO_REFILL_PEARLS`, AUTO): Keeps ender pearls in the hotbar; only fills empty hotbar slots.
- **Refill: Golden Apples** (`AUTO_REFILL_GAPS`, AUTO): Keeps golden or enchanted golden apples in the hotbar; only fills empty hotbar slots.
- **Refill: Food** (`AUTO_REFILL_FOOD`, AUTO): Keeps any food item in the hotbar; only fills empty hotbar slots.
- **Refill: XP Bottles** (`AUTO_REFILL_XP`, AUTO): Keeps XP bottles in the hotbar; only fills empty hotbar slots.
- **Refill: Ender Chests** (`AUTO_REFILL_ECHEST`, AUTO): Keeps ender chests in the hotbar; only fills empty hotbar slots.
- **Refill: Obsidian** (`AUTO_REFILL_OBSIDIAN`, AUTO): Keeps obsidian in the hotbar; only fills empty hotbar slots.
- **Waypoint Distance** (`WAYPOINT_DISTANCE`, TRAVEL): Shows distance to your waypoint in the current dimension.
- **Waypoint Height Diff** (`WAYPOINT_DY`, TRAVEL): Shows height difference to your waypoint in blocks.
- **Death Distance** (`DEATH_DISTANCE`, TRAVEL): Shows distance to your last recorded death point in the current dimension.
- **Waypoint Bearing** (`WAYPOINT_BEARING`, TRAVEL): Shows compass heading and degrees from you to your waypoint.
- **Death Bearing** (`DEATH_BEARING`, TRAVEL): Shows compass heading and degrees from you to your death point.
- **Average Speed** (`AVG_SPEED`, TRAVEL): Shows total distance divided by session time in m/s.
- **Region File** (`REGION_COORDS`, TRAVEL): Shows the region file coordinates (r.X.Z) for your position. Respects Hide Coordinates.
