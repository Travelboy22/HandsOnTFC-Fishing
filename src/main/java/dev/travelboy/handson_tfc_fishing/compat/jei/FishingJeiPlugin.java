package dev.travelboy.handson_tfc_fishing.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.registry.FishingItems;
import dev.travelboy.handson_tfc_fishing.rod.RetiredRods;

/**
 * JEI hides the retired rods: our rod, built by hand, is the only one to make (their recipes are gone by data already). The
 * blank tells how it is built and made stronger.
 */
@JeiPlugin
public final class FishingJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = HandsOnFishing.id("jei");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    /**
     * The blank has a recipe but every part and stronger material goes on by hand, which no recipe shows: its page says how (players
     * looked for the iron rod's recipe).
     */
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(new ItemStack(FishingItems.ROD.get()), VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + HandsOnFishing.MOD_ID + ".rod", HandsOnFishing.sneakKey()));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, RetiredRods.stacks());
    }
}
