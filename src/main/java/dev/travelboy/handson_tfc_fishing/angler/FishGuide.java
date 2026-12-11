package dev.travelboy.handson_tfc_fishing.angler;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every fish our rod catches in this game and where it lives: the journal's catalogue. TFC's nineteen (fresh water and the
 * sea), then any fish a data pack gives weights to ({@link FishTraits}, synced to every client, so the client's book agrees with the server). Also the tackle and
 * level each kind wants, worked out from its weights.
 */
public final class FishGuide {
    /** Where a kind is caught; each with an icon. */
    public enum Habitat {
        ANY(Items.WATER_BUCKET),
        FRESH(Items.SUGAR_CANE),
        COLD_SEA(Items.ICE),
        COOL_SEA(Items.SEAGRASS),
        SEA(Items.KELP),
        DRY(Items.DEAD_BUSH),
        JUNGLE(Items.JUNGLE_SAPLING),
        SWAMP(Items.LILY_PAD),
        MUSHROOM(Items.RED_MUSHROOM),
        /** Cave waters. */
        UNDERGROUND(Items.POINTED_DRIPSTONE),
        /** Lava. */
        LAVA(Items.LAVA_BUCKET);

        private final Item icon;

        Habitat(Item icon) {
            this.icon = icon;
        }

        public Item icon() {
            return icon;
        }

        public String key() {
            return "habitat.handson_tfc_fishing." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * A kind in the book: where it lives, the place in its own mod's words when it has them (translation keys, joined), and when it
     * comes ({@code journal.handson_tfc_fishing.when.<word>}: day, night, twilight, midnight, noon, hours, rain, storm, clear,
     * full_moon, new_moon, moons).
     */
    public record Entry(Item kind, Habitat habitat, List<String> places, List<String> when) {
        public Entry(Item kind, Habitat habitat) {
            this(kind, habitat, List.of(), List.of());
        }
    }

    /** TFC's kinds: the book's own, by which the level gates are measured. */
    private static final Map<String, Habitat> HABITATS = new LinkedHashMap<>();

    /** The book as last read, and the data it was read from. */
    private static volatile Catalogue catalogue;

    private record Catalogue(Object data, List<Item> kinds, Map<Item, Entry> entries) {
    }

    static {
        // TFC's fish: the sixteen of fresh water, then the sea's.
        put(Habitat.FRESH, "tfc", "food/bluegill", "food/crappie", "food/spotted_gudgeon", "food/tilapia", "food/smallmouth_bass",
                "food/largemouth_bass", "food/rainbow_trout", "food/lake_trout", "food/salmon", "food/northern_pike", "food/burbot",
                "food/arctic_char", "food/muksun", "food/peacock_bass", "food/pacu", "food/red_piranha");
        put(Habitat.COOL_SEA, "tfc", "food/cod");
        put(Habitat.SEA, "tfc", "food/tropical_fish");
        put(Habitat.SEA, "minecraft", "pufferfish");
    }

    private FishGuide() {
    }

    private static void put(Habitat habitat, String namespace, String... paths) {
        for (String path : paths) {
            HABITATS.put(namespace + ":" + path, habitat);
        }
    }

    /** Every kind in the book, as items: TFC's, then those a data pack gives weights to. */
    public static List<Item> kinds() {
        return catalogue().kinds();
    }

    /** Every kind in the book with where it lives. */
    public static Map<Item, Entry> entries() {
        return catalogue().entries();
    }

    /** What the book was read from: a new object whenever it changed (the journal rebuilds its pages then). */
    public static Object version() {
        return catalogue();
    }

    /** TFC's kinds: the kinds the level gates are measured by. */
    public static List<Item> gateKinds() {
        List<Item> kinds = new ArrayList<>();
        for (String id : HABITATS.keySet()) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
            if (item != null && item != Items.AIR) {
                kinds.add(item);
            }
        }
        return kinds;
    }

    /** Whether the kind is one of the book's own (TFC's). */
    public static boolean gateKind(Item kind) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(kind);
        return id != null && HABITATS.containsKey(id.toString());
    }

    /** Whether the journal lists this kind. */
    public static boolean listed(Item kind) {
        return entries().containsKey(kind);
    }

    public static Habitat habitat(Item kind) {
        Entry entry = entries().get(kind);
        return entry == null ? Habitat.ANY : entry.habitat();
    }

    /** The entry of a kind; for one the book does not list (another mod's fish caught all the same), of any water. */
    public static Entry entry(Item kind) {
        Entry entry = entries().get(kind);
        return entry == null ? new Entry(kind, Habitat.ANY) : entry;
    }

    /** Tags were read again (a reload, or the server's sent at login). */
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        catalogue = null;
    }

    private static Catalogue catalogue() {
        Object data = FishTraits.all();
        Catalogue known = catalogue;
        if (known != null && known.data() == data) {
            return known;
        }
        Map<Item, Entry> entries = new LinkedHashMap<>();
        for (Item kind : gateKinds()) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(kind);
            // Where and when it lives, from TFC's own fauna data: journal.handson_tfc_fishing.place.<namespace>.<path with dots>.
            String place = "journal." + dev.travelboy.handson_tfc_fishing.HandsOnFishing.MOD_ID + ".place." + id.getNamespace() + "."
                    + id.getPath().replace('/', '.');
            entries.put(kind, new Entry(kind, HABITATS.get(id.toString()), List.of(place), List.of()));
        }
        // Fish a data pack gives weights to: a pack names the fish its loot brings to the hook.
        FishTraits.all().keySet().stream().filter(kind -> !entries.containsKey(kind))
                .sorted(Comparator.comparing(kind -> String.valueOf(BuiltInRegistries.ITEM.getKey(kind))))
                .forEach(kind -> entries.put(kind, new Entry(kind, Habitat.ANY)));
        known = new Catalogue(data, List.copyOf(entries.keySet()), Map.copyOf(entries));
        catalogue = known;
        return known;
    }

    /** The power of a big fish of the kind (four fifths of its largest): what a rod must hold for it. */
    public static int bigPower(Item kind) {
        double weight = Catches.maxWeight(kind) * 0.8D;
        return weight < 1.5D ? 1 : weight < 6.0D ? 2 : weight < 25.0D ? 3 : weight < 100.0D ? 4 : 5;
    }

    /** The strength a rod needs to hold the kind's big fish: one under their power, at least a wooden rod's. */
    public static int strengthFor(Item kind) {
        return Math.max(2, bigPower(kind) - 1);
    }

    /** The level the kind starts to come at: the big kinds keep away from a beginner. */
    public static int levelFor(Item kind) {
        double min = Catches.minWeight(kind);
        for (int level = 1; level <= AnglerProgress.MAX_LEVEL; level++) {
            if (AnglerProgress.comes(min, level)) {
                return level;
            }
        }
        return AnglerProgress.MAX_LEVEL;
    }

    /** A stack of the kind, for icons. */
    public static ItemStack stack(Item kind) {
        return new ItemStack(kind);
    }
}
