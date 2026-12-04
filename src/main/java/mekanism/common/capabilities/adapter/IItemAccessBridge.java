package mekanism.common.capabilities.adapter;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Marks capabilities that are backed by a legacy handler which can be bound directly to a stack, mutating it in place.
 */
public interface IItemAccessBridge<LEGACY> {

    @Nullable
    LEGACY createFor(ItemStack stack);
}
