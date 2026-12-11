package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.look.RodMaterial;
import dev.travelboy.handson_tfc_fishing.registry.FishingItems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vanilla's rod (and Aquaculture's, by id): no longer crafted (vanilla's recipe is overridden by data), not offered in creative tabs or
 * recipe viewers, and loot that would give one gives our rod of the same material instead. Rods already in a world keep working.
 */
public final class RetiredRods {
    private RetiredRods() {
    }

    /** The retired rod items that exist in this game. */
    public static List<ItemStack> stacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (RodMaterial material : RodMaterial.values()) {
            Item item = BuiltInRegistries.ITEM.get(material.item());
            if (item != Items.AIR) {
                stacks.add(new ItemStack(item));
            }
        }
        return stacks;
    }

    /** The retired rod items by id, each with the material it shows and is replaced by (they need not exist in this game). */
    public static Map<ResourceLocation, RodMaterial> rods() {
        Map<ResourceLocation, RodMaterial> rods = new LinkedHashMap<>();
        for (RodMaterial material : RodMaterial.values()) {
            rods.put(material.item(), material);
        }
        return rods;
    }

    /** The material of a retired rod item (vanilla's); null for any other item. */
    @Nullable
    public static RodMaterial material(Item item) {
        return RodMaterial.of(item);
    }

    /** Takes them out of every creative tab (vanilla's Tools). */
    public static void hideFromTabs(BuildCreativeModeTabContentsEvent event) {
        for (ItemStack stack : stacks()) {
            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    /**
     * Our rod in place of a retired one: the same material, its enchantments and name, and as worn in share of its uses; null
     * for any other stack.
     */
    @Nullable
    public static ItemStack replacement(ItemStack stack) {
        RodMaterial material = material(stack.getItem());
        if (material == null) {
            return null;
        }
        ItemStack rod = new ItemStack(FishingItems.ROD.get());
        if (material != RodMaterial.WOODEN) {
            RodData.setMaterial(rod, material);
        }
        rod.copyFrom(stack, net.minecraft.core.component.DataComponents.ENCHANTMENTS);
        rod.copyFrom(stack, net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        rod.copyFrom(stack, net.minecraft.core.component.DataComponents.REPAIR_COST);
        if (stack.isDamaged() && stack.getMaxDamage() > 0) {
            float worn = stack.getDamageValue() / (float) stack.getMaxDamage();
            rod.setDamageValue(Math.min(rod.getMaxDamage() - 1, Math.round(worn * rod.getMaxDamage())));
        }
        return rod;
    }
}
