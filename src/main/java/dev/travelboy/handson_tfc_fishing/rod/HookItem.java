package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.world.item.Item;

/** One of our hooks, put on the rod's hook slot. */
public final class HookItem extends Item {
    private final HookKind kind;

    public HookItem(Properties properties, HookKind kind) {
        super(properties);
        this.kind = kind;
    }

    public HookKind kind() {
        return kind;
    }
}
