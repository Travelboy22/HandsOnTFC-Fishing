package dev.travelboy.handson_tfc_fishing.tfc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import com.mojang.authlib.GameProfile;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import net.dries007.tfc.client.overworld.SolarCalculator;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.entities.Fauna;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.Month;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.world.placement.ClimatePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.tackle.CatchRoll;

/**
 * What bites where: the {@link CatchTable} read for one spot.
 *
 * <p>An entry fits a spot when its method, water type, depth, climate and bait all fit. Climate follows TFC's own spawn rules
 * for its fish ({@code ClimatePlacement}): the yearly average temperature, and groundwater, or plain average rainfall when the
 * fauna says {@code ignore_rivers}. Months are checked by hemisphere, as TFC's {@code Faunas} does; out of season an entry keeps
 * {@link Config#offSeasonMultiplier} of its weight. This is the same check as Firma Nets', so a fish is caught by rod and net in
 * the same places.
 */
public final class TfcCatch {
    /** Who lands a fish whose item comes from its loot table: TFC fish drop only to a player's kill. */
    private static final GameProfile ANGLER = new GameProfile(UUID.fromString("0c6e2f4a-7b1d-4c39-9a52-3f8e1d6b2a70"), "[Hands-On TFC Fishing]");
    /** This mod's method in the shared table. */
    public static final String ROD = "rod";
    /** How far down the water under a float is measured. */
    public static final int DEPTH_LIMIT = 64;

    private TfcCatch() {
    }

    /** A rolled catch: the entry, the item landed, and the live fish that stands for it (null when the entry has none). */
    public record Rolled(CatchEntry entry, ItemStack item, @Nullable EntityType<?> entity) {
    }

    /**
     * One roll of the table at a float: the entries that fit the spot, weighed, of the kinds {@code takes} (by their landed
     * item), with the bait on the hook. Null when nothing fits.
     */
    @Nullable
    public static Rolled roll(ServerLevel level, BlockPos pos, BaitTier bait, Predicate<Item> takes, RandomSource random) {
        return roll(level, pos, bait, true, takes, random);
    }

    /**
     * A fish that lives at this water, whatever the bait: what the lively water stocks ({@code LakeFish}), so the fish seen are
     * the fish caught. Null when nothing of the table lives here.
     */
    @Nullable
    public static Rolled living(ServerLevel level, BlockPos pos, RandomSource random) {
        return roll(level, pos, BaitTier.LARGE, false, kind -> true, random);
    }

    @Nullable
    private static Rolled roll(ServerLevel level, BlockPos pos, BaitTier bait, boolean baited, Predicate<Item> takes, RandomSource random) {
        WaterType water = WaterType.at(level, pos);
        if (water == null) {
            return null;
        }
        int depth = WaterType.depthBelow(level, pos, DEPTH_LIMIT);
        Month month = month(level, pos);
        List<CatchEntry> fitting = new ArrayList<>();
        List<Float> weights = new ArrayList<>();
        float total = 0.0F;
        for (Map.Entry<ResourceLocation, CatchEntry> file : CatchTable.entries()) {
            CatchEntry entry = file.getValue();
            if (!bait.draws(entry.baitTier())) {
                continue;
            }
            ItemStack shown = shownItem(entry, level);
            if (shown.isEmpty() || !takes.test(shown.getItem())) {
                continue;
            }
            float weight = weightAt(entry, level, pos, ROD, water, depth, month);
            if (weight > 0.0F && baited && bait == BaitTier.LARGE) {
                weight *= (float) (shown.is(CatchRoll.PREDATORS) ? Config.largeBaitPredatorMultiplier() : 0.5D);
            }
            if (weight > 0.0F) {
                fitting.add(entry);
                weights.add(weight);
                total += weight;
            }
        }
        if (total <= 0.0F) {
            return null;
        }
        float pick = random.nextFloat() * total;
        CatchEntry chosen = fitting.getLast();
        for (int i = 0; i < fitting.size(); i++) {
            pick -= weights.get(i);
            if (pick < 0.0F) {
                chosen = fitting.get(i);
                break;
            }
        }
        if (!inSeason(chosen, month) && random.nextFloat() >= Config.offSeasonMultiplier()) {
            // Out of its season a fish bites only now and then. Scaling weights alone does nothing when every fish of the water
            // shares the season (TFC's freshwater fish all do): the roll would still always give one.
            return null;
        }
        return new Rolled(chosen, shownItem(chosen, level), entityType(chosen));
    }

    /** Whether it is the entry's season: its months, else its fauna's; an entry with neither is always in season. */
    public static boolean inSeason(CatchEntry entry, Month month) {
        @Nullable Fauna fauna = entry.climateFrom().map(Fauna.MANAGER::get).orElse(null);
        List<Month> months = entry.months().orElse(fauna != null ? fauna.months() : List.of());
        return months.isEmpty() || months.contains(month);
    }

    /** The month at a spot, by its hemisphere. */
    public static Month month(Level level, BlockPos pos) {
        boolean north = SolarCalculator.getInNorthernHemisphere(pos, level);
        return Calendars.get(level).getHemispheralCalendarMonthOfYear(north);
    }

