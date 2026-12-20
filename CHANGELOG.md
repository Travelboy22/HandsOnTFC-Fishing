# Hands-On TFC Fishing 1.3.2 (NeoForge 1.21.1)

Built on the newest Diegesis. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.28.

## Changed

- **Now needs Diegesis 1.0.0-beta.28 or newer** (was beta.23), the newest NeoForge 1.21.1 release of Pocky's library and the one Hands-On TerraFirmaCraft also needs. The pole's rigging screen and the tackle basket work as before.

# Hands-On TFC Fishing 1.3.1 (NeoForge 1.21.1)

Working links in the mod list. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Fixed

- **The website and issue links in the game's mod list work again.** They pointed at an old repository name that no longer exists; they now open https://github.com/Travelboy22/HandsOnTFC-Fishing and its issues page.

# Hands-On TFC Fishing 1.3.0 (NeoForge 1.21.1)

Set your tackle basket down on the bank. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Added: the tackle basket on the ground

- **Sneak and right-click a block** with the tackle basket to set it down. A plain right-click still opens it in hand, as before.
- On the ground it is a small woven basket like its picture: a wicker body with a dark foot, a lid a little wider than the body, a latch at the front and the leather strap arching over the top. It faces you when set down.
- Right-click it on the ground to open its nine places. It takes only hooks, bait, lines and floats, as in hand (hoppers too).
- Break it to pick it up again with everything still inside. It also keeps its contents if a piston or an explosion breaks it, and in creative a basket that holds something still drops.

# Hands-On TFC Fishing 1.2.2 (NeoForge 1.21.1)

The hook's place lines up when you put one back on. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Fixed

- **The see-through hook and its click spot now sit where the hook will hang.** With a hook taken off a pole that has a float, the ghost hook showing where a new one goes (and the spot you click to put it on) sat too high, because it was measured for a reel rod's short float. It now follows the point under the float where the pole actually hangs its hook.

# Hands-On TFC Fishing 1.2.1 (NeoForge 1.21.1)

A free slot you can see while rigging a pole. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Fixed

- **The free slot shows in the rigging screen.** When you shift right-click a pole, the strip of items at the bottom always keeps one empty slot to put a part down in (a float or hook you took off, say), but it was a faint dark square that disappeared against dark ground. Every free slot in the strip now has a light rim. You can also click a carried part onto another item in the strip to swap the two, as before.

# Hands-On TFC Fishing 1.2.0 (NeoForge 1.21.1)

A wicker tackle basket, as Roman anglers carried. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Added: Tackle Basket

