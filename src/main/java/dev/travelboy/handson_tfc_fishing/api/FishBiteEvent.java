package dev.travelboy.handson_tfc_fishing.api;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.tfc.BaitTier;
import dev.travelboy.handson_tfc_fishing.tfc.CatchEntry;

/**
 * Posted on the NeoForge event bus (server side) when the catch table picks what comes to a hands-on rod's bait. Listeners may
 * read the spot and bait, swap the fish ({@link #setCatch}) or cancel the bite (nothing comes this time).
 *
 * <p>From a KubeJS server script, with no extra plugin:
 * <pre>{@code
 * NativeEvents.onEvent('dev.travelboy.handson_tfc_fishing.api.FishBiteEvent', event => {
 *   if (event.getCatchItem().id == 'tfc:food/red_piranha' && event.getBait() == 'SMALL') event.setCanceled(true)
 * })
 * }</pre>
 */
public final class FishBiteEvent extends Event implements ICancellableEvent {
    private final Player angler;
    private final ServerLevel level;
    private final BaitTier bait;
    @Nullable
    private final CatchEntry entry;
    private ItemStack item;
    @Nullable
    private EntityType<?> entity;

    public FishBiteEvent(Player angler, ServerLevel level, BaitTier bait, @Nullable CatchEntry entry, ItemStack item,
            @Nullable EntityType<?> entity) {
        this.angler = angler;
        this.level = level;
        this.bait = bait;
        this.entry = entry;
        this.item = item;
        this.entity = entity;
    }

    public Player getAngler() {
        return angler;
    }

    public ServerLevel getLevel() {
        return level;
    }

    /** The bait the fish see: NONE, SMALL or LARGE. */
    public BaitTier getBait() {
        return bait;
    }

    /** The table entry that was picked; null when a listener made the catch. */
    @Nullable
    public CatchEntry getEntry() {
        return entry;
    }

    /** One of the item that will be landed (its count is set by the fish's weight when it is landed). */
    public ItemStack getCatchItem() {
        return item;
    }

    /** The live fish that swims to the hook; null for none (the catch then comes up without a fish in the water). */
    @Nullable
    public EntityType<?> getFishEntity() {
        return entity;
    }

    /** Makes the bite another fish: the item landed and the live fish that stands for it (null for none). */
    public void setCatch(ItemStack item, @Nullable EntityType<?> entity) {
        this.item = item.copyWithCount(1);
        this.entity = entity;
    }
}
