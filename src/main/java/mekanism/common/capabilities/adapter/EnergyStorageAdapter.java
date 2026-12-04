package mekanism.common.capabilities.adapter;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Exposes an {@link IEnergyStorage} as an energy handler. Changes are buffered and applied once the root transaction is committed.
 */
public class EnergyStorageAdapter extends SnapshotJournal<Integer> implements EnergyHandler {

    private final IEnergyStorage storage;
    private int pending;

    public EnergyStorageAdapter(IEnergyStorage storage) {
        this.storage = storage;
    }

    public IEnergyStorage legacy() {
        return storage;
    }

    @Override
    public long getAmountAsLong() {
        return Math.max(0, (long) storage.getEnergyStored() + pending);
    }

    @Override
    public long getCapacityAsLong() {
        return storage.getMaxEnergyStored();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || pending < 0) {
            return 0;
        }
        int accepted = storage.receiveEnergy((int) Math.min(Integer.MAX_VALUE, (long) pending + amount), true) - pending;
        if (accepted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        pending += accepted;
        return accepted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || pending > 0) {
            return 0;
        }
        int extracted = storage.extractEnergy((int) Math.min(Integer.MAX_VALUE, (long) amount - pending), true) + pending;
        if (extracted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        pending -= extracted;
        return extracted;
    }

    @Override
    protected Integer createSnapshot() {
        return pending;
    }

    @Override
    protected void revertToSnapshot(Integer snapshot) {
        pending = snapshot;
    }

    @Override
    protected void onRootCommit(Integer originalState) {
        int change = pending;
        pending = 0;
        if (change > 0) {
            storage.receiveEnergy(change, false);
        } else if (change < 0) {
            storage.extractEnergy(-change, false);
        }
    }
}
