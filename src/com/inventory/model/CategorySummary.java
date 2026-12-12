package com.inventory.model;

import java.util.Objects;

/**
 * Aggregated inventory figures for one product category.
 */
public final class CategorySummary {

    private final String category;
    private final int productCount;
    private final int totalUnits;
    private final double totalValue;

    public CategorySummary(String category, int productCount, int totalUnits, double totalValue) {
        this.category = requireText(category);
        if (productCount < 0 || totalUnits < 0 || totalValue < 0.0) {
            throw new IllegalArgumentException("Category summary values cannot be negative.");
        }
        this.productCount = productCount;
        this.totalUnits = totalUnits;
        this.totalValue = totalValue;
    }

    public String getCategory() {
        return category;
    }

    public int getProductCount() {
        return productCount;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public double getTotalValue() {
        return totalValue;
    }

    private static String requireText(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be blank.");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof CategorySummary)) {
            return false;
        }
        CategorySummary other = (CategorySummary) object;
        return productCount == other.productCount
                && totalUnits == other.totalUnits
                && Double.compare(totalValue, other.totalValue) == 0
                && category.equals(other.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, productCount, totalUnits, totalValue);
    }

    @Override
    public String toString() {
        return String.format("%s: %d products, %d units, value Rs.%.2f",
                category, productCount, totalUnits, totalValue);
    }
}
