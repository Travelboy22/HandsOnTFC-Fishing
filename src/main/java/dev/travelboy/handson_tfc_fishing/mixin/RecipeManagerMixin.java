package dev.travelboy.handson_tfc_fishing.mixin;

import java.util.Map;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.travelboy.handson_tfc_fishing.rod.RetiredRods;

/**
 * When TFC's rods are retired (the common config's {@code retire_tfc_rods}), their crafting recipes are left out as the recipes
 * are read. TFC's data pack sorts above ours, so a file of ours at their paths would not override them. Their heating recipes
 * stay, so an old rod still melts down.
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void handson_tfc_fishing$dropRetiredRods(Map<ResourceLocation, JsonElement> recipes, ResourceManager resources,
            ProfilerFiller profiler, CallbackInfo info) {
        RetiredRods.dropRecipes(recipes);
    }
}
