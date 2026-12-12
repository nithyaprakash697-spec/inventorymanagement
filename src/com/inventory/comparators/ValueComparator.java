package com.inventory.comparators;

import com.inventory.model.Product;

import java.util.Comparator;

/**
 * Sorts products by total inventory value from highest to lowest (descending).
 * SKU is the tie-breaker.
 */
public final class ValueComparator implements Comparator<Product> {

    @Override
    public int compare(Product first, Product second) {
        int valueComparison = Double.compare(
                second.getInventoryValue(),
                first.getInventoryValue());
        if (valueComparison != 0) {
            return valueComparison;
        }
        return first.getSku().compareTo(second.getSku());
    }
}
