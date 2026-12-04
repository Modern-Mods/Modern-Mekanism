package mekanism.common.capabilities.resolver.manager;

import net.neoforged.neoforge.capabilities.BlockCapability;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.inventory.ISidedItemHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.proxy.ProxyItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Helper class to make reading instead of having as messy generics
 */
public class ItemHandlerManager extends CapabilityHandlerManager<IInventorySlotHolder, IInventorySlot, IItemHandler, ISidedItemHandler> {

    public ItemHandlerManager(@Nullable IInventorySlotHolder holder, @NotNull ISidedItemHandler baseHandler) {
        //Note: The internal legacy handler gets converted by CapabilityTileEntity#adaptCapability
        super(holder, baseHandler, (BlockCapability) Capabilities.ITEM.block(), ProxyItemHandler::new, IInventorySlotHolder::getInventorySlots);
    }
}