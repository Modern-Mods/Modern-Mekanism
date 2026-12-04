package mekanism.common.integration.energy.forgeenergy;

import java.util.function.Function;
import mekanism.common.capabilities.adapter.IItemAccessBridge;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Energy capability of an item, backed by a legacy handler that mutates the stack it is created for. All changes go through the {@link ItemAccess}.
 */
class ItemAccessEnergyBridge implements EnergyHandler, IItemAccessBridge<IEnergyStorage> {

    private final ItemAccess access;
    private final Function<ItemStack, @Nullable IEnergyStorage> factory;

    ItemAccessEnergyBridge(ItemAccess access, Function<ItemStack, @Nullable IEnergyStorage> factory) {
        this.access = access;
        this.factory = factory;
    }

    @Nullable
    @Override
    public IEnergyStorage createFor(ItemStack stack) {
        return factory.apply(stack);
    }

    private ItemStack copyStack() {
        return access.getAmount() == 0 ? ItemStack.EMPTY : access.getResource().toStack();
    }

    @Override
    public long getAmountAsLong() {
        ItemStack stack = copyStack();
        IEnergyStorage storage = stack.isEmpty() ? null : factory.apply(stack);
        return storage == null ? 0 : storage.getEnergyStored();
    }

    @Override
    public long getCapacityAsLong() {
        ItemStack stack = copyStack();
        IEnergyStorage storage = stack.isEmpty() ? null : factory.apply(stack);
        return storage == null ? 0 : storage.getMaxEnergyStored();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        return move(amount, true, transaction);
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return move(amount, false, transaction);
    }

    private int move(int amount, boolean insert, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        ItemStack stack = copyStack();
        if (stack.isEmpty() || amount == 0) {
            return 0;
        }
        IEnergyStorage storage = factory.apply(stack);
        if (storage == null) {
            return 0;
        }
        int moved = insert ? storage.receiveEnergy(amount, false) : storage.extractEnergy(amount, false);
        //The legacy handler mutated our copy of the stack, so swap one of the stored items for it
        return moved > 0 && access.exchange(ItemResource.of(stack), 1, transaction) == 1 ? moved : 0;
    }
}
