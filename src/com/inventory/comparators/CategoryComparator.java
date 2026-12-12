package com.inventory.comparators;

import com.inventory.model.Product;

import java.util.Comparator;

/**
 * Groups products by category, then orders by product name and finally SKU.
 */
public final class CategoryComparator implements Comparator<Product> {

    @Override
    public int compare(Product first, Product second) {
        int categoryComparison = first.getCategory().compareToIgnoreCase(second.getCategory());
        if (categoryComparison != 0) {
            return categoryComparison;
        }

        int nameComparison = first.getName().compareToIgnoreCase(second.getName());
        if (nameComparison != 0) {
            return nameComparison;
        }

        return first.getSku().compareTo(second.getSku());
    }
}
