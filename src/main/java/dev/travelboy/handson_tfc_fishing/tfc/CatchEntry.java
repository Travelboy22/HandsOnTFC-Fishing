package dev.travelboy.handson_tfc_fishing.tfc;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.dries007.tfc.util.calendar.Month;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * One entry of the TFC catch table ({@code data/<namespace>/tfc_catch/<name>.json}). The format is shared with Firma Nets
 * ("format v2"): both mods read every namespace's {@code tfc_catch} folder and skip the {@code methods} they don't have. This
 * mod's method is {@code rod}.
 *
 * <pre>{@code
 * {
 *   "entity": "tfc:salmon",              // the live fish led to the hook (and whose loot table is rolled without a result)
 *   "result": {"id": "tfc:food/salmon"}, // the item landed; without it, the entity's loot table as a player kill
 *   "weight": 10,
 *   "water": ["fresh", "river"],        // optional, default all: fresh, river, salt
 *   "climate_from": "tfc:salmon",        // optional: the TFC fauna whose temperature, rainfall, months and depth apply
 *   "min_temperature": -8, "max_temperature": 12,   // optional, override climate_from (TFC yearly average, C)
 *   "min_groundwater": 250, "max_groundwater": 500, // optional, override climate_from
 *   "months": ["may", "june"],           // optional, override climate_from; missing = the fauna's, or all year
 *   "min_depth": 0, "max_depth": 64,     // optional: water blocks under the float
 *   "bait": "small",                     // the least bait that draws it: none, small or large (default none)
 *   "methods": ["rod"]                   // optional, default all
 * }
 * }</pre>
 */
public record CatchEntry(
        Optional<ResourceLocation> entity,
        Optional<ItemStack> result,
        int weight,
        List<WaterType> water,
        Optional<ResourceLocation> climateFrom,
        Optional<Float> minTemperature,
        Optional<Float> maxTemperature,
        Optional<Float> minGroundwater,
        Optional<Float> maxGroundwater,
        Optional<List<Month>> months,
        Optional<Integer> minDepth,
        Optional<Integer> maxDepth,
        String bait,
        List<String> methods
) {
    public static final Codec<CatchEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.optionalFieldOf("entity").forGetter(CatchEntry::entity),
            ItemStack.CODEC.optionalFieldOf("result").forGetter(CatchEntry::result),
            Codec.INT.optionalFieldOf("weight", 10).forGetter(CatchEntry::weight),
            WaterType.CODEC.listOf().optionalFieldOf("water", List.of()).forGetter(CatchEntry::water),
            ResourceLocation.CODEC.optionalFieldOf("climate_from").forGetter(CatchEntry::climateFrom),
            Codec.FLOAT.optionalFieldOf("min_temperature").forGetter(CatchEntry::minTemperature),
            Codec.FLOAT.optionalFieldOf("max_temperature").forGetter(CatchEntry::maxTemperature),
            Codec.FLOAT.optionalFieldOf("min_groundwater").forGetter(CatchEntry::minGroundwater),
            Codec.FLOAT.optionalFieldOf("max_groundwater").forGetter(CatchEntry::maxGroundwater),
            Month.CODEC.listOf().optionalFieldOf("months").forGetter(CatchEntry::months),
            Codec.INT.optionalFieldOf("min_depth").forGetter(CatchEntry::minDepth),
            Codec.INT.optionalFieldOf("max_depth").forGetter(CatchEntry::maxDepth),
            Codec.STRING.optionalFieldOf("bait", "none").forGetter(CatchEntry::bait),
            Codec.STRING.listOf().optionalFieldOf("methods", List.of()).forGetter(CatchEntry::methods)
    ).apply(i, CatchEntry::new));

    public boolean allowsMethod(String method) {
        return methods.isEmpty() || methods.contains(method);
    }

    public boolean allowsWater(WaterType type) {
        return water.isEmpty() || water.contains(type);
    }

    /** The least bait that draws this fish. */
    public BaitTier baitTier() {
        return BaitTier.byName(bait);
    }
}
