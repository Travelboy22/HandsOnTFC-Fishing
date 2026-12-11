package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;

/**
 * What each pole does: uses, enchantability, the anvil's repair material, and what the player carries to the pole to make it
 * better: cord to bind it ({@code #handson_tfc_fishing:pole_binding}), then strong lumber to make a seasoned pole of it
 * ({@code #handson_tfc_fishing:pole_wood}).
 */
public final class BlankMaterials {
    /** How many of the material improving a pole takes. */
    public static final int COST = 1;
    public static final TagKey<Item> POLE_BINDING = ItemTags.create(HandsOnFishing.id("pole_binding"));
    public static final TagKey<Item> POLE_WOOD = ItemTags.create(HandsOnFishing.id("pole_wood"));

    private BlankMaterials() {
    }

    /** Uses before the pole wears out. */
    public static int uses(RodMaterial material) {
        return switch (material) {
            case WOODEN -> 64;
            case BOUND -> 160;
            case SEASONED -> 400;
        };
    }

    /** Enchantability: a little more for the better poles. */
    public static int enchantability(RodMaterial material) {
        return switch (material) {
            case WOODEN -> 1;
            case BOUND -> 4;
            case SEASONED -> 8;
        };
    }

    /** What repairs it at an anvil: planks for a plain pole, its cord or lumber for the others. */
    public static Ingredient repair(RodMaterial material) {
        TagKey<Item> with = installedWith(material);
        return with == null ? Ingredient.of(ItemTags.PLANKS) : Ingredient.of(with);
    }

    /** What the player carries to the pole to make it this; null for the plain pole, which is only crafted. */
    @Nullable
    public static TagKey<Item> installedWith(RodMaterial material) {
        return switch (material) {
            case WOODEN -> null;
            case BOUND -> POLE_BINDING;
            case SEASONED -> POLE_WOOD;
        };
    }

    /** The material a carried stack installs; null when it installs none. */
    @Nullable
    public static RodMaterial installedBy(ItemStack stack) {
        for (RodMaterial material : RodMaterial.values()) {
            TagKey<Item> tag = installedWith(material);
            if (tag != null && stack.is(tag)) {
                return material;
            }
        }
        return null;
    }

    /** How far up a material is: a pole only gets better. */
    private static int rank(RodMaterial material) {
        return material.ordinal();
    }

    /** Whether {@code carried} installs on {@code rod}: enough of a material other than the blank's own, and not a lesser one. */
    public static boolean installs(ItemStack rod, ItemStack carried) {
        RodMaterial material = installedBy(carried);
        return material != null && carried.getCount() >= COST && takes(RodData.material(rod), material);
    }

    /** Whether a blank of {@code current} takes {@code material}: another one, and not a lesser one. In the hands and the grid alike. */
    public static boolean takes(RodMaterial current, RodMaterial material) {
        return material != current && installedWith(material) != null && rank(material) >= rank(current);
    }

    /**
     * Installs the material {@code carried} is, taking {@link #COST} of it. Returns false (and takes nothing) when it does not
     * {@linkplain #installs install}.
     */
    public static boolean install(ItemStack rod, ItemStack carried) {
        RodMaterial material = installedBy(carried);
        if (material == null || !installs(rod, carried)) {
            return false;
        }
        carried.shrink(COST);
        put(rod, material);
        return true;
    }

    /**
     * Puts a blank of {@code material} on the rod: the blank is new, so its wear starts at zero, while its enchantments, name and
     * parts stay.
     */
    static void put(ItemStack rod, RodMaterial material) {
        RodData.setMaterial(rod, material);
        rod.setDamageValue(0);
    }
}
