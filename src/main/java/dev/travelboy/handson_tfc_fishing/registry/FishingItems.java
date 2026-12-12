package dev.travelboy.handson_tfc_fishing.registry;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import dev.travelboy.handson_tfc_fishing.rod.RodTackle;
import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.look.DyeRamps;
import dev.travelboy.handson_tfc_fishing.look.LineStyle;
import dev.travelboy.handson_tfc_fishing.look.RodMaterial;
import dev.travelboy.handson_tfc_fishing.rod.FloatItem;
import dev.travelboy.handson_tfc_fishing.rod.HookItem;
import dev.travelboy.handson_tfc_fishing.rod.HookKind;
import dev.travelboy.handson_tfc_fishing.rod.LineItem;
import dev.travelboy.handson_tfc_fishing.rod.RodData;
import dev.travelboy.handson_tfc_fishing.rod.RodItem;
import dev.travelboy.handson_tfc_fishing.rod.SpoonItem;

import java.util.List;

/** The mod's items: the pole (crafted bare) and the parts put on it: the cork float and the bone hook; and the journal. */
public final class FishingItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, HandsOnFishing.MOD_ID);

    public static final DeferredHolder<Item, RodItem> ROD = ITEMS.register("rod", () -> new RodItem(new Item.Properties()));
    /** The angler's journal: used, it opens before the eyes with every fish, where and on what it bites, and the angler's goals. */
    public static final DeferredHolder<Item, Item> JOURNAL = ITEMS.register("angler_journal", () -> new Item(new Item.Properties().stacksTo(1)));
    /**
     * A Roman pole has no reel, no ring guides and no metal lure: the line is tied to its tip, a plain cork float rides on it and
     * the hook is bone or a TFC metal hook. The reel, line, float and spoon lists stay for the code that reads them.
     */
    public static final DeferredHolder<Item, FloatItem> CORK_FLOAT = ITEMS.register("cork_float",
            () -> new FloatItem(new Item.Properties().stacksTo(16), "cork", DyeRamps.CORK_CAP));

    /** A lidded wicker basket on a strap that carries the angler's hooks, bait, lines and floats, nine places of them. */
    public static final DeferredHolder<Item, dev.travelboy.handson_tfc_fishing.basket.TackleBasketItem> TACKLE_BASKET = ITEMS.register(
            "tackle_basket", () -> new dev.travelboy.handson_tfc_fishing.basket.TackleBasketItem(
                    dev.travelboy.handson_tfc_fishing.basket.TackleBaskets.BLOCK.get(), new Item.Properties().stacksTo(1)
                    .component(net.minecraft.core.component.DataComponents.CONTAINER,
                            net.minecraft.world.item.component.ItemContainerContents.EMPTY)));

    /** The first pole's hook, before any metal. Metal hooks are TFC's own forged fish hooks. */
    public static final DeferredHolder<Item, HookItem> BONE_HOOK = hook(HookKind.BONE);

    /** No reels: Roman poles have none. */
    public static final List<DeferredHolder<Item, Item>> REEL_ITEMS = List.of();
    /** No lines of our own: any {@code #c:strings} (TFC wool yarn, a pack's linen or horsehair) is the line. */
    public static final List<DeferredHolder<Item, LineItem>> LINES = List.of();
    public static final List<DeferredHolder<Item, FloatItem>> FLOATS = List.of(CORK_FLOAT);
    /** No metal spoons: lures came long after Rome. */
    public static final List<DeferredHolder<Item, SpoonItem>> SPOONS = List.of();
    public static final List<DeferredHolder<Item, HookItem>> HOOKS = List.of(BONE_HOOK);

    /** What goes on the rod's reel seat. */
    public static final TagKey<Item> REELS = ItemTags.create(HandsOnFishing.id("reels"));

    private FishingItems() {
    }

    /** A reel, {@code <kind>_reel}: its models are {@code item/rod/reel/<kind>}. */
    private static DeferredHolder<Item, Item> reel(String kind) {
        return ITEMS.register(kind + "_reel", () -> new Item(new Item.Properties().stacksTo(16)));
    }

    private static DeferredHolder<Item, LineItem> line(String kind, LineStyle style, DyeColor color) {
        return ITEMS.register(kind + "_line", () -> new LineItem(new Item.Properties().stacksTo(16), style, DyeRamps.dyeColor(color)));
    }

    /** A float, {@code <kind>_float}, undyed in one dye's colour: its models are {@code item/rod/float/<kind>}. */
    private static DeferredHolder<Item, FloatItem> floatOf(String kind, DyeColor color) {
        return ITEMS.register(kind + "_float", () -> new FloatItem(new Item.Properties().stacksTo(16), kind, DyeRamps.dyeColor(color)));
    }

    /** A hook, {@code <name>_hook}: on the rod it is drawn as {@code item/rod/hook/<name>}. */
    private static DeferredHolder<Item, HookItem> hook(HookKind kind) {
        return ITEMS.register(kind.name() + "_hook", () -> new HookItem(new Item.Properties().stacksTo(16), kind));
    }

    /** A spoon, {@code <metal>_spoon}, painted in one dye's colour until dyed: its models are {@code item/rod/lure/<metal>_spoon}. */
    private static DeferredHolder<Item, SpoonItem> spoon(String metal, DyeColor color) {
        return ITEMS.register(metal + "_spoon", () -> new SpoonItem(new Item.Properties().stacksTo(16), metal, DyeRamps.dyeColor(color)));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        // 1.21.1: a rod's slots as an item handler, for whatever asks a stack for one.
        modBus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) -> event.registerItem(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ITEM, (stack, context) -> RodTackle.slots(stack), ROD.get()));
        FishingTab.register(modBus, () -> new ItemStack(ROD.get()), FishingItems::fillTab);
    }

    /** A bare blank of every material there is (creative players skip the installing), then the parts. */
    private static void fillTab(CreativeModeTab.Output output) {
        for (RodMaterial material : RodMaterial.values()) {
            ItemStack blank = new ItemStack(ROD.get());
            if (material != RodMaterial.WOODEN) {
                RodData.setMaterial(blank, material);
            }
            output.accept(blank);
        }
        REEL_ITEMS.forEach(reel -> output.accept(reel.get()));
        LINES.forEach(line -> output.accept(line.get()));
        FLOATS.forEach(item -> output.accept(item.get()));
        HOOKS.forEach(hook -> output.accept(hook.get()));
        SPOONS.forEach(item -> output.accept(item.get()));
        output.accept(TACKLE_BASKET.get());
        output.accept(JOURNAL.get());
    }
}
