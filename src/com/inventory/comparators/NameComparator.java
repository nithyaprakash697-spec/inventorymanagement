package com.inventory.comparators;

import com.inventory.model.Product;

import java.util.Comparator;

/**
 * Sorts products alphabetically by name, ignoring case. SKU is the tie-breaker.
 */
public final class NameComparator implements Comparator<Product> {

    @Override
    public int compare(Product first, Product second) {
        int nameComparison = first.getName().compareToIgnoreCase(second.getName());
        if (nameComparison != 0) {
            return nameComparison;
        }
        return first.getSku().compareTo(second.getSku());
    }
}
