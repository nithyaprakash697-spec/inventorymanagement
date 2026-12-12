package com.inventory.comparators;

import com.inventory.model.Product;

import java.util.Comparator;

/**
 * Sorts products by price from lowest to highest, then by SKU so the ordering
 * is deterministic even when two products share a price.
 */
public final class PriceComparator implements Comparator<Product> {

    @Override
    public int compare(Product first, Product second) {
        int priceComparison = Double.compare(first.getPrice(), second.getPrice());
        if (priceComparison != 0) {
            return priceComparison;
        }
        return first.getSku().compareTo(second.getSku());
    }
}
