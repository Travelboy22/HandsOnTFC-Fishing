package dev.travelboy.handson_tfc_fishing.registry;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/** The mod's own creative tab, "Hands-On TFC Fishing": blanks of every metal, then the parts and the journal. */
public final class FishingTab {
    public static final ResourceKey<CreativeModeTab> KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, HandsOnFishing.id("tab"));

    private FishingTab() {
    }

    /**
     * @param icon  the tab's icon
     * @param items adds the mod's items to the tab
     */
    public static void register(IEventBus modBus, Supplier<ItemStack> icon, Consumer<CreativeModeTab.Output> items) {
        modBus.addListener((RegisterEvent event) -> event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(KEY.location(),
                CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup." + HandsOnFishing.MOD_ID))
                        .icon(icon)
                        .build())));
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == KEY) {
                items.accept(event);
            }
        });
    }
}
