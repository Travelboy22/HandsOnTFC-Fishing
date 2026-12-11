package dev.travelboy.handson_tfc_fishing.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.travelboy.handson_tfc_fishing.rod.RetiredRods;

/**
 * A retired rod that another mod's global loot modifier adds is swapped for ours after every modifier has run: our own modifier
 * ({@code retired_rods}) runs in the order of the data packs, and a pack that sorts above ours would add its rods after it.
 */
@Mixin(value = CommonHooks.class, remap = false)
public abstract class RetiredRodsLootMixin {
    @Inject(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At("RETURN"))
    private static void handson_tfc_fishing$swapRetiredRods(ResourceLocation table, ObjectArrayList<ItemStack> generated, LootContext context,
            CallbackInfoReturnable<ObjectArrayList<ItemStack>> info) {
        ObjectArrayList<ItemStack> loot = info.getReturnValue();
        for (int i = 0; i < loot.size(); i++) {
            ItemStack replacement = RetiredRods.replacement(loot.get(i));
            if (replacement != null) {
                loot.set(i, replacement);
            }
        }
    }
}
