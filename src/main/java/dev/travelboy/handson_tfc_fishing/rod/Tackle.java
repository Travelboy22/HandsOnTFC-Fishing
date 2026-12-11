package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/**
 * What goes on the rod's four tackle slots ({@link RodTackle}): our hooks, the baits of our tag, the lines of our tag (string
 * itself is the plain line) and the floats of our tag.
 */
public final class Tackle {
    public static final TagKey<Item> LINES = ItemTags.create(HandsOnFishing.id("lines"));
    public static final TagKey<Item> FLOATS = ItemTags.create(HandsOnFishing.id("floats"));
    public static final TagKey<Item> BAITS = ItemTags.create(HandsOnFishing.id("baits"));
    /** How much quicker a fish comes to a bait of our tag. */
    private static final int BAIT_LURE = 1;

    private Tackle() {
    }

    /** The hook a stack is, {@link HookKind#NONE} when it is none. */
    public static HookKind hook(ItemStack stack) {
        if (stack.isEmpty()) {
            return HookKind.NONE;
        }
        if (stack.getItem() instanceof HookItem hook) {
            return hook.kind();
        }
        return HookKind.NONE;
    }

    public static boolean isHook(ItemStack stack) {
        return !hook(stack).isNone();
    }

    /** A bait of our tag. */
    public static boolean isBait(ItemStack stack) {
        return !stack.isEmpty() && stack.is(BAITS);
    }

    /** How much quicker a fish comes to this bait. */
    public static int baitLure(ItemStack bait) {
        return isBait(bait) ? BAIT_LURE : 0;
    }

    public static boolean isLine(ItemStack stack) {
        return !stack.isEmpty() && stack.is(LINES);
    }

    public static boolean isBobber(ItemStack stack) {
        return !stack.isEmpty() && stack.is(FLOATS);
    }

    /** Whether {@code stack} is the kind of part {@code slot} takes. */
    public static boolean fits(int slot, ItemStack stack) {
        return switch (slot) {
            case RodTackle.HOOK -> isHook(stack);
            case RodTackle.BAIT -> isBait(stack);
            case RodTackle.LINE -> isLine(stack);
            case RodTackle.BOBBER -> isBobber(stack);
            default -> false;
        };
    }
}
