package dev.travelboy.handson_tfc_fishing.tfc;

import java.util.Locale;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/**
 * TFC's bait sizes. Small bait is {@code #tfc:small_fishing_bait} (seeds, shellfish, and any mod's worms), large bait
 * {@code #tfc:large_fishing_bait} (raw fish). A catch entry names the least bait that draws it.
 */
public enum BaitTier {
    NONE, SMALL, LARGE;

    public static final TagKey<Item> SMALL_BAIT = ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "small_fishing_bait"));
    public static final TagKey<Item> LARGE_BAIT = ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("tfc", "large_fishing_bait"));
    /** The hooks large bait goes on (TFC's wrought iron hooks and better), when the config asks for it. */
    public static final TagKey<Item> HOLDS_LARGE_BAIT = ItemTags.create(HandsOnFishing.id("holds_large_bait"));

    /** The bait size of a stack: large before small, as raw fish could be in both tags. */
    public static BaitTier of(ItemStack bait) {
        if (bait.isEmpty()) {
            return NONE;
        }
        if (bait.is(LARGE_BAIT)) {
            return LARGE;
        }
        return bait.is(SMALL_BAIT) ? SMALL : NONE;
    }

    public static BaitTier byName(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "small" -> SMALL;
            case "large" -> LARGE;
            default -> NONE;
        };
    }

    /** Whether this bait draws a fish that asks for {@code needed}. */
    public boolean draws(BaitTier needed) {
        return ordinal() >= needed.ordinal();
    }
}
