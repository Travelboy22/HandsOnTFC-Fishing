package dev.travelboy.handson_tfc_fishing.basket;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;
import dev.travelboy.handson_tfc_fishing.rod.Tackle;

import java.util.List;

/**
 * A small lidded wicker basket on a strap, as Roman anglers carried their tackle: used, it opens to nine places for hooks, bait,
 * lines and floats, and nothing else. What it holds is kept on the stack ({@link DataComponents#CONTAINER}). Sneaking, it is set
 * down on the block looked at ({@link TackleBasketBlock}), keeping what it holds.
 */
public class TackleBasketItem extends BlockItem {
    public static final int SIZE = 9;
    /** Anything else a pack wants carried in the basket, beside hooks, bait, lines and floats. */
    public static final TagKey<Item> HOLDS = ItemTags.create(HandsOnFishing.id("tackle_basket_holds"));
    /** Lines of the tooltip that name what is inside; more are counted. */
    private static final int TOOLTIP_LINES = 5;

    public TackleBasketItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** Set down only while sneaking; otherwise a use on a block opens the basket, as a use in the air does. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    /** Whether {@code stack} may go in a tackle basket: fishing tackle, never another basket. */
    public static boolean holds(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof TackleBasketItem) {
            return false;
        }
        return Tackle.isHook(stack) || Tackle.isBait(stack) || stack.is(Tackle.LINES) || stack.is(Tackle.FLOATS) || stack.is(HOLDS);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack basket = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
            server.openMenu(new SimpleMenuProvider((id, inventory, opener) -> new TackleBasketMenu(id, inventory, slot),
                    basket.getHoverName()), buffer -> buffer.writeVarInt(slot));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS,
                    0.5F, 1.2F);
        }
        return InteractionResultHolder.sidedSuccess(basket, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        List<ItemStack> inside = contents.stream().filter(item -> !item.isEmpty()).toList();
        if (inside.isEmpty()) {
            tooltip.add(Component.translatable("item." + HandsOnFishing.MOD_ID + ".tackle_basket.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        for (int i = 0; i < Math.min(TOOLTIP_LINES, inside.size()); i++) {
            ItemStack item = inside.get(i);
            tooltip.add(Component.translatable("item." + HandsOnFishing.MOD_ID + ".tackle_basket.line", item.getCount(), item.getHoverName())
                    .withStyle(ChatFormatting.GRAY));
        }
        if (inside.size() > TOOLTIP_LINES) {
            tooltip.add(Component.translatable("item." + HandsOnFishing.MOD_ID + ".tackle_basket.more", inside.size() - TOOLTIP_LINES)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    /** A basket burnt or lost as an item spills what it held, as a bundle does. */
    @Override
    public void onDestroyed(ItemEntity entity) {
        ItemContainerContents contents = entity.getItem().get(DataComponents.CONTAINER);
        if (contents != null) {
            entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            ItemUtils.onContainerDestroyed(entity, contents.nonEmptyItemsCopy());
        }
    }
}
