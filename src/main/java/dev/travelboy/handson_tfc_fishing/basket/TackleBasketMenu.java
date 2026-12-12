package dev.travelboy.handson_tfc_fishing.basket;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.travelboy.handson_tfc_fishing.HandsOnFishing;

/**
 * The open tackle basket: its nine places in a square over the player's inventory. The basket itself stays where it is while
 * open (its slot can't be taken from or swapped), and every change is written back onto it at once.
 */
public class TackleBasketMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, HandsOnFishing.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<TackleBasketMenu>> TYPE = MENUS.register("tackle_basket",
            () -> IMenuTypeExtension.create((id, inventory, buffer) -> new TackleBasketMenu(id, inventory, buffer.readVarInt())));

    private final Inventory inventory;
    /** The player's inventory slot the open basket is in (the off hand's is {@link Inventory#SLOT_OFFHAND}). */
    private final int basketSlot;
    private final SimpleContainer basket = new SimpleContainer(TackleBasketItem.SIZE) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return TackleBasketItem.holds(stack);
        }
    };

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }

    public TackleBasketMenu(int id, Inventory inventory, int basketSlot) {
        super(TYPE.get(), id);
        this.inventory = inventory;
        this.basketSlot = basketSlot;
        NonNullList<ItemStack> items = NonNullList.withSize(TackleBasketItem.SIZE, ItemStack.EMPTY);
        basketStack().getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        for (int i = 0; i < items.size(); i++) {
            basket.setItem(i, items.get(i));
        }
        basket.addListener(this::save);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new Slot(basket, column + row * 3, 62 + column * 18, 17 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return TackleBasketItem.holds(stack);
                    }
                });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(playerSlot(column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(playerSlot(column, 8 + column * 18, 142));
        }
    }

    /** A slot of the player's inventory; the basket's own is held fast. */
    private Slot playerSlot(int index, int x, int y) {
        if (index != basketSlot) {
            return new Slot(inventory, index, x, y);
        }
        return new Slot(inventory, index, x, y) {
            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
    }

    private ItemStack basketStack() {
        return inventory.getItem(basketSlot);
    }

    /** Writes what the basket holds onto its stack. */
    private void save(Container changed) {
        ItemStack stack = basketStack();
        if (stack.getItem() instanceof TackleBasketItem) {
            NonNullList<ItemStack> items = NonNullList.withSize(TackleBasketItem.SIZE, ItemStack.EMPTY);
            for (int i = 0; i < items.size(); i++) {
                items.set(i, basket.getItem(i).copy());
            }
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        }
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        // A number key or the off-hand key would swap the open basket out of its slot.
        if (type == ClickType.SWAP && (button == basketSlot || basketSlot == Inventory.SLOT_OFFHAND && button == 40)) {
            return;
        }
        super.clicked(slot, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int basketEnd = TackleBasketItem.SIZE;
        if (index < basketEnd) {
            if (!moveItemStackTo(stack, basketEnd, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!TackleBasketItem.holds(stack) || !moveItemStackTo(stack, 0, basketEnd, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return basketStack().getItem() instanceof TackleBasketItem;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save(basket);
    }
}
