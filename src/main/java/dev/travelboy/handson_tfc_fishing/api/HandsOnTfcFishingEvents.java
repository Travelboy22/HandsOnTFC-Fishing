package dev.travelboy.handson_tfc_fishing.api;

import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.tackle.CatchRoll;
import dev.travelboy.handson_tfc_fishing.tackle.TackleEntity;
import dev.travelboy.handson_tfc_fishing.tfc.TfcCatch;

/** Where the mod posts its events ({@link FishBiteEvent}, {@link FishLandedEvent}). */
public final class HandsOnTfcFishingEvents {
    private HandsOnTfcFishingEvents() {
    }

    /** The bite after listeners have had their say: the rolled catch, another, or null when a listener cancelled it. */
    @Nullable
    public static TfcCatch.Rolled bite(TackleEntity tackle, @Nullable TfcCatch.Rolled rolled) {
        Player angler = tackle.angler();
        if (angler == null || !(tackle.level() instanceof ServerLevel level)) {
            return rolled;
        }
        FishBiteEvent event = new FishBiteEvent(angler, level, CatchRoll.bait(tackle), rolled == null ? null : rolled.entry(),
                rolled == null ? ItemStack.EMPTY : rolled.item(), rolled == null ? null : rolled.entity());
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled() || event.getCatchItem().isEmpty()) {
            return null;
        }
        return new TfcCatch.Rolled(event.getEntry(), event.getCatchItem(), event.getFishEntity());
    }

    /** The landed items after listeners have changed them. */
    public static List<ItemStack> landed(Player angler, List<ItemStack> items, double weight) {
        NeoForge.EVENT_BUS.post(new FishLandedEvent(angler, items, weight));
        items.removeIf(ItemStack::isEmpty);
        return items;
    }
}
