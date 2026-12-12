package dev.travelboy.handson_tfc_fishing.basket;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/** The tackle basket set down on the ground: its block and the block entity that keeps what it holds. */
public final class TackleBaskets {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HandsOnFishing.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,
            HandsOnFishing.MOD_ID);

    public static final DeferredBlock<TackleBasketBlock> BLOCK = BLOCKS.register("tackle_basket",
            () -> new TackleBasketBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.SCAFFOLDING)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TackleBasketBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register(
            "tackle_basket", () -> BlockEntityType.Builder.of(TackleBasketBlockEntity::new, BLOCK.get()).build(null));

    private TackleBaskets() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
