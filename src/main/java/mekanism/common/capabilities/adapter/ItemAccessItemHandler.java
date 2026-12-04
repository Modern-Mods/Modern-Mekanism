package mekanism.common.capabilities.adapter;

import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Item capability of an item, backed by a legacy handler that mutates the stack it is created for. All changes go through the {@link ItemAccess}.
 */
public class ItemAccessItemHandler implements ResourceHandler<ItemResource>, IItemAccessBridge<IItemHandler> {

    private final ItemAccess access;
    private final Function<ItemStack, ? extends IItemHandler> factory;

    public ItemAccessItemHandler(ItemAccess access, Function<ItemStack, ? extends IItemHandler> factory) {
        this.access = access;
        this.factory = factory;
    }

    @Override
    public IItemHandler createFor(ItemStack stack) {
        return factory.apply(stack);
    }

    private IItemHandler current(ItemStack stack) {
        IItemHandler handler = stack.isEmpty() ? null : factory.apply(stack);
        if (handler == null) {
            throw new IllegalStateException("No item handler for " + stack);
        }
        return handler;
    }

    private ItemStack copyStack() {
        return access.getAmount() == 0 ? ItemStack.EMPTY : access.getResource().toStack();
    }

    @Override
    public int size() {
        ItemStack stack = copyStack();
        return stack.isEmpty() ? 0 : current(stack).getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(current(copyStack()).getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return current(copyStack()).getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return current(copyStack()).getSlotLimit(index);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return current(copyStack()).isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        ItemStack stack = copyStack();
        if (stack.isEmpty() || amount == 0) {
            return 0;
        }
        int moved = amount - current(stack).insertItem(index, resource.toStack(amount), false).getCount();
        return moved > 0 && access.exchange(ItemResource.of(stack), 1, transaction) == 1 ? moved : 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        ItemStack stack = copyStack();
        if (stack.isEmpty() || amount == 0) {
            return 0;
        }
        IItemHandler handler = current(stack);
        if (!resource.matches(handler.getStackInSlot(index))) {
            return 0;
        }
        int moved = handler.extractItem(index, amount, false).getCount();
        return moved > 0 && access.exchange(ItemResource.of(stack), 1, transaction) == 1 ? moved : 0;
    }
}
