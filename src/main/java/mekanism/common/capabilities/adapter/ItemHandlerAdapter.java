package mekanism.common.capabilities.adapter;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * Exposes an {@link IItemHandler} as a resource handler.
 */
public class ItemHandlerAdapter extends BufferedResourceHandler<ItemResource> {

    private final IItemHandler handler;

    public ItemHandlerAdapter(IItemHandler handler) {
        this.handler = handler;
    }

    public IItemHandler legacy() {
        return handler;
    }

    @Override
    public int size() {
        return handler.getSlots();
    }

    @Override
    protected ItemResource empty() {
        return ItemResource.EMPTY;
    }

    @Override
    protected ItemResource actualResource(int index) {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    protected long actualAmount(int index) {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int limit = handler.getSlotLimit(index);
        return resource.isEmpty() || limit > resource.getMaxStackSize() ? limit : Math.min(limit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return handler.isItemValid(index, resource.toStack());
    }

    @Override
    protected int simulateInsert(int index, ItemResource resource, int amount) {
        return amount - handler.insertItem(index, resource.toStack(amount), true).getCount();
    }

    @Override
    protected int simulateExtract(int index, ItemResource resource, int amount) {
        ItemStack extracted = handler.extractItem(index, amount, true);
        return !extracted.isEmpty() && resource.matches(extracted) ? extracted.getCount() : 0;
    }

    @Override
    protected void executeInsert(int index, ItemResource resource, int amount) {
        handler.insertItem(index, resource.toStack(amount), false);
    }

    @Override
    protected void executeExtract(int index, ItemResource resource, int amount) {
        handler.extractItem(index, amount, false);
    }
}
