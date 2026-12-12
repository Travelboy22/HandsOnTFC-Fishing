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
 * The open tackle basket: its nine places in a square over the player's inventory. A basket in hand stays where it is while
 * open (its slot can't be taken from or swapped), and every change is written back onto it at once. A basket set on the ground
 * opens its block entity's places.
 */
public class TackleBasketMenu extends AbstractContainerMenu {
    /** The slot sent for a basket set on the ground, not in the player's inventory. */
    public static final int ON_GROUND = -1;
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, HandsOnFishing.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<TackleBasketMenu>> TYPE = MENUS.register("tackle_basket",
            () -> IMenuTypeExtension.create((id, inventory, buffer) -> {
                int slot = buffer.readVarInt();
                return slot == ON_GROUND ? new TackleBasketMenu(id, inventory, filtered()) : new TackleBasketMenu(id, inventory, slot);
            }));

    private final Inventory inventory;
    /** The player's inventory slot the open basket is in (the off hand's is {@link Inventory#SLOT_OFFHAND}), or {@link #ON_GROUND}. */
    private final int basketSlot;
    private final Container basket;

    /** Nine places that take only what a basket holds. */
    private static SimpleContainer filtered() {
        return new SimpleContainer(TackleBasketItem.SIZE) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return TackleBasketItem.holds(stack);
            }
        };
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }

    /** A basket in the player's inventory slot {@code basketSlot}. */
    public TackleBasketMenu(int id, Inventory inventory, int basketSlot) {
        this(id, inventory, basketSlot, inHand(inventory, basketSlot));
    }

    /** A basket set on the ground: {@code basket} is its block entity (on the client, a stand-in the server fills). */
    public TackleBasketMenu(int id, Inventory inventory, Container basket) {
        this(id, inventory, ON_GROUND, basket);
    }

    private static SimpleContainer inHand(Inventory inventory, int basketSlot) {
        SimpleContainer basket = filtered();
        NonNullList<ItemStack> items = NonNullList.withSize(TackleBasketItem.SIZE, ItemStack.EMPTY);
        inventory.getItem(basketSlot).getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        for (int i = 0; i < items.size(); i++) {
            basket.setItem(i, items.get(i));
        }
        return basket;
    }

    private TackleBasketMenu(int id, Inventory inventory, int basketSlot, Container basket) {
        super(TYPE.get(), id);
        this.inventory = inventory;
        this.basketSlot = basketSlot;
        this.basket = basket;
        if (basket instanceof SimpleContainer simple && basketSlot != ON_GROUND) {
            simple.addListener(this::save);
        }
        basket.startOpen(inventory.player);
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
        return basketSlot == ON_GROUND ? ItemStack.EMPTY : inventory.getItem(basketSlot);
    }

    /** Writes what the basket holds onto its stack. */
    private void save(Container changed) {
        if (basketSlot == ON_GROUND) {
            return;
        }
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
        if (basketSlot != ON_GROUND && type == ClickType.SWAP && (button == basketSlot || basketSlot == Inventory.SLOT_OFFHAND && button == 40)) {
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
        if (basketSlot == ON_GROUND) {
            return basket.stillValid(player);
        }
        return basketStack().getItem() instanceof TackleBasketItem;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        basket.stopOpen(player);
        save(basket);
    }
}
