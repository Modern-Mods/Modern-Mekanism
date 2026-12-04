package mekanism.common.capabilities.adapter;

import mekanism.api.Action;
import mekanism.api.fluid.IExtendedFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * Exposes an {@link IFluidHandler} as a resource handler.
 */
public class FluidHandlerAdapter extends BufferedResourceHandler<FluidResource> {

    private final IFluidHandler handler;

    public FluidHandlerAdapter(IFluidHandler handler) {
        this.handler = handler;
    }

    public IFluidHandler legacy() {
        return handler;
    }

    @Override
    public int size() {
        return handler.getTanks();
    }

    @Override
    protected FluidResource empty() {
        return FluidResource.EMPTY;
    }

    @Override
    protected FluidResource actualResource(int index) {
        return FluidResource.of(handler.getFluidInTank(index));
    }

    @Override
    protected long actualAmount(int index) {
        return handler.getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return handler.getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return handler.isFluidValid(index, resource.toStack(1));
    }

    @Override
    protected int simulateInsert(int index, FluidResource resource, int amount) {
        if (handler instanceof IExtendedFluidHandler extended) {
            return amount - extended.insertFluid(index, resource.toStack(amount), Action.SIMULATE).getAmount();
        }
        return handler.fill(resource.toStack(amount), FluidAction.SIMULATE);
    }

    @Override
    protected int simulateExtract(int index, FluidResource resource, int amount) {
        FluidStack stored = handler.getFluidInTank(index);
        if (stored.isEmpty() || !resource.matches(stored)) {
            return 0;
        } else if (handler instanceof IExtendedFluidHandler extended) {
            return extended.extractFluid(index, amount, Action.SIMULATE).getAmount();
        }
        return handler.drain(resource.toStack(amount), FluidAction.SIMULATE).getAmount();
    }

    @Override
    protected void executeInsert(int index, FluidResource resource, int amount) {
        if (handler instanceof IExtendedFluidHandler extended) {
            extended.insertFluid(index, resource.toStack(amount), Action.EXECUTE);
        } else {
            handler.fill(resource.toStack(amount), FluidAction.EXECUTE);
        }
    }

    @Override
    protected void executeExtract(int index, FluidResource resource, int amount) {
        if (handler instanceof IExtendedFluidHandler extended) {
            extended.extractFluid(index, amount, Action.EXECUTE);
        } else {
            handler.drain(resource.toStack(amount), FluidAction.EXECUTE);
        }
    }
}
