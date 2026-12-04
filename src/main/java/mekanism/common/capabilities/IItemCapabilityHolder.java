package mekanism.common.capabilities;

import net.neoforged.neoforge.capabilities.ItemCapability;

public interface IItemCapabilityHolder {

    ItemCapability<?, ?> item();
}
