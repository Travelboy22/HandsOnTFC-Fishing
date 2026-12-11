package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;
import dev.travelboy.handson_tfc_fishing.registry.FishingItems;

import java.util.ArrayList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rods the hands-on rod takes the place of. Vanilla's rod always (TFC already stops it being crafted). TFC's own rods only when a
 * pack retires them (the common config's {@code retire_tfc_rods}, or {@link Config#setRetireTfcRods} from a KubeJS startup script):
 * then they are no longer crafted ({@code RecipeManagerMixin}), not offered in creative tabs or recipe viewers, loot that would give
 * one gives our rod of the same metal, and one a player carries becomes our rod with that metal's TFC hook on it. Kept (the
 * default), TFC's rods are left alone and fish as TFC makes them.
 */
public final class RetiredRods {
    /** TFC's rod crafting recipes, {@code tfc:crafting/metal/fishing_rod/<metal>}. */
    private static final String TFC_ROD_RECIPES = "crafting/metal/fishing_rod/";
    /** How often (ticks) a player's inventory is looked over for TFC rods to rebuild. */
    private static final int REBUILD_EVERY = 20;

    private RetiredRods() {
    }

    /** Whether rods of this material are retired now: vanilla's always, TFC's when the pack retires them. */
    private static boolean retired(RodMaterial material) {
        return material == RodMaterial.WOODEN || Config.retireTfcRods();
    }

    /** The retired rod items that exist in this game. */
    public static List<ItemStack> stacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Map.Entry<ResourceLocation, RodMaterial> rod : rods().entrySet()) {
            Item item = BuiltInRegistries.ITEM.get(rod.getKey());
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
            if (retired(material)) {
                material.items().forEach(id -> rods.put(id, material));
            }
        }
        return rods;
    }

    /** The material of a retired rod item; null for any other item (TFC's rods too while they are kept). */
    @Nullable
    public static RodMaterial material(Item item) {
        RodMaterial material = RodMaterial.of(item);
        return material != null && retired(material) ? material : null;
    }

    /** Takes them out of every creative tab (vanilla's Tools, TFC's). */
    public static void hideFromTabs(BuildCreativeModeTabContentsEvent event) {
        for (ItemStack stack : stacks()) {
            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    /** Leaves out the crafting recipes of TFC's rods while they are retired. */
    public static void dropRecipes(Map<ResourceLocation, ?> recipes) {
        if (Config.retireTfcRods()) {
            recipes.keySet().removeIf(id -> "tfc".equals(id.getNamespace()) && id.getPath().startsWith(TFC_ROD_RECIPES));
        }
    }

    /** Now and then, a player's retired TFC rods become our rods (with the bait they carried, and their hook). */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !Config.retireTfcRods() || (player.tickCount + player.getId()) % REBUILD_EVERY != 0) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            ItemStack replacement = stack.isEmpty() ? null : replacement(stack);
            if (replacement != null) {
                inventory.setItem(slot, replacement);
            }
        }
    }

    /**
     * Our rod in place of a retired one: the same material, its enchantments and name, and as worn in share of its uses; a TFC
     * rod also brings its metal's hook and any bait it held. Null for any other stack.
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
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            String metal = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
            Item hook = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "metal/fish_hook/" + metal));
            ItemStackHandler slots = RodTackle.slots(rod);
            if (hook != Items.AIR) {
                slots.setStackInSlot(RodTackle.HOOK, new ItemStack(hook));
            }
            ItemStack bait = tfcBait(stack);
            if (!bait.isEmpty() && Tackle.isBait(bait)) {
                slots.setStackInSlot(RodTackle.BAIT, bait);
            }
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

    /** The bait a TFC rod holds (its {@code tfc:bait} component), empty when none. */
    private static ItemStack tfcBait(ItemStack rod) {
        try {
            return net.dries007.tfc.common.component.Bait.getBait(rod);
        } catch (RuntimeException | LinkageError e) {
            return ItemStack.EMPTY;
        }
    }
}
