package mekanism.common.capabilities.adapter;

import java.util.function.Function;
import mekanism.api.Action;
import mekanism.api.fluid.IExtendedFluidHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Fluid capability of an item, backed by a legacy handler that mutates the stack it is created for. All changes go through the {@link ItemAccess}.
 */
public class ItemAccessFluidHandlerBridge implements ResourceHandler<FluidResource>, IItemAccessBridge<IFluidHandlerItem> {

    private final ItemAccess access;
    private final Function<ItemStack, ? extends IFluidHandlerItem> factory;

    public ItemAccessFluidHandlerBridge(ItemAccess access, Function<ItemStack, ? extends IFluidHandlerItem> factory) {
        this.access = access;
        this.factory = factory;
    }

    @Override
    public IFluidHandlerItem createFor(ItemStack stack) {
        return factory.apply(stack);
    }

    private IFluidHandlerItem current(ItemStack stack) {
        IFluidHandlerItem handler = stack.isEmpty() ? null : factory.apply(stack);
        if (handler == null) {
            throw new IllegalStateException("No fluid handler for " + stack);
        }
        return handler;
    }

    private ItemStack copyStack() {
        return access.getAmount() == 0 ? ItemStack.EMPTY : access.getResource().toStack();
    }

    @Override
    public int size() {
        ItemStack stack = copyStack();
        return stack.isEmpty() ? 0 : current(stack).getTanks();
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(current(copyStack()).getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return current(copyStack()).getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return current(copyStack()).getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return current(copyStack()).isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        ItemStack stack = copyStack();
        if (stack.isEmpty() || amount == 0) {
            return 0;
        }
        IFluidHandlerItem handler = current(stack);
        int moved = handler instanceof IExtendedFluidHandler extended ? amount - extended.insertFluid(index, resource.toStack(amount), Action.EXECUTE).getAmount()
                                                                      : handler.fill(resource.toStack(amount), FluidAction.EXECUTE);
        return exchange(handler.getContainer(), moved, transaction);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        ItemStack stack = copyStack();
        if (stack.isEmpty() || amount == 0) {
            return 0;
        }
        IFluidHandlerItem handler = current(stack);
        FluidStack stored = handler.getFluidInTank(index);
        if (stored.isEmpty() || !resource.matches(stored)) {
            return 0;
        }
        int moved = handler instanceof IExtendedFluidHandler extended ? extended.extractFluid(index, amount, Action.EXECUTE).getAmount()
                                                                      : handler.drain(resource.toStack(amount), FluidAction.EXECUTE).getAmount();
        return exchange(handler.getContainer(), moved, transaction);
    }

    private int exchange(ItemStack result, int moved, TransactionContext transaction) {
        return moved > 0 && !result.isEmpty() && access.exchange(ItemResource.of(result), 1, transaction) == 1 ? moved : 0;
    }
}
