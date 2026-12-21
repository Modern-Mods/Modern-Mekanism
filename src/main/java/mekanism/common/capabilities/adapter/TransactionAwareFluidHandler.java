package mekanism.common.capabilities.adapter;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Legacy {@link IFluidHandler} view of a {@link ResourceHandler} for fluids. Unlike {@link IFluidHandler#of(ResourceHandler)}, which always opens a root transaction and
 * crashes if one is already active on the thread (for example while a hopper is inserting an item into one of our slots), this joins the transaction that is already open
 * by nesting inside of it, and only opens a root transaction when there is none.
 */
public class TransactionAwareFluidHandler implements IFluidHandler {

    private final ResourceHandler<FluidResource> handler;

    public TransactionAwareFluidHandler(ResourceHandler<FluidResource> handler) {
        this.handler = handler;
    }

    @SuppressWarnings("deprecation")
    private static Transaction openTransaction() {
        if (Transaction.getLifecycle() == Transaction.Lifecycle.OPEN) {
            return Transaction.open(Transaction.getCurrentOpenedTransaction());
        }
        return Transaction.openRoot();
    }

    @Override
    public int getTanks() {
        return handler.size();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidUtil.getStack(handler, tank);
    }

    @Override
    public int getTankCapacity(int tank) {
        return handler.getCapacityAsInt(tank, FluidResource.EMPTY);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return handler.isValid(tank, FluidResource.of(stack));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return 0;
        }
        try (Transaction tx = openTransaction()) {
            int inserted = handler.insert(FluidResource.of(resource), resource.getAmount(), tx);
            if (action.execute()) {
                tx.commit();
            }
            return inserted;
        }
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        try (Transaction tx = openTransaction()) {
            int extracted = handler.extract(FluidResource.of(resource), resource.getAmount(), tx);
            if (action.execute()) {
                tx.commit();
            }
            return extracted == 0 ? FluidStack.EMPTY : resource.copyWithAmount(extracted);
        }
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        try (Transaction tx = openTransaction()) {
            var extracted = ResourceHandlerUtil.extractFirst(handler, fr -> true, maxDrain, tx);
            if (action.execute()) {
                tx.commit();
            }
            return extracted == null ? FluidStack.EMPTY : extracted.resource().toStack(extracted.amount());
        }
    }
}
