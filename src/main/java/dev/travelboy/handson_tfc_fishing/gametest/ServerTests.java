package dev.travelboy.handson_tfc_fishing.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.tfc.CatchTable;
import dev.travelboy.handson_tfc_fishing.tfc.WaterType;

/**
 * Server-side checks for the dev game-test server ({@code ./gradlew runGameTestServer}): the TFC catch table loaded, and TFC's salt
 * and river water count as water to fish in. Only registered when game tests for this mod are enabled.
 */
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
public final class ServerTests {
    private ServerTests() {
    }

    public static void register(RegisterGameTestsEvent event) {
        event.register(ServerTests.class);
        event.register(LogicTests.class);
    }

    @GameTest(template = "empty", templateNamespace = HandsOnFishing.MOD_ID)
    public static void catchTableLoaded(GameTestHelper helper) {
        helper.assertTrue(CatchTable.entries().size() >= 19, "TFC catch table has " + CatchTable.entries().size() + " entries");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = HandsOnFishing.MOD_ID)
    public static void tfcWaterIsFishingWater(GameTestHelper helper) {
        for (String id : new String[]{"tfc:salt_water", "tfc:river_water", "minecraft:water"}) {
            Fluid fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(id));
            helper.assertTrue(WaterType.isWater(fluid.defaultFluidState()), id + " is not fishing water");
        }
        helper.succeed();
    }
}