    /** The weight an entry has at this spot this month; 0 when it can't be caught here. */
    public static float weightAt(CatchEntry entry, Level level, BlockPos pos, String method, WaterType water, int depth, Month month) {
        if (!entry.allowsMethod(method) || !entry.allowsWater(water)) {
            return 0.0F;
        }
        @Nullable Fauna fauna = entry.climateFrom().map(Fauna.MANAGER::get).orElse(null);
        @Nullable ClimatePlacement climate = fauna != null ? fauna.climate() : null;

        int minDepth = entry.minDepth().orElse(fauna != null ? Math.max(0, fauna.distanceBelowSeaLevel()) : 0);
        int maxDepth = entry.maxDepth().orElse(Integer.MAX_VALUE);
        if (depth < minDepth || depth > maxDepth) {
            return 0.0F;
        }

        float temperature = Climate.getAverageTemperature(level, pos);
        float minT = entry.minTemperature().orElse(climate != null ? climate.getMinTemp() : -Float.MAX_VALUE);
        float maxT = entry.maxTemperature().orElse(climate != null ? climate.getMaxTemp() : Float.MAX_VALUE);
        if (temperature < minT || temperature > maxT) {
            return 0.0F;
        }

        boolean rainfall = climate != null && climate.ignoresRivers() && entry.minGroundwater().isEmpty() && entry.maxGroundwater().isEmpty();
        float wetness = rainfall ? Climate.getAverageRainfall(level, pos) : Climate.getAverageGroundwater(level, pos);
        float minW = entry.minGroundwater().orElse(climate != null ? climate.getMinGroundwater() : -Float.MAX_VALUE);
        float maxW = entry.maxGroundwater().orElse(climate != null ? climate.getMaxGroundwater() : Float.MAX_VALUE);
        if (wetness < minW || wetness > maxW) {
            return 0.0F;
        }

        float weight = entry.weight();
        List<Month> months = entry.months().orElse(fauna != null ? fauna.months() : List.of());
        if (!months.isEmpty() && !months.contains(month)) {
            weight *= (float) Config.offSeasonMultiplier();
        }
        return weight;
    }

    /** The entity type an entry stands for, or null when it names none (or one that doesn't exist). */
    @Nullable
    public static EntityType<?> entityType(CatchEntry entry) {
        return entry.entity().flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional).orElse(null);
    }

    /**
     * The item an entry is caught as, one of it: its result, or else the first drop of its entity's loot table. Its count and
     * freshness are set when the fish is landed.
     */
    public static ItemStack shownItem(CatchEntry entry, Level level) {
        if (entry.result().isPresent()) {
            return entry.result().get().copyWithCount(1);
        }
        EntityType<?> type = entityType(entry);
        if (type == null || !(level instanceof ServerLevel server)) {
            return ItemStack.EMPTY;
        }
        Entity made = type.create(server);
        if (!(made instanceof LivingEntity living)) {
            if (made != null) {
                made.discard();
            }
            return ItemStack.EMPTY;
        }
        List<ItemStack> drops = lootOf(server, living, FakePlayerFactory.get(server, ANGLER));
        made.discard();
        return drops.isEmpty() ? ItemStack.EMPTY : drops.get(0).copyWithCount(1);
    }

    /** The entity that stands for a landed item in the table: the first entry whose result is that item. */
    public static Optional<EntityType<?>> entityFor(Item item) {
        for (Map.Entry<ResourceLocation, CatchEntry> file : CatchTable.entries()) {
            CatchEntry entry = file.getValue();
            if (entry.result().isPresent() && entry.result().get().is(item)) {
                EntityType<?> type = entityType(entry);
                if (type != null) {
                    return Optional.of(type);
                }
            }
        }
        return Optional.empty();
    }

    /** The item a live fish of this type lands as: the first entry naming that entity, or empty when none does. */
    public static ItemStack itemFor(EntityType<?> type, Level level) {
        for (Map.Entry<ResourceLocation, CatchEntry> file : CatchTable.entries()) {
            if (entityType(file.getValue()) == type) {
                return shownItem(file.getValue(), level);
            }
        }
        return ItemStack.EMPTY;
    }

    /** Marks food items as made now, so a landed TFC fish starts fresh and decays from today. */
    public static void freshen(List<ItemStack> items) {
        items.forEach(FoodCapability::setCreatedNow);
    }

    /** Rolls a creature's loot table as a kill by {@code killer} (TFC fish only drop to player kills); a plain roll without one. */
    private static List<ItemStack> lootOf(ServerLevel level, LivingEntity creature, @Nullable Player killer) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(creature.getLootTable());
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, creature.position())
                .withParameter(LootContextParams.THIS_ENTITY, creature)
                .withParameter(LootContextParams.DAMAGE_SOURCE, killer != null ? level.damageSources().playerAttack(killer)
                        : level.damageSources().generic());
        if (killer != null) {
            params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, killer)
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer);
        }
        List<ItemStack> drops = new ArrayList<>(table.getRandomItems(params.create(LootContextParamSets.ENTITY)));
        drops.removeIf(ItemStack::isEmpty);
        return drops;
    }
}
