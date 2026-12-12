package com.inventory.collections;

import com.inventory.model.InventoryTransaction;
import com.inventory.model.TransactionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * Newest-first transaction history backed by a LinkedList.
 *
 * <p>addFirst() is O(1), so recording a transaction costs constant time.
 * Retrieval walks only as far as the requested number of entries.</p>
 */
public final class TransactionHistory {

    private static final int DEFAULT_MAX_ENTRIES = 500;

    private final LinkedList<InventoryTransaction> transactions = new LinkedList<>();
    private final int maxEntries;

    public TransactionHistory() {
        this(DEFAULT_MAX_ENTRIES);
    }

    public TransactionHistory(int maxEntries) {
        if (maxEntries <= 0) {
            throw new IllegalArgumentException("Maximum history size must be greater than zero.");
        }
        this.maxEntries = maxEntries;
    }

    public void record(TransactionType type, String sku, String description) {
        Objects.requireNonNull(type, "Transaction type cannot be null.");
        transactions.addFirst(new InventoryTransaction(type, sku, description));

        while (transactions.size() > maxEntries) {
            transactions.removeLast();
        }
    }

    /**
     * Returns up to {@code limit} transactions, newest first.
     */
    public List<InventoryTransaction> getRecent(int limit) {
        if (limit <= 0 || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        List<InventoryTransaction> recent = new ArrayList<>(Math.min(limit, transactions.size()));
        Iterator<InventoryTransaction> iterator = transactions.iterator();
        while (iterator.hasNext() && recent.size() < limit) {
            recent.add(iterator.next());
        }
        return recent;
    }

    public int size() {
        return transactions.size();
    }

    public boolean isEmpty() {
        return transactions.isEmpty();
    }

    public void clear() {
        transactions.clear();
    }
}
