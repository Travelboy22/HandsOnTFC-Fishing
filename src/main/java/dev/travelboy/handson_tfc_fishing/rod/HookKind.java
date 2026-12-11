package dev.travelboy.handson_tfc_fishing.rod;

import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

/**
 * What a hook does to the fishing beyond its stats.
 *
 * @param name          the hook's models' name, {@code item/rod/hook/<name>}
 * @param doubleCatch   the chance that a second catch comes up with the first
 * @param minCatchable  the shortest strike window in ticks; 0 with {@code maxCatchable}: the usual window
 * @param maxCatchable  the longest strike window in ticks
 * @param catchSound    the sound rung at the take, null without one
 */
public record HookKind(String name, double doubleCatch, int minCatchable, int maxCatchable, @Nullable SoundEvent catchSound) {
    /** No hook on: the empty one, also while a spoon takes the line's end. */
    public static final HookKind NONE = new HookKind("", 0.0D, 0, 0, null);
    /** Ours: the first rod's, made from a bone and flint before any metal. */
    public static final HookKind BONE = plain("bone");
    /** TFC's own forged hooks ({@code tfc:metal/fish_hook/<metal>}), from copper up: better metal gives a longer strike window. */
    public static final java.util.List<String> TFC_METALS = java.util.List.of("copper", "bronze", "bismuth_bronze", "black_bronze",
            "wrought_iron", "steel", "black_steel", "red_steel", "blue_steel");

    /** TFC's hook of {@code metal}: drawn as {@code item/rod/hook/tfc_<metal>}, its window wider the better the metal. */
    public static HookKind tfc(String metal) {
        int rank = switch (metal) {
            case "copper" -> 0;
            case "bronze", "bismuth_bronze", "black_bronze" -> 1;
            case "wrought_iron" -> 2;
            case "steel" -> 3;
            case "black_steel" -> 4;
            default -> 5;
        };
        return new HookKind("tfc_" + metal, 0.0D, 22 + 2 * rank, 40 + 2 * rank, null);
    }

    private static HookKind plain(String name) {
        return new HookKind(name, 0.0D, 0, 0, null);
    }

    public boolean isNone() {
        return name.isEmpty();
    }
}
