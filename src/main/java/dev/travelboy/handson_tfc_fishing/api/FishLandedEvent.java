package dev.travelboy.handson_tfc_fishing.api;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

/**
 * Posted on the NeoForge event bus (server side) when an angler lands a fish with a hands-on rod, before the items go to them.
 * The list is the landed items (TFC food, fresh, one per {@code pounds_per_item} of the fish's weight); listeners may change,
 * add to or clear it.
 *
 * <p>From a KubeJS server script:
 * <pre>{@code
 * NativeEvents.onEvent('dev.travelboy.handson_tfc_fishing.api.FishLandedEvent', event => {
 *   if (event.getWeight() > 20) event.getItems().add(Item.of('minecraft:bone_meal'))
 * })
 * }</pre>
 */
public final class FishLandedEvent extends Event {
    private final Player angler;
    private final List<ItemStack> items;
    private final double weight;

    public FishLandedEvent(Player angler, List<ItemStack> items, double weight) {
        this.angler = angler;
        this.items = items;
        this.weight = weight;
    }

    public Player getAngler() {
        return angler;
    }

    /** The landed items, changeable. */
    public List<ItemStack> getItems() {
        return items;
    }

    /** The fish's weight in pounds (0 when weights are off). */
    public double getWeight() {
        return weight;
    }
}
