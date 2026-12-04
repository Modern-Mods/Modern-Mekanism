package mekanism.common.capabilities.adapter;

import java.util.HashMap;
import java.util.Map;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Exposes a simulate/execute based legacy handler as a transactional {@link ResourceHandler}. Changes are simulated and buffered, and only applied to the backing handler
 * once the root transaction is committed.
 */
abstract class BufferedResourceHandler<T extends Resource> extends SnapshotJournal<Map<Integer, BufferedResourceHandler.Pending<T>>> implements ResourceHandler<T> {

    private Map<Integer, Pending<T>> pending = new HashMap<>();

    protected abstract T empty();

    protected abstract T actualResource(int index);

    protected abstract long actualAmount(int index);

    /**
     * @return how much of the given amount would be accepted.
     */
    protected abstract int simulateInsert(int index, T resource, int amount);

    /**
     * @return how much of the given resource would be extracted.
     */
    protected abstract int simulateExtract(int index, T resource, int amount);

    protected abstract void executeInsert(int index, T resource, int amount);

    protected abstract void executeExtract(int index, T resource, int amount);

    @Override
    public T getResource(int index) {
        Pending<T> change = pending.get(index);
        if (change == null) {
            return actualResource(index);
        } else if (change.delta() > 0) {
            return change.resource();
        }
        return getAmountAsLong(index) > 0 ? actualResource(index) : empty();
    }

    @Override
    public long getAmountAsLong(int index) {
        Pending<T> change = pending.get(index);
        long actual = actualAmount(index);
        return change == null ? actual : Math.max(0, actual + change.delta());
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        Pending<T> change = pending.get(index);
        if (amount == 0 || change != null && (change.delta() < 0 || !change.resource().equals(resource))) {
            return 0;
        }
        int already = change == null ? 0 : change.delta();
        int requested = (int) Math.min(Integer.MAX_VALUE, (long) already + amount);
        int accepted = simulateInsert(index, resource, requested) - already;
        if (accepted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        pending.put(index, new Pending<>(resource, already + accepted));
        return accepted;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        Pending<T> change = pending.get(index);
        if (amount == 0 || change != null && (change.delta() > 0 || !change.resource().equals(resource))) {
            return 0;
        }
        int already = change == null ? 0 : -change.delta();
        int requested = (int) Math.min(Integer.MAX_VALUE, (long) already + amount);
        int extracted = simulateExtract(index, resource, requested) - already;
        if (extracted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        pending.put(index, new Pending<>(resource, -(already + extracted)));
        return extracted;
    }

    @Override
    protected Map<Integer, Pending<T>> createSnapshot() {
        return new HashMap<>(pending);
    }

    @Override
    protected void revertToSnapshot(Map<Integer, Pending<T>> snapshot) {
        pending = snapshot;
    }

    @Override
    protected void onRootCommit(Map<Integer, Pending<T>> originalState) {
        Map<Integer, Pending<T>> changes = pending;
        pending = new HashMap<>();
        for (Map.Entry<Integer, Pending<T>> entry : changes.entrySet()) {
            Pending<T> change = entry.getValue();
            if (change.delta() > 0) {
                executeInsert(entry.getKey(), change.resource(), change.delta());
            } else if (change.delta() < 0) {
                executeExtract(entry.getKey(), change.resource(), -change.delta());
            }
        }
    }

    record Pending<T>(T resource, int delta) {
    }
}
