package com.inventory.collections;

import com.inventory.model.PendingQuantityUpdate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * FIFO queue of quantity changes waiting to be applied.
 *
 * <p>ArrayDeque provides O(1) enqueue and dequeue operations and is the
 * recommended Queue implementation in modern Java.</p>
 */
public final class PendingUpdateQueue {

    private final Queue<PendingQuantityUpdate> updates = new ArrayDeque<>();

    public boolean enqueue(PendingQuantityUpdate update) {
        return updates.offer(Objects.requireNonNull(update, "Pending update cannot be null."));
    }

    public PendingQuantityUpdate poll() {
        return updates.poll();
    }

    public PendingQuantityUpdate peek() {
        return updates.peek();
    }

    public boolean isEmpty() {
        return updates.isEmpty();
    }

    public int size() {
        return updates.size();
    }

    /**
     * Returns a FIFO snapshot without removing any queued updates.
     */
    public List<PendingQuantityUpdate> getQueuedUpdates() {
        return new ArrayList<>(updates);
    }

    public void clear() {
        updates.clear();
    }
}
