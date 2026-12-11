package dev.travelboy.handson_tfc_fishing.rod;

import dev.travelboy.handson_tfc_fishing.tfc.BaitTier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;
import dev.travelboy.handson_tfc_fishing.registry.FishingItems;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * What each part gives a rod, in points of {@link Stat}: every part but the plain ones has its plus, and all but the
 * dearest a minus too. Kept in code, not in a data pack, so
 * that a client's tooltips always agree with the server.
 */
public final class TackleTable {
    /** What one part gives: points by stat, and what it does that no number says (translation keys). */
    public record Part(Map<Stat, Integer> points, List<String> features) {
        public static final Part NONE = new Part(Map.of(), List.of());

        public int get(Stat stat) {
            return points.getOrDefault(stat, 0);
        }

        public boolean isEmpty() {
            return points.isEmpty() && features.isEmpty();
        }
    }

    /** A glow line or float: seen in the dark. */
    public static final String GLOWS = feature("glows");
    /**
     * A part that holds the line's end up in the air: cast out over a drop it hangs there, and what lives in the air comes to it
     * ({@code tackle/WaterSurface}, clouds). No part gives it now.
     */
    public static final String AIR = feature("air");
    /** A spoon: a long cast, bites only while it moves; only predators take it; a loose one goes on a reel's line only. */
    public static final String SPOON = feature("spoon");
    public static final String PREDATORS = feature("predators");
    public static final String NEEDS_REEL = feature("needs_reel");

    private TackleTable() {
    }

    /**
     * The blank: its strength (its own number, not points over a plain rod) and its feel. A ladder up TFC's metals: the crafted
     * wooden blank is the plainest and weakest; copper is light and sensitive; bronze and wrought iron are stronger; steel holds big
     * fish; black steel and the red and blue steels are the best rods there are.
     */
    public static Part blank(RodMaterial material) {
        return switch (material) {
            // The crafted blank: plain in everything, holds small and middling fish.
            case WOODEN -> part(Stat.STRENGTH, 2);
            // Soft metal fittings: light, every touch felt; no stronger than wood.
            case COPPER -> part(Stat.STRENGTH, 2, Stat.SENSITIVITY, 1, Stat.CAST, 1);
            // A step stronger, and casts further.
            case BRONZE -> part(Stat.STRENGTH, 3, Stat.CAST, 1);
            // Strong and stiff; heavy in the hands.
            case WROUGHT_IRON -> part(Stat.STRENGTH, 3, Stat.CAST, 1, Stat.SENSITIVITY, 1, Stat.COMFORT, -1);
            // Strong enough for the big ones.
            case STEEL -> part(Stat.STRENGTH, 4, Stat.CAST, 1, Stat.SENSITIVITY, 1);
            // Strong, light and lively.
            case BLACK_STEEL -> part(Stat.STRENGTH, 4, Stat.CAST, 2, Stat.SENSITIVITY, 2, Stat.COMFORT, 1);
            // The best: red steel leans to the heavy fish, blue steel to luck.
            case RED_STEEL -> part(Stat.STRENGTH, 4, Stat.CAST, 2, Stat.SENSITIVITY, 2, Stat.COMFORT, 2, Stat.TROPHY, 1);
            case BLUE_STEEL -> part(Stat.STRENGTH, 4, Stat.CAST, 2, Stat.SENSITIVITY, 2, Stat.COMFORT, 2, Stat.LUCK, 1);
        };
    }

    /** The reel by its models' name ({@code copper}); null: no reel, the line tied to the tip (a pole). */
    public static Part reel(@Nullable String kind) {
        if (kind == null) {
            // A pole: light and simple, but the line has no drag to give and the rod holds less.
            return part(Stat.STRENGTH, -1, Stat.COMFORT, 1);
        }
        return switch (kind) {
            // Fast, a firmer drag, rattly.
            case "copper", "exposed_copper", "weathered_copper", "oxidized_copper" -> part(Stat.RETRIEVE, 2, Stat.DRAG, 1, Stat.COMFORT, -1);
            // Quick and smooth, with a firm drag.
            case "bronze" -> part(Stat.RETRIEVE, 1, Stat.DRAG, 1);
            // A heavy drag for big fish; slow and heavy.
            case "wrought_iron" -> part(Stat.DRAG, 2, Stat.RETRIEVE, -1, Stat.COMFORT, -1);
            // A heavy drag that is quick too.
            case "steel" -> part(Stat.DRAG, 2, Stat.RETRIEVE, 1);
            // The wooden reel, and any other: the plain one.
            default -> Part.NONE;
        };
    }

    /** A line by its style; string and any other are the plain one. */
    public static Part line(ItemStack line) {
        if (line.isEmpty()) {
            return Part.NONE;
        }
        return switch (LineItem.styleOf(line)) {
            // Thin: fish come sooner and trust it, but it holds less.
            case SILK -> part(Stat.BITE, 1, Stat.STEALTH, 1, Stat.STRENGTH, -1);
            // Holds more and stretches not at all (every touch felt, every pull hard); fish see it.
            case BRAIDED -> part(Stat.STRENGTH, 1, Stat.SENSITIVITY, 1, Stat.STEALTH, -1, Stat.COMFORT, -1);
            // Draws fish to its light, and seen by them.
            case GLOW -> new Part(points(Stat.BITE, 1, Stat.STEALTH, -1), List.of(GLOWS));
            case PLAIN -> Part.NONE;
        };
    }

