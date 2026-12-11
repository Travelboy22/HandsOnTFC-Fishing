package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.world.item.Item;

/**
 * Tackle dyed as leather is (in the crafting grid with any dyes), with a colour of its own before it is dyed: what its slots on
 * the rod take (the tag {@code minecraft:dyeable} and their tag).
 */
public class DyedTackleItem extends Item {
    private final int defaultColor;

    public DyedTackleItem(Properties properties, int defaultColor) {
        super(properties);
        this.defaultColor = defaultColor;
    }

    public int defaultColor() {
        return defaultColor;
    }
}
