package dev.travelboy.handson_tfc_fishing.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.dries007.tfc.util.calendar.Month;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import dev.travelboy.handson_tfc_fishing.Config;
import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;
import dev.travelboy.handson_tfc_fishing.rod.BlankMaterials;
import dev.travelboy.handson_tfc_fishing.rod.HookKind;
import dev.travelboy.handson_tfc_fishing.rod.Tackle;
import dev.travelboy.handson_tfc_fishing.tackle.Landing;
import dev.travelboy.handson_tfc_fishing.tfc.BaitTier;
import dev.travelboy.handson_tfc_fishing.tfc.CatchEntry;
import dev.travelboy.handson_tfc_fishing.tfc.TfcCatch;
import dev.travelboy.handson_tfc_fishing.tfc.WaterType;

/**
 * Headless checks of the TFC fishing rules ({@code ./gradlew runGameTestServer}): which entries fit a spot, the season's share,
 * how weight becomes items, bait sizes, hooks and the retired rods' poles. The catch entries here name their climate outright, so
 * the test world's climate does not matter.
 */
@PrefixGameTestTemplate(false)
public final class LogicTests {
    private static final String EMPTY = "empty";

    private LogicTests() {
    }

    private static CatchEntry entry(String json) {
        return CatchEntry.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    /** Water type and depth under a float: a 3-deep fresh pool, then salt water. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void waterTypeAndDepth(GameTestHelper helper) {
        for (int y = 1; y <= 3; y++) {
            helper.setBlock(1, y, 1, Blocks.WATER);
        }
        BlockPos top = helper.absolutePos(new BlockPos(1, 3, 1));
        helper.assertTrue(WaterType.at(helper.getLevel(), top) == WaterType.FRESH, "pool is not fresh: " + WaterType.at(helper.getLevel(), top));
        helper.assertTrue(WaterType.depthBelow(helper.getLevel(), top, 64) == 3, "depth " + WaterType.depthBelow(helper.getLevel(), top, 64));
        helper.setBlock(2, 1, 1, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("tfc:fluid/salt_water")));
        helper.assertTrue(WaterType.at(helper.getLevel(), helper.absolutePos(new BlockPos(2, 1, 1))) == WaterType.SALT, "salt water is not salt");
        helper.succeed();
    }

    /** An entry's weight at a spot: water type, method and depth filter it; outside its months it keeps the config's share. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void catchSelectionAndSeason(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        CatchEntry fresh = entry("{\"weight\":10,\"water\":[\"fresh\"],\"min_temperature\":-100,\"max_temperature\":100,\"months\":[\"may\",\"june\"]}");
        helper.assertTrue(TfcCatch.weightAt(fresh, level, pos, TfcCatch.ROD, WaterType.FRESH, 3, Month.JUNE) == 10.0F, "in season, in its water");
        helper.assertTrue(TfcCatch.weightAt(fresh, level, pos, TfcCatch.ROD, WaterType.SALT, 3, Month.JUNE) == 0.0F, "wrong water");
        float off = TfcCatch.weightAt(fresh, level, pos, TfcCatch.ROD, WaterType.FRESH, 3, Month.JANUARY);
        helper.assertTrue(Math.abs(off - 10.0F * (float) Config.offSeasonMultiplier()) < 1.0E-4F, "out of season weight " + off);
        helper.assertTrue(TfcCatch.inSeason(fresh, Month.JUNE) && !TfcCatch.inSeason(fresh, Month.JANUARY), "season months");
        CatchEntry nets = entry("{\"weight\":10,\"methods\":[\"set_net\",\"cast_net\"]}");
        helper.assertTrue(TfcCatch.weightAt(nets, level, pos, TfcCatch.ROD, WaterType.FRESH, 3, Month.JUNE) == 0.0F, "nets-only entry on a rod");
        CatchEntry deep = entry("{\"weight\":10,\"min_depth\":5}");
        helper.assertTrue(TfcCatch.weightAt(deep, level, pos, TfcCatch.ROD, WaterType.SALT, 3, Month.JUNE) == 0.0F, "too shallow");
        helper.assertTrue(TfcCatch.weightAt(deep, level, pos, TfcCatch.ROD, WaterType.SALT, 6, Month.JUNE) == 10.0F, "deep enough");
        CatchEntry cold = entry("{\"weight\":10,\"max_temperature\":-200}");
        helper.assertTrue(TfcCatch.weightAt(cold, level, pos, TfcCatch.ROD, WaterType.FRESH, 3, Month.JUNE) == 0.0F, "too warm here");
        helper.succeed();
    }

    /** One raw fish per pounds_per_item, at least one, at most max_items_per_fish. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void weightToCount(GameTestHelper helper) {
        double per = Config.poundsPerItem();
        helper.assertTrue(Landing.itemsFor(0.3D) == 1, "a small fish gives one");
        helper.assertTrue(Landing.itemsFor(0.0D) == 1, "an unweighed fish gives one");
        helper.assertTrue(Landing.itemsFor(per * 2.5D) == 2, "2.5 portions give 2");
        helper.assertTrue(Landing.itemsFor(per * 1000.0D) == Config.maxItemsPerFish(), "capped");
        helper.succeed();
    }

    /** TFC's bait tags give the sizes; large draws what small does, not the other way. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void baitTiers(GameTestHelper helper) {
        helper.assertTrue(BaitTier.of(item("tfc:seeds/wheat")) == BaitTier.SMALL, "seeds are small bait");
        helper.assertTrue(BaitTier.of(item("tfc:food/cod")) == BaitTier.LARGE, "raw fish is large bait");
        helper.assertTrue(BaitTier.of(ItemStack.EMPTY) == BaitTier.NONE, "no bait");
        helper.assertTrue(BaitTier.LARGE.draws(BaitTier.SMALL) && !BaitTier.SMALL.draws(BaitTier.LARGE), "tier order");
        helper.assertTrue(Tackle.isBait(item("tfc:seeds/wheat")) && Tackle.isBait(item("tfc:food/cod")), "TFC baits fit the bait slot");
        helper.assertTrue(item("tfc:metal/fish_hook/wrought_iron").is(BaitTier.HOLDS_LARGE_BAIT), "wrought iron hook holds large bait");
        helper.assertTrue(!item("tfc:metal/fish_hook/bronze").is(BaitTier.HOLDS_LARGE_BAIT), "bronze hook does not");
        helper.succeed();
    }

    /** TFC's forged hooks go on the pole, their strike window widening with the metal. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void hookTiers(GameTestHelper helper) {
        int last = 0;
        for (String metal : new String[]{"copper", "bronze", "wrought_iron", "steel", "black_steel", "blue_steel"}) {
            HookKind kind = Tackle.hook(item("tfc:metal/fish_hook/" + metal));
            helper.assertTrue(kind.name().equals("tfc_" + metal), metal + " hook is " + kind.name());
            helper.assertTrue(kind.minCatchable() >= last, metal + " window shrank");
            last = kind.minCatchable();
        }
        helper.assertTrue(Tackle.isHook(item("handson_tfc_fishing:bone_hook")), "bone hook");
        helper.assertTrue(!Tackle.isHook(item("minecraft:stick")), "a stick is no hook");
        helper.succeed();
    }

    /** The poles: twigs, then bound with jute, then seasoned lumber; TFC's rods map onto them when retired. */
    @GameTest(template = EMPTY, templateNamespace = HandsOnFishing.MOD_ID)
    public static void polesAndRetiredRods(GameTestHelper helper) {
        helper.assertTrue(BlankMaterials.installedBy(item("tfc:jute_fiber")) == RodMaterial.BOUND, "jute binds a pole");
        helper.assertTrue(BlankMaterials.installedBy(item("tfc:wood/lumber/ash")) == RodMaterial.SEASONED, "ash lumber seasons a pole");
        helper.assertTrue(BlankMaterials.takes(RodMaterial.WOODEN, RodMaterial.BOUND) && BlankMaterials.takes(RodMaterial.BOUND, RodMaterial.SEASONED)
                && !BlankMaterials.takes(RodMaterial.SEASONED, RodMaterial.BOUND), "a pole only gets better");
        helper.assertTrue(RodMaterial.of(item("tfc:metal/fishing_rod/bismuth_bronze").getItem()) == RodMaterial.BOUND, "bronze rod maps to bound");
        helper.assertTrue(RodMaterial.of(item("tfc:metal/fishing_rod/steel").getItem()) == RodMaterial.SEASONED, "steel rod maps to seasoned");
        helper.succeed();
    }
}
