package dev.travelboy.handson_tfc_fishing.look;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * What a pole is made of, each drawn as {@code item/rod/body/<name>}: a Roman fishing pole is wood, its line tied to the tip. The
 * crafted pole is plain twigs; bound along its length with cord it holds more; a seasoned pole of strong lumber (ash, hickory,
 * chestnut, oak) holds the big fish. Each also names the rods it stands for when retired: vanilla's for the plain pole, TFC's
 * copper and bronze rods for the bound pole, TFC's iron and steel rods for the seasoned pole.
 */
public enum RodMaterial {
    WOODEN("wooden", "minecraft:fishing_rod"),
    BOUND("bound", "tfc:metal/fishing_rod/copper", "tfc:metal/fishing_rod/bronze", "tfc:metal/fishing_rod/bismuth_bronze",
            "tfc:metal/fishing_rod/black_bronze"),
    SEASONED("seasoned", "tfc:metal/fishing_rod/wrought_iron", "tfc:metal/fishing_rod/steel", "tfc:metal/fishing_rod/black_steel",
            "tfc:metal/fishing_rod/red_steel", "tfc:metal/fishing_rod/blue_steel");

    private final String modelName;
    private final List<ResourceLocation> items;

    RodMaterial(String modelName, String... items) {
        this.modelName = modelName;
        this.items = java.util.Arrays.stream(items).map(ResourceLocation::parse).toList();
    }

    /** The name its models go by: {@code item/rod/body/<name>}. */
    public String modelName() {
        return modelName;
    }

    /** The main retired rod item of this material (vanilla's for wood, TFC's for a metal). */
    public ResourceLocation item() {
        return items.get(0);
    }

    /** Every retired rod item of this material. */
    public List<ResourceLocation> items() {
        return items;
    }

    /** Whether a retired rod of this material keeps tackle of its own (a hook, bait): TFC's rods do, vanilla's not. */
    public boolean hasTackle() {
        return this != WOODEN;
    }

    /** The material of a retired rod item; null for any other item. */
    @Nullable
    public static RodMaterial of(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        for (RodMaterial material : values()) {
            if (material.items.contains(id)) {
                return material;
            }
        }
        return null;
    }

    /** The material of this model name; null for none. */
    @Nullable
    public static RodMaterial byName(String name) {
        for (RodMaterial material : values()) {
            if (material.modelName.equals(name)) {
                return material;
            }
        }
        return null;
    }
}
