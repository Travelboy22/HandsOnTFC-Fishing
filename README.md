# Hands-On TFC Fishing

Hands-on fishing for TerraFirmaCraft. Build your rod by hand, cast a float onto TFC's lakes, rivers and seas, and real TFC fish swim up to your bait. Which fish bite follows TFC's own climate, water and season rules. A landed fish is a fresh TFC food item, and heavier fish give more of it.

Based on Hands-On Fishing and Diegesis by Pocky (MIT). Made by Travelboy22.

## What it does

- **Your rod, built by hand.** Hold the rod blank and press sneak + right click. The rod comes out in front of you, and you drag a reel, a line, a float, a hook and bait onto it. The strip on the right shows what each part changes.
- **TFC's fish, where TFC puts them.** The 16 freshwater fish (bluegill, crappie, spotted gudgeon, tilapia, both basses, rainbow and lake trout, salmon, northern pike, burbot, arctic char, muksun, peacock bass, pacu, red piranha) and the sea's cod, tropical fish and pufferfish. Each bites only in its own water type, temperature and rainfall band, from TFC's fauna data. Freshwater fish keep TFC's May to October season; out of season they still bite, but rarely.
- **TFC's water.** The float rides TFC's salt water and river water as well as fresh water.
- **No minigame.** The float dips, you strike, and you reel against the fish's runs while the rod bends. Let go when the line locks, then pull again. Your free hand takes the fish off the hook.
- **Fresh TFC food.** A landed fish is TFC's own raw fish (`tfc:food/<fish>`), made fresh, so it decays, cooks, salts and brines like any TFC fish. One raw fish for every 5 pounds (configurable), at least one.
- **Fish in the water.** Fish school, rise to gulp air and leap. Quiet open water near players gets a school or a loner of a fish that lives there, by the same climate and season rules, so the fish you see are the fish you catch. No vanilla fish are ever spawned.
- **The Angler's Journal.** Every TFC fish, where and when it lives (water, temperature, season), your best weight and stars, and what the next angler level asks for.
- **TFC's rods keep working.** TFC's own rods are untouched by default. A pack can retire them (see the config).

## Getting started

1. Craft a **rod blank** from three twigs in a column, or in a fishing rod's shape with string.
2. Craft a **wooden reel** (2 planks, a twig, string), a **cork float** (a log and string, 4 floats) and a **bone hook** (bone and flint, 2 hooks). Wool yarn is the line.
3. Hold the blank and press **sneak + right click**. Drag the reel, line, float, hook and bait onto it.
4. Bait: any **small bait** from TFC's `#tfc:small_fishing_bait` (seeds, shellfish, and worms from mods that add them).
5. Right click to cast onto open water. Strike when the float goes under, then hold right click to reel.

## Parts

| Part | Items | Made from |
|---|---|---|
| Rod blank | Wooden, then Copper, Bronze, Wrought Iron, Steel, Black Steel, Red Steel, Blue Steel | Three twigs. A TFC metal sheet carried to the blank (or at a crafting table) fits that metal. Any of the three bronzes makes a Bronze blank. |
| Reel | Wooden, Copper, Bronze, Wrought Iron, Steel | Wood: 2 planks, a twig, string. Metal: the metal's sheet, a twig, string. |
| Line | Wool yarn (plain), Silk, Braided, Glow | Silk: a cobweb and a twig. Braided: 4 string, glue, a twig. Glow: string with a glow ink sac. |
| Float | Quill, Cork, Glow, Duck, Toadstool, Puffer | Feathers, logs, glow ink, yellow dye, a red mushroom, a pufferfish, with string or a twig. |
| Hook | Bone Hook, and TFC's own forged fish hooks in all 9 metals | Bone and flint. TFC's hooks come from TFC's anvil. Better metal gives a longer strike window. |
| Bait | TFC small bait (`#tfc:small_fishing_bait`), TFC large bait (`#tfc:large_fishing_bait`, raw fish) | Large bait needs a wrought iron hook or better, as in TFC, and draws the big predators. |
| Spoon | Copper, Bronze, Wrought Iron | The metal's sheet over any hook. No bait needed: only predators take it while you reel. |
| Angler's Journal | | A book and string. |

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.253 or newer |
| TerraFirmaCraft | 4.2.16 or newer (required) |
| Diegesis | 1.0.0-beta.23 or newer (required), by Pocky |

