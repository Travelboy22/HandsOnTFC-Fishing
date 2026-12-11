package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.world.item.ItemStack;


/**
 * A float of the mod's own shape, put on the rod's bobber slot. Its colour dyes its painted zone;
 * the rest keeps its own colours.
 */
public final class FloatItem extends DyedTackleItem {
    /** The float any other bobber shows: the classic. */
    public static final String DEFAULT_KIND = "aquaculture";

    private final String kind;

    /** {@code kind}: its models' name, {@code item/rod/float/<kind>}. */
    public FloatItem(Properties properties, String kind, int defaultColor) {
        super(properties, defaultColor);
        this.kind = kind;
    }

    public String kind() {
        return kind;
    }

    /** The float models' name of a bobber stack: ours by kind, any other the classic. */
    public static String kindOf(ItemStack bobber) {
        if (bobber.getItem() instanceof FloatItem item) {
            return item.kind;
        }
        return DEFAULT_KIND;
    }
}
