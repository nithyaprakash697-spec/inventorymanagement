package com.inventory.comparators;

import com.inventory.model.Product;

import java.util.Comparator;

/**
 * Sorts products by quantity from lowest to highest, making low-stock products
 * appear first. SKU is the tie-breaker.
 */
public final class QuantityComparator implements Comparator<Product> {

    @Override
    public int compare(Product first, Product second) {
        int quantityComparison = Integer.compare(first.getQuantity(), second.getQuantity());
        if (quantityComparison != 0) {
            return quantityComparison;
        }
        return first.getSku().compareTo(second.getSku());
    }
}
