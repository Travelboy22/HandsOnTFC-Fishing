# Hands-On TFC Fishing 1.0.0 (NeoForge 1.21.1)

First release. A fork of Hands-On Fishing 1.1.3 by Pocky (MIT), rebuilt for TerraFirmaCraft 4.2.16. Requires TFC and Diegesis 1.0.0-beta.23.

## New

- **TFC catch table.** What bites is read from `data/<any namespace>/tfc_catch/*.json`, the format shared with Firma Nets (method `rod`). The defaults are at `data/tfc/tfc_catch/<fish>.json`, the same files Firma Nets ships, so only one copy loads when both are installed.
  - One entry per TFC fish: the 16 freshwater fish, plus cod, tropical fish and pufferfish (weight 1).
  - Fields: `entity`, `result`, `weight`, `water` (`fresh`, `river`, `salt`), `climate_from`, temperature and groundwater bounds, `months`, `min_depth`/`max_depth`, `bait` (`none`, `small`, `large`), `methods`.
  - `climate_from` reads TFC's fauna through `ClimatePlacement`: yearly average temperature, then groundwater, or rainfall when the fauna sets `ignore_rivers`. Months are checked by hemisphere, and depth defaults to the fauna's `distance_below_sea_level`. Explicit fields override it.
  - Water type: salt is `tfc:salt_water`; river is `tfc:river_water` or the `tfc:river` biome; any other water is fresh.
- **TFC water.** The float rides every fluid in `#handson_tfc_fishing:fishing_water` (default: `#minecraft:water`, `#tfc:salt_water`, `tfc:river_water`). Before this, TFC salt water was not water to the mod and the float sank.
- **Landed fish are TFC food.** The result item is made fresh (`FoodCapability.setCreatedNow`). One item per `pounds_per_item` pounds, at least 1, at most `max_items_per_fish`.
- **Lively water stocks TFC fish.** Quiet open water near players gets a fish picked from the catch table for that spot (water type, depth, climate, season). Vanilla fish are never spawned.
- **TFC metal blanks.** `RodMaterial` is now Wooden, Copper, Bronze, Wrought Iron, Steel, Black Steel, Red Steel and Blue Steel. A blank is fitted with one sheet (`#c:sheets/<metal>`; `#handson_tfc_fishing:sheets/any_bronze` for Bronze), in the hands or with the recipe type `handson_tfc_fishing:blank`. Each material has its own stats, uses, enchantability and model.
- **TFC hooks.** TFC's `tfc:metal/fish_hook/<metal>` (9 metals) go on the rod as they are, drawn as `item/rod/hook/tfc_<metal>`. The strike window widens with the metal (22 to 40 ticks for copper, up to 32 to 50 for red and blue steel).
- **New items:** Bronze, Wrought Iron and Steel Reels (sheet, twig, string); Bronze and Wrought Iron Spoons (sheet over a hook from `#handson_tfc_fishing:spoon_hooks`). Copper reel and spoon are now made from a copper sheet.
- **Bait tiers.** `#handson_tfc_fishing:baits` = `#tfc:small_fishing_bait` + `#tfc:large_fishing_bait`. Large bait counts only on hooks in `#handson_tfc_fishing:holds_large_bait` (wrought iron and better, config `large_bait_needs_strong_hook`), and multiplies the weight of `#handson_tfc_fishing:predators` by `large_bait_predator_multiplier` while halving the rest. A spoon counts as small bait and only rolls predators.
- **Retiring TFC rods** (common config `retire_tfc_rods`, default false, or `Config.setRetireTfcRods` from a KubeJS startup script): `RecipeManagerMixin` drops `tfc:crafting/metal/fishing_rod/*`. The rods are hidden from creative tabs and JEI, loot gives a hands-on rod (global loot modifier), and a carried TFC rod becomes a hands-on rod of its metal with its hook and `tfc:bait`. TFC's heating recipes stay.
- **Events for scripts.** `dev.travelboy.handson_tfc_fishing.api.FishBiteEvent` (cancellable; read bait, entry, item and fish; `setCatch`) and `FishLandedEvent` (the landed item list and the weight). Both are NeoForge events, usable from KubeJS with `NativeEvents.onEvent`.
- **Journal.** The book's own kinds and the level gates are TFC's 19 fish. Each fish page shows its water, temperature band, season and depth (lang keys `journal.handson_tfc_fishing.place.<namespace>.<path>`). TFC ocean biomes (`#tfc:is_ocean`) count as sea.
- **Fish weights** for TFC's fish in `data/tfc/handson_tfc_fishing/fish/food/*.json`.
- **Fish tags** `#handson_tfc_fishing:lively`, `schools`, `predators` and `bottom_feeders` list TFC's fish entities. `#handson_tfc_fishing:fishes` replaces `#minecraft:fishes` for weighing and landing, since TFC's raw fish are not in it.
- Own creative tab, Hands-On TFC Fishing.

## Changed from Hands-On Fishing

- The catch no longer rolls `minecraft:gameplay/fishing`: no vanilla fish, junk or treasure.
- `trophy_weights` now defaults to false, so TFC fish stack. The weight still shows, counts in the journal and sets the item count.
- Recipes use TFC materials: twigs, planks, wool yarn, glue, logs and metal sheets.
- The journal's icons are TFC items.

## Removed

- Compatibility with Aquaculture 2, Tide 2, Starcatcher, Lava Fishing, Crabber's Delight, Lili's Lucky Lures and Nether Depths Upgrade, their mixins, models and textures, and the game tests built on them.
- Iron, gold and diamond blanks; the Iron and Gold Hooks; the Iron, Golden and Prismarine Reels; the Iron and Golden Spoons; fillets; lava fishing.

## Tested

In a TFC 4.2.16 dev client:
- TFC lake trout and largemouth bass in a temperate lake;
- TFC cod in salt water, with the float riding the surface;
- a 12.7 lb cod gave 2 raw cod with a fresh creation date;
- no vanilla fish spawned;
- `retire_tfc_rods` rebuilt a bismuth bronze rod with its hook and bait and removed the rod recipes;
- both events worked from a KubeJS 2101.7.2 script.
