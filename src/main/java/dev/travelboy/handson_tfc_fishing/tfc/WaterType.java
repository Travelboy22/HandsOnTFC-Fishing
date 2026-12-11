package dev.travelboy.handson_tfc_fishing.tfc;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/**
 * The kinds of water a catch entry names, and what counts as water to fish in at all.
 *
 * <p>TFC's salt water and river water are not in {@code #minecraft:water}, so the original mod treated the sea as no water: the
 * float sank. Every water check of the float goes through {@link #isWater} instead, which takes {@code #minecraft:water} and the
 * fluid tag {@code #handson_tfc_fishing:fishing_water} (TFC's salt and river water by default).
 *
 * <p>Salt is TFC's salt water; river is fresh water in TFC's {@code river} biome or beside TFC's flowing river water; any other
 * water is fresh (lakes, ponds). This is the same rule as Firma Nets.
 */
public enum WaterType implements StringRepresentable {
    FRESH, RIVER, SALT;

    public static final Codec<WaterType> CODEC = StringRepresentable.fromEnum(WaterType::values);
    /** What counts as a fish when landed or weighed: vanilla's fish, TFC's raw fish and anything a pack adds. */
    public static final TagKey<net.minecraft.world.item.Item> FISHES = net.minecraft.tags.ItemTags.create(HandsOnFishing.id("fishes"));
    /** Fluids besides {@code #minecraft:water} that a float floats on and fish live in. */
    public static final TagKey<Fluid> FISHING_WATER = FluidTags.create(HandsOnFishing.id("fishing_water"));

    private static final ResourceLocation SALT_WATER = ResourceLocation.fromNamespaceAndPath("tfc", "salt_water");
    private static final ResourceLocation RIVER_WATER = ResourceLocation.fromNamespaceAndPath("tfc", "river_water");
    private static final ResourceKey<Biome> RIVER_BIOME = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("tfc", "river"));

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Whether a fluid is water to fish in: vanilla's water tag, or ours. */
    public static boolean isWater(FluidState fluid) {
        return !fluid.isEmpty() && fluid.is(FISHING_WATER);
    }

    /** The water type at {@code pos}, or null when there is no water there. */
    @Nullable
    public static WaterType at(Level level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        if (!isWater(fluid)) {
            return null;
        }
        if (isFluid(fluid.getType(), SALT_WATER)) {
            return SALT;
        }
        if (isFluid(fluid.getType(), RIVER_WATER) || level.getBiome(pos).is(RIVER_BIOME)) {
            return RIVER;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int i = 1; i <= 2; i++) {
                if (isFluid(level.getFluidState(pos.relative(direction, i)).getType(), RIVER_WATER)) {
                    return RIVER;
                }
            }
        }
        return FRESH;
    }

    private static boolean isFluid(Fluid fluid, ResourceLocation id) {
        ResourceLocation key = BuiltInRegistries.FLUID.getKey(fluid);
        // TFC registers each fluid as <id> and flowing_<id>.
        return key.getNamespace().equals(id.getNamespace())
                && (key.getPath().equals(id.getPath()) || key.getPath().equals("flowing_" + id.getPath()));
    }

    /** Water blocks straight down from {@code pos} (counting pos), up to {@code max}: how deep the water under a float is. */
    public static int depthBelow(Level level, BlockPos pos, int max) {
        int depth = 0;
        BlockPos.MutableBlockPos at = pos.mutable();
        while (depth < max && isWater(level.getFluidState(at))) {
            depth++;
            at.move(Direction.DOWN);
        }
        return depth;
    }
}
