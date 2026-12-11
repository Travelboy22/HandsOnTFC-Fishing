package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;

/**
 * What each blank material does for our rod: uses, enchantability, the anvil's repair material, and what the player carries to the
 * blank to fit it (one TFC sheet of the metal, {@code #c:sheets/<metal>}; any of the three bronzes for bronze).
 */
public final class BlankMaterials {
    /** How many sheets fitting a blank takes. */
    public static final int COST = 1;

    private BlankMaterials() {
    }

    /** Uses before the rod wears out: vanilla's rod for wood, then up the TFC metal ladder. */
    public static int uses(RodMaterial material) {
        return switch (material) {
            case WOODEN -> 64;
            case COPPER -> 150;
            case BRONZE -> 250;
            case WROUGHT_IRON -> 350;
            case STEEL -> 500;
            case BLACK_STEEL -> 700;
            case RED_STEEL, BLUE_STEEL -> 1000;
        };
    }

    /** Enchantability: vanilla's rod for wood, then rising with the metal. */
    public static int enchantability(RodMaterial material) {
        return switch (material) {
            case WOODEN -> 1;
            case COPPER -> 8;
            case BRONZE -> 10;
            case WROUGHT_IRON -> 12;
            case STEEL -> 14;
            case BLACK_STEEL -> 16;
            case RED_STEEL, BLUE_STEEL -> 18;
        };
    }

    /** What repairs it at an anvil: planks for wood, the metal's sheet for the rest. */
    public static Ingredient repair(RodMaterial material) {
        TagKey<Item> sheet = installedWith(material);
        return sheet == null ? Ingredient.of(ItemTags.PLANKS) : Ingredient.of(sheet);
    }

    /** What the player carries to the blank to fit this material; null for wood, which only the crafted blank is. */
    @Nullable
    public static TagKey<Item> installedWith(RodMaterial material) {
        return switch (material) {
            case WOODEN -> null;
            case BRONZE -> ItemTags.create(HandsOnFishing.id("sheets/any_bronze"));
            default -> ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "sheets/" + material.modelName()));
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

    /** How far up a material is: a blank only goes up the TFC metal ladder (red and blue steel are equals). */
    private static int rank(RodMaterial material) {
        return material == RodMaterial.BLUE_STEEL ? RodMaterial.RED_STEEL.ordinal() : material.ordinal();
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