Install on both the client and the server.

## For modpack makers

### Config

`serverconfig/handson_tfc_fishing-server.toml` (per world):

| Option | Default | What it does |
|---|---|---|
| `trophy_weights` | false | Keep each landed fish's weight and stars on the item. Off keeps TFC fish plain, so they stack. |
| `hints` | true | One-time action bar hints for new anglers. |
| `lose_fish` | true | A hooked fish can get away (cranking against a locked line, or a long slack line). |
| `fish_life` | true | Fish schools, gulps, leaps and hunts, and quiet water near players gets fish. |
| `tfc.off_season_multiplier` | 0.25 (0 to 1) | Out of a fish's TFC season it bites at this share of its usual chance. 0 matches TFC's spawning exactly. |
| `tfc.pounds_per_item` | 5.0 (0.1 to 1000) | One raw fish per this many pounds, at least one. |
| `tfc.max_items_per_fish` | 8 (1 to 64) | The most raw fish one landed fish gives. |
| `tfc.large_bait_needs_strong_hook` | true | Large bait works only on hooks in `#handson_tfc_fishing:holds_large_bait`; elsewhere it counts as small bait. |
| `tfc.large_bait_predator_multiplier` | 4.0 (1 to 100) | With large bait, predators come this many times as often and other fish half as often. |

`config/handson_tfc_fishing-common.toml` (read at game start):

| Option | Default | What it does |
|---|---|---|
| `retire_tfc_rods` | false | Retire TFC's own rods: their crafting recipes are left out, they leave creative tabs and JEI, loot gives a hands-on rod instead, and a TFC rod a player carries becomes a hands-on rod of that metal with its hook and bait. |

### The catch table

`data/<any namespace>/tfc_catch/<name>.json`, one file per fish. The format is shared with Firma Nets, and both mods read every namespace's `tfc_catch` folder. This mod's method name is `rod`. The default files are at `data/tfc/tfc_catch/` and are identical in both mods, so only one copy loads.

```json
{
  "entity": "tfc:salmon",
  "result": {"id": "tfc:food/salmon"},
  "weight": 10,
  "water": ["fresh", "river"],
  "climate_from": "tfc:salmon",
  "bait": "small"
}
```

| Field | Meaning |
|---|---|
| `entity` | The live fish that swims to the hook. |
| `result` | The item landed. Without it, the entity's loot table is rolled as a player kill. |
| `weight` | Relative chance. 0 removes the entry (override a default file with `{"weight": 0}`). |
| `water` | `fresh`, `river`, `salt`. Missing means all. |
| `climate_from` | A TFC fauna id. Its temperature, rainfall or groundwater, months and depth apply, through TFC's own climate checks. A pack's edits to TFC's fauna files carry over. |
| `min_temperature`, `max_temperature`, `min_groundwater`, `max_groundwater`, `months`, `min_depth`, `max_depth` | Override `climate_from`. Depth is the water under the float, in blocks. |
| `bait` | The least bait that draws it: `none`, `small` or `large`. A spoon counts as small bait. |
| `methods` | Which gear may catch it (`rod`, `set_net`, `cast_net`). Missing means all. |

### Fish weights

`data/<namespace>/handson_tfc_fishing/fish/<item path>.json` gives `min_weight` and `max_weight` in pounds for the item `<namespace>:<item path>`. The defaults are under `data/tfc/handson_tfc_fishing/fish/food/` and `data/minecraft/handson_tfc_fishing/fish/pufferfish.json`. A fish's weight sets its size, its fight and how many items it gives.

### Reels

`data/handson_tfc_fishing/tackle/<reel>.json`: `line_per_turn` and `drag` for each reel.

### Tags

