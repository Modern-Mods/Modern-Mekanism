package mekanism.common.capabilities.adapter;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Legacy view of the fluid capability of an item that is not provided by Mekanism. The original stack is not modified, instead use {@link #getContainer()}.
 */
public class ForeignFluidHandlerItem implements IFluidHandlerItem {

    private final ItemStacksResourceHandler slot;
    private final IFluidHandler handler;

    private ForeignFluidHandlerItem(ItemStacksResourceHandler slot, IFluidHandler handler) {
        this.slot = slot;
        this.handler = handler;
    }

    @Nullable
    public static IFluidHandlerItem create(ItemStack stack, ItemCapability<ResourceHandler<FluidResource>, ItemAccess> capability) {
        ItemStacksResourceHandler slot = new ItemStacksResourceHandler(1);
        slot.set(0, ItemResource.of(stack), stack.getCount());
        ResourceHandler<FluidResource> handler = ItemAccess.forHandlerIndex(slot, 0).getCapability(capability);
        return handler == null ? null : new ForeignFluidHandlerItem(slot, new TransactionAwareFluidHandler(handler));
    }

    @Override
    public ItemStack getContainer() {
        ItemResource resource = slot.getResource(0);
        return resource.isEmpty() ? ItemStack.EMPTY : resource.toStack(slot.getAmountAsInt(0));
    }

    @Override
    public int getTanks() {
        return handler.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return handler.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return handler.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return handler.isFluidValid(tank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return handler.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return handler.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return handler.drain(maxDrain, action);
    }
}
