package dev.travelboy.handson_tfc_fishing.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.rod.BlankRecipe;

/** The mod's own recipe types. */
public final class FishingRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER,
            HandsOnFishing.MOD_ID);

    /** A stronger blank at a crafting table ({@link BlankRecipe}). */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlankRecipe>> BLANK = SERIALIZERS.register("blank",
            BlankRecipe.Serializer::new);

    private FishingRecipes() {
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }
}