- A small lidded wicker basket on a strap. Use it to open its nine places.
- It holds only fishing tackle: hooks (the bone hook and TFC's fish hooks), bait (`#handson_tfc_fishing:baits`), lines (`#handson_tfc_fishing:lines`) and floats (`#handson_tfc_fishing:floats`). A pack can let more in with `#handson_tfc_fishing:tackle_basket_holds`. A basket never goes in another basket.
- What is inside is listed on its tooltip and stays in the basket when it is dropped, stored or traded. A basket burnt as an item spills what it held.
- The basket stays put in your inventory while it is open, so it can't be lost mid-sort.
- TFC size Large, weight Medium.
- Recipe: 5 straw and 2 jute fibre (straw in a U, jute fibre up the middle for the strap).

# Hands-On TFC Fishing 1.1.2 (NeoForge 1.21.1)

The pole's parts can be clicked where they are drawn. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Fixed

- **Click spots line up with the parts** when you shift right-click a pole to rig it. The float, hook and bait used to be clickable well above where they hung, because the spots were measured for a reel rod's short line. They now follow where the pole actually draws its float and hook, so they stay on them as the line swings.
- The faint preview parts (the float and hook shown where a part would go) now appear at the end of the line too.
- The hook's click spot covers its eye and shank and the bait's covers the bend, so bait on the hook can be taken off without catching the hook instead.

# Hands-On TFC Fishing 1.1.1 (NeoForge 1.21.1)

Bait shows on the hook. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Fixed

- **Bait is drawn on the hook again**, on the hanging tackle in hand and on the hook in the water. Each bait has its own small look over the hook's bend:
  - seeds: a small yellow seed
  - shellfish: a pink lump of meat
  - salmon: an orange chunk; other raw fish (cod and the rest): a pale chunk
  - worms (Creepy Crawlies): a pink worm draped over the hook
  - bees (Creepy Crawlies): a yellow bee with a black band
  - any other bait in `#handson_tfc_fishing:baits`: a plain brown lump
- The models are `handson_tfc_fishing:item/rod/bait/<worm|bee|seed|shellfish|salmon|fish|lump>`, so a resource pack can redraw them.

# Hands-On TFC Fishing 1.1.0 (NeoForge 1.21.1)

Roman-era tackle, and fixes from a full test pass. Requires TerraFirmaCraft 4.2.16 and Diegesis 1.0.0-beta.23.

## Changed: Roman-era tackle

The mod now fishes the way Roman anglers did.
- **No reel, no ring guides.** Every rod is a pole with its line tied to the tip. The fight is lifting the pole and walking back, not cranking.
- **Poles get better by how they are made**, not by metal:
  - Fishing Pole: three twigs.
  - Bound Fishing Pole: carry jute fibre to it (`#handson_tfc_fishing:pole_binding`).
  - Seasoned Fishing Pole: carry ash, hickory, willow or chestnut lumber to it (`#handson_tfc_fishing:pole_wood`).
  - Each step works in the hands or with the recipe type `handson_tfc_fishing:blank` (`material`: `bound`, `seasoned`).
- **Line:** any `#c:strings` (TFC wool yarn), drawn in a flax colour.
- **Float:** one plain Cork Float, natural cork colours, not dyeable.
- **Hooks:** the bone hook and TFC's forged metal hooks, as before.
- **Retired TFC rods** (`retire_tfc_rods`) become a Bound pole (copper and bronze rods) or a Seasoned pole (iron and steel rods).

## Removed

- Items: the Wooden, Copper, Bronze, Wrought Iron and Steel Reels; the Silk, Braided and Glow Lines; the Quill, Glow, Duck, Toadstool and Puffer Floats; the Copper, Bronze and Wrought Iron Spoons. Metal pole tiers (copper to blue steel).
- Tags `#handson_tfc_fishing:sheets/any_bronze`, `spoon_hooks`, `glow_float_bases`, `glow_line_bases`; the item ids in `#minecraft:dyeable`. `#handson_tfc_fishing:reels` is now empty.
- **For worlds that had 1.0.0:** reels, those floats, lines and spoons disappear from inventories, and from rods that carried them. A rod with a metal blank becomes a plain Fishing Pole. Put a Cork Float and a line back on.

## Fixed

- **Float at the bank.** A pole's line pulled the float into the bank, where it switched between floating and lifting out every tick and jumped about the wall. Now it stays against the bank with its outward drift stopped, and lifts out only when the angler walks well past the line's length (`FloatPhysics.holdOnLine`).
- **Fish at walls.** A fish that met a wall stopped dead and turned a quarter at once, jerking from corner to corner. Now it slides along the wall and turns over a few ticks (`FightStates`, `WALL_SLIDE`, `WALL_TURN`).
- **Pole reach.** The pole's line is 6 blocks (was 3.5) and its swing faster (0.9, was 0.55), so the float lands out in open water, not against the bank.
- **Off-season bites were not rarer.** TFC's freshwater fish all share May to October, so scaling every weight changed nothing. Now a fish rolled out of season bites only with the `off_season_multiplier` chance. Lively water stocks fish by the same rule.
- **Float colour.** The cork float fell back to a red painted cap; it now uses natural cork tones.
- A missing subtitle for the bite sound.

## New

- An action-bar message, once per cast, when no fish of the catch table lives in that water now (type, depth, climate or season): "Nothing bites here".
- Headless game tests (`./gradlew runGameTestServer`): catch table loaded, TFC water, water type and depth, catch selection and season, weight to items, bait tiers, hooks, poles and retired rods. 8 tests, all pass on a dedicated server, also with Firma Nets and Creepy Crawlies installed.

## Tested in game (TFC 4.2.16, with Sodium 0.8.13, Iris 1.8.14, Firma Nets and Creepy Crawlies)

- A temperate lake: lake trout, largemouth bass, crappie, rainbow trout.
- TFC salt water: cod.
- A high pool at y 230 (cold): muksun, arctic char, burbot.
- A river spot with Creepy Crawlies bee and worm bait.
- Bound pole with a bronze hook; seasoned pole with a steel hook and raw-fish bait (salmon).
- December with the multiplier at 0: the "Nothing bites here" message.
- A glass-walled pool with an uneven bed: the float stays on the surface and comes in cleanly at the glass.
- Save and reload keeps rods and the angler's progress.
- Note: TFC freezes water in winter; a frozen pool cannot be fished.

---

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