| Tag | Use |
|---|---|
| `#handson_tfc_fishing:baits` (item) | What goes in the bait slot. Default: TFC's small and large bait tags. |
| `#handson_tfc_fishing:holds_large_bait` (item) | Hooks that take large bait. Default: TFC's wrought iron hook and better. |
| `#handson_tfc_fishing:predators` (item) | Fish a spoon catches and large bait draws more of. |
| `#handson_tfc_fishing:fishes` (item) | What counts as a fish when weighed and landed. Default: `#minecraft:fishes`, `#c:foods/raw_fish`, pufferfish. |
| `#handson_tfc_fishing:spoon_hooks` (item) | Hooks a spoon is crafted with. |
| `#handson_tfc_fishing:sheets/any_bronze` (item) | Sheets that fit a Bronze blank. |
| `#handson_tfc_fishing:lines`, `floats`, `reels` (item) | What goes on those slots. |
| `#handson_tfc_fishing:fish_feed` (item) | Thrown on water, it draws fish up. Default: seeds, bread, grain. |
| `#handson_tfc_fishing:lively`, `schools`, `predators`, `bottom_feeders` (entity type) | Which fish get the fish life, swim in schools, hunt, and feed at the bottom. |
| `#handson_tfc_fishing:fishing_water` (fluid) | What a float rides and fish are caught in. Default: `#minecraft:water`, TFC salt water and river water. |

### Recipes

All are normal JSON recipes in `data/handson_tfc_fishing/recipe/`. Blank upgrades use the recipe type `handson_tfc_fishing:blank` with a `material` (`copper`, `bronze`, `wrought_iron`, `steel`, `black_steel`, `red_steel`, `blue_steel`).

### KubeJS

No plugin is needed. The mod posts two NeoForge events that KubeJS server scripts can catch with `NativeEvents`:

```js
// Change or cancel what bites.
NativeEvents.onEvent('dev.travelboy.handson_tfc_fishing.api.FishBiteEvent', event => {
  // event.getAngler(), event.getLevel(), event.getBait() (NONE, SMALL, LARGE), event.getEntry(),
  // event.getCatchItem(), event.getFishEntity(); event.setCatch(item, entityType); event.setCanceled(true)
  if (event.getCatchItem().id == 'tfc:food/red_piranha' && event.getBait() == 'SMALL') event.setCanceled(true)
})

// Change what a landed fish gives.
NativeEvents.onEvent('dev.travelboy.handson_tfc_fishing.api.FishLandedEvent', event => {
  // event.getAngler(), event.getWeight() (pounds), event.getItems() (a changeable list)
  if (event.getWeight() > 30) event.getItems().add(Item.of('minecraft:bone_meal'))
})
```

A startup script can force the rod retirement either way, whatever the config says:

```js
Java.loadClass('dev.travelboy.handson_tfc_fishing.Config').setRetireTfcRods(true)
```

### Commands

- `/angler xp add|set <players> <amount>`, `/angler level set <players> <level>`, `/angler query <player>`, `/angler reset <players>`
- `/angler life gulp|feed|leap|hunt`: make nearby fish do it now.

## Compatibility

- TerraFirmaCraft 4.2.16: TFC's fish entities, foods, fluids, climate, calendar, hooks, bait tags and sheets are used directly.
- Creepy Crawlies port: its worms and bees are in `#tfc:small_fishing_bait`, so they work as bait with no extra setup.
- Firma Nets: shares the catch table format and the default files.
- TFC's lobster trap, TerraFirmaThings' net and TFC's own rods are left alone.

## Building from source

```
./gradlew build
```

The jar is in `build/libs/`. Java 21 is fetched by Gradle when needed. `./gradlew runClient` starts a dev client with TFC, Patchouli, KubeJS and Rhino.

## Branches

- `1.21.1`: NeoForge 1.21.1 (this branch). There is no 1.20.1 version: TFC 3 on 1.20.1 has a different fish list and code.

## License and credits

MIT. Hands-On TFC Fishing is by Travelboy22. It is a fork of Hands-On Fishing by Pocky and is built on Pocky's Diegesis library, both MIT; their copyright notice is kept in `LICENSE`. TerraFirmaCraft is by the TFC team.
