package mekanism.common.capabilities.adapter;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * Conversions from the capability types to the legacy handler types Mekanism uses internally.
 */
public class LegacyAdapters {

    private LegacyAdapters() {
    }

    @Nullable
    public static IItemHandler items(@Nullable ResourceHandler<ItemResource> handler) {
        if (handler == null) {
            return null;
        }
        return handler instanceof ItemHandlerAdapter adapter ? adapter.legacy() : IItemHandler.of(handler);
    }

    @Nullable
    public static IFluidHandler fluids(@Nullable ResourceHandler<FluidResource> handler) {
        if (handler == null) {
            return null;
        }
        return handler instanceof FluidHandlerAdapter adapter ? adapter.legacy() : new TransactionAwareFluidHandler(handler);
    }

    @Nullable
    public static IEnergyStorage energy(@Nullable EnergyHandler handler) {
        if (handler == null) {
            return null;
        }
        return handler instanceof EnergyStorageAdapter adapter ? adapter.legacy() : IEnergyStorage.of(handler);
    }
}
