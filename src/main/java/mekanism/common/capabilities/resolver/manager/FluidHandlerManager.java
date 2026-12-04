package mekanism.common.capabilities.resolver.manager;

import net.neoforged.neoforge.capabilities.BlockCapability;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.fluid.ISidedFluidHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.proxy.ProxyFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Helper class to make reading instead of having as messy generics
 */
public class FluidHandlerManager extends CapabilityHandlerManager<IFluidTankHolder, IExtendedFluidTank, IFluidHandler, ISidedFluidHandler> {

    public FluidHandlerManager(@Nullable IFluidTankHolder holder, @NotNull ISidedFluidHandler baseHandler) {
        //Note: The internal legacy handler gets converted by CapabilityTileEntity#adaptCapability
        super(holder, baseHandler, (BlockCapability) Capabilities.FLUID.block(), ProxyFluidHandler::new, IFluidTankHolder::getTanks);
    }
}