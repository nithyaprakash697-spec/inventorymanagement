package com.inventory.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Immutable snapshot of inventory totals and category totals.
 */
public final class InventoryStatistics {

    private final int totalProducts;
    private final int totalUnits;
    private final double totalInventoryValue;
    private final int lowStockThreshold;
    private final int lowStockProductCount;
    private final Map<String, CategorySummary> categorySummaries;

    public InventoryStatistics(int totalProducts,
                               int totalUnits,
                               double totalInventoryValue,
                               int lowStockThreshold,
                               int lowStockProductCount,
                               Map<String, CategorySummary> categorySummaries) {
        if (totalProducts < 0 || totalUnits < 0 || lowStockProductCount < 0) {
            throw new IllegalArgumentException("Inventory counts cannot be negative.");
        }
        if (totalInventoryValue < 0.0) {
            throw new IllegalArgumentException("Inventory value cannot be negative.");
        }
        if (lowStockThreshold <= 0) {
            throw new IllegalArgumentException("Low-stock threshold must be greater than zero.");
        }
        this.totalProducts = totalProducts;
        this.totalUnits = totalUnits;
        this.totalInventoryValue = totalInventoryValue;
        this.lowStockThreshold = lowStockThreshold;
        this.lowStockProductCount = lowStockProductCount;
        this.categorySummaries = Collections.unmodifiableMap(
                new TreeMap<>(Objects.requireNonNull(categorySummaries, "Category summaries cannot be null.")));
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public double getTotalInventoryValue() {
        return totalInventoryValue;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public int getLowStockProductCount() {
        return lowStockProductCount;
    }

    public Map<String, CategorySummary> getCategorySummaries() {
        return categorySummaries;
    }
}