    /** A float by its kind; any other is the plain one. */
    public static Part bobber(ItemStack bobber) {
        if (bobber.isEmpty()) {
            return Part.NONE;
        }
        return switch (FloatItem.kindOf(bobber)) {
            // Slim: every nibble shows, fish do not notice it; too light to cast far.
            case "quill" -> part(Stat.SENSITIVITY, 2, Stat.STEALTH, 1, Stat.CAST, -1);
            // Heavy, flies far; fat, so a nibble hardly moves it.
            case "cork" -> part(Stat.CAST, 2, Stat.SENSITIVITY, -1);
            // Seen at night by the angler; by the fish too.
            case "glow" -> new Part(points(Stat.SENSITIVITY, 1, Stat.STEALTH, -1), List.of(GLOWS));
            // A lucky duck, not a shy one.
            case "duck" -> part(Stat.LUCK, 1, Stat.STEALTH, -1);
            // Its smell brings fish sooner; the cap hides small nibbles.
            case "toadstool" -> part(Stat.BITE, 1, Stat.SENSITIVITY, -1);
            // Big fish come to look at it; the rest are wary.
            case "puffer" -> part(Stat.TROPHY, 1, Stat.STEALTH, -1);
            default -> Part.NONE;
        };
    }

    /** A hook by its name: our stats. */
    public static Part hook(ItemStack hook) {
        HookKind kind = Tackle.hook(hook);
        if (kind.isNone()) {
            return Part.NONE;
        }
        return byName(kind);
    }

    private static Part byName(HookKind kind) {
        return switch (kind.name()) {
            // Made from a bone for the first rod: thick, fish feel it.
            case "bone" -> part(Stat.STEALTH, -1);
            // TFC's forged hooks: thin and sharp, the best a little luckier. Their strike windows widen with the metal (HookKind).
            case "tfc_red_steel", "tfc_blue_steel" -> part(Stat.LUCK, 1);
            default -> Part.NONE;
        };
    }

    /**
     * A bait by its TFC size: small bait ({@code #tfc:small_fishing_bait}: seeds, shellfish, worms) is the plain one; large bait
     * ({@code #tfc:large_fishing_bait}: raw fish) is a lump for the big ones that small fish leave.
     */
    public static Part bait(ItemStack bait) {
        if (!Tackle.isBait(bait)) {
            return Part.NONE;
        }
        return BaitTier.of(bait) == BaitTier.LARGE ? part(Stat.TROPHY, 1, Stat.BITE, -1) : Part.NONE;
    }

    /**
     * A spoon by its metal: it casts further than any float (the lure's own, not a stat), catches only while reeled, only
     * predators. With one on, the float's, the hook's and the bait's points leave the rod's sum.
     */
    public static Part spoon(ItemStack spoon) {
        String metal = SpoonItem.metalOf(spoon);
        if (metal == null) {
            return Part.NONE;
        }
        List<String> features = List.of(SPOON, PREDATORS);
        return switch (metal) {
            // It flashes red under the water: fish come to it sooner, and see the line behind it.
            case "copper" -> new Part(points(Stat.BITE, 1, Stat.STEALTH, -1), features);
            // Bronze draws the big ones; it flies a little shorter.
            case "bronze" -> new Part(points(Stat.TROPHY, 1, Stat.CAST, -1), features);
            // Heavy and plain: it flies furthest.
            case "wrought_iron" -> new Part(points(Stat.CAST, 2), features);
            default -> new Part(Map.of(), features);
        };
    }

    /** What a loose part gives wherever it goes (a reel item, a line, a float, a hook, a bait, a spoon); empty for anything else. */
    public static Part of(ItemStack stack) {
        if (stack.isEmpty()) {
            return Part.NONE;
        }
        if (stack.getItem() instanceof SpoonItem) {
            return spoon(stack);
        }
        if (stack.is(FishingItems.REELS)) {
            return reel(reelKind(stack));
        }
        if (Tackle.isHook(stack)) {
            return hook(stack);
        }
        if (Tackle.isBait(stack)) {
            return bait(stack);
        }
        if (Tackle.isLine(stack)) {
            return line(stack);
        }
        if (Tackle.isBobber(stack)) {
            return bobber(stack);
        }
        return Part.NONE;
    }

    /** The reel models' name of a reel item: {@code handson_tfc_fishing:copper_reel} is {@code copper}. */
    public static String reelKind(ItemStack reel) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(reel.getItem());
        String path = id == null ? "" : id.getPath();
        return path.endsWith("_reel") ? path.substring(0, path.length() - "_reel".length()) : path;
    }

    private static String feature(String name) {
        return "feature." + HandsOnFishing.MOD_ID + "." + name;
    }

    private static Part part(Object... pairs) {
        return new Part(points(pairs), List.of());
    }

    private static Map<Stat, Integer> points(Object... pairs) {
        EnumMap<Stat, Integer> map = new EnumMap<>(Stat.class);
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((Stat) pairs[i], (Integer) pairs[i + 1]);
        }
        return java.util.Collections.unmodifiableMap(map);
    }
}
