package dev.travelboy.handson_tfc_fishing;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

/**
 * The world's own settings for the fishing (a server config: every world keeps its own). The {@code tfc} section is Hands-On TFC
 * Fishing's own: seasons, how weight becomes items, bait rules and whether TFC's rods are retired.
 */
public final class Config {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec COMMON_SPEC;
    private static final ModConfigSpec.BooleanValue TROPHY_WEIGHTS;
    private static final ModConfigSpec.BooleanValue HINTS;
    private static final ModConfigSpec.BooleanValue LOSE_FISH;
    private static final ModConfigSpec.BooleanValue FISH_LIFE;
    private static final ModConfigSpec.DoubleValue OFF_SEASON;
    private static final ModConfigSpec.DoubleValue POUNDS_PER_ITEM;
    private static final ModConfigSpec.IntValue MAX_ITEMS;
    private static final ModConfigSpec.BooleanValue LARGE_BAIT_NEEDS_STRONG_HOOK;
    private static final ModConfigSpec.DoubleValue LARGE_BAIT_PREDATORS;
    private static final ModConfigSpec.BooleanValue RETIRE_TFC_RODS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        TROPHY_WEIGHTS = builder.comment("Every landed fish item keeps its weight and stars, and is drawn in the world by its weight. Off (default): TFC fish stay plain and stack with other TFC fish; the weight still shows when landed, counts in the journal and sets how many raw fish come (pounds_per_item). Default false.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.trophy_weights")
                .define("trophy_weights", false);
        HINTS = builder.comment("Tell each player once, on the action bar, what their first casts teach: bait, the strike, a fish too strong for the rod.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.hints")
                .define("hints", true);
        LOSE_FISH = builder.comment("A hooked fish gets away when the angler cranks on long at the line's top, or leaves the line slack for seconds. Off: a hooked fish is never lost.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.lose_fish")
                .define("lose_fish", true);
        FISH_LIFE = builder.comment("Fish live in the water: schools, air gulps, bottom feeding, leaps and hunts near players, and quiet lakes get a few fish. Off: fish swim as their own mods make them (takes effect for fish loaded after the change).")
                .translation(HandsOnFishing.MOD_ID + ".configuration.fish_life")
                .define("fish_life", true);
        builder.push("tfc");
        OFF_SEASON = builder.comment("TFC's freshwater fish only spawn from May to October. Out of their season a fish still bites, at this share of its usual chance. 0 = no bites out of season, as TFC spawns them. Default 0.25, range 0 to 1.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.off_season_multiplier")
                .defineInRange("off_season_multiplier", 0.25D, 0.0D, 1.0D);
        POUNDS_PER_ITEM = builder.comment("A landed fish gives one TFC raw fish for every this many pounds it weighs (rounded down, at least one). Default 5.0, range 0.1 to 1000.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.pounds_per_item")
                .defineInRange("pounds_per_item", 5.0D, 0.1D, 1000.0D);
        MAX_ITEMS = builder.comment("The most raw fish one landed fish gives, however heavy it is. Default 8, range 1 to 64.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.max_items_per_fish")
                .defineInRange("max_items_per_fish", 8, 1, 64);
        LARGE_BAIT_NEEDS_STRONG_HOOK = builder.comment("Large bait (#tfc:large_fishing_bait, raw fish) only goes on a hook in #handson_tfc_fishing:holds_large_bait (wrought iron and better), as TFC's rods hold it. Default true.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.large_bait_needs_strong_hook")
                .define("large_bait_needs_strong_hook", true);
        LARGE_BAIT_PREDATORS = builder.comment("With large bait on the hook, a predator (#handson_tfc_fishing:predators) comes this many times as often as usual, and other fish half as often. Default 4.0, range 1 to 100.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.large_bait_predator_multiplier")
                .defineInRange("large_bait_predator_multiplier", 4.0D, 1.0D, 100.0D);
        builder.pop();
        SPEC = builder.build();

        // Common (startup) config: read before the recipes load, so a retired rod's recipe can be left out.
        ModConfigSpec.Builder common = new ModConfigSpec.Builder();
        RETIRE_TFC_RODS = common.comment("Retire TFC's own fishing rods: they are no longer crafted, are hidden from creative tabs and recipe viewers, and one already in a world becomes a hands-on rod with that metal's hook. Off (default): TFC's rods keep working beside the hands-on rod. Read at game start; restart the game after changing it.")
                .translation(HandsOnFishing.MOD_ID + ".configuration.retire_tfc_rods")
                .define("retire_tfc_rods", false);
        COMMON_SPEC = common.build();
    }

    private Config() {
    }

    @SuppressWarnings("removal")
    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC);
        container.registerConfig(ModConfig.Type.COMMON, COMMON_SPEC);
    }

    public static boolean trophyWeights() {
        return value(TROPHY_WEIGHTS);
    }

    public static boolean hints() {
        return value(HINTS);
    }

    public static boolean loseFish() {
        return value(LOSE_FISH);
    }

    public static boolean fishLife() {
        return value(FISH_LIFE);
    }

    public static double offSeasonMultiplier() {
        return SPEC.isLoaded() ? OFF_SEASON.get() : OFF_SEASON.getDefault();
    }

    public static double poundsPerItem() {
        return SPEC.isLoaded() ? POUNDS_PER_ITEM.get() : POUNDS_PER_ITEM.getDefault();
    }

    public static int maxItemsPerFish() {
        return SPEC.isLoaded() ? MAX_ITEMS.get() : MAX_ITEMS.getDefault();
    }

    public static boolean largeBaitNeedsStrongHook() {
        return value(LARGE_BAIT_NEEDS_STRONG_HOOK);
    }

    public static double largeBaitPredatorMultiplier() {
        return SPEC.isLoaded() ? LARGE_BAIT_PREDATORS.get() : LARGE_BAIT_PREDATORS.getDefault();
    }

    /**
     * Whether TFC's own rods are retired. A KubeJS script may force it either way ({@code HandsOnTfcFishing.setRetireTfcRods});
     * otherwise the config decides.
     */
    public static boolean retireTfcRods() {
        return retireOverride != null ? retireOverride : COMMON_SPEC.isLoaded() ? RETIRE_TFC_RODS.get() : RETIRE_TFC_RODS.getDefault();
    }

    private static volatile Boolean retireOverride;

    /** Forces TFC's rods retired (true) or kept (false); null gives the choice back to the config. For KubeJS startup scripts. */
    public static void setRetireTfcRods(Boolean retire) {
        retireOverride = retire;
    }

    /** The value, or its default before a world has loaded the config (a client, or the menu). */
    private static boolean value(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
