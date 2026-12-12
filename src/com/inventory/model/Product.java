package com.inventory.model;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents one product in the inventory.
 *
 * <p>The SKU is immutable and drives equality, hashing and natural ordering.
 * Price and quantity can change without corrupting the HashSet or TreeSet
 * because neither field participates in equals(), hashCode() or compareTo().</p>
 */
public final class Product implements Comparable<Product> {

    private final String sku;
    private final String name;
    private final String category;
    private double price;
    private int quantity;
    private LocalDateTime lastUpdated;

    public Product(String sku, String name, String category, double price, int quantity) {
        this.sku = normalizeSku(sku);
        this.name = requireText(name, "name");
        this.category = requireText(category, "category");
        this.price = validatePrice(price);
        this.quantity = validateQuantity(quantity);
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Normalizes a SKU so that lookups and stored values always use the same form.
     */
    public static String normalizeSku(String sku) {
        return requireText(sku, "SKU").toUpperCase(Locale.ROOT);
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setPrice(double price) {
        this.price = validatePrice(price);
        this.lastUpdated = LocalDateTime.now();
    }

    public void setQuantity(int quantity) {
        this.quantity = validateQuantity(quantity);
        this.lastUpdated = LocalDateTime.now();
    }

    public double getInventoryValue() {
        return price * quantity;
    }

    public boolean isLowStock(int threshold) {
        if (threshold <= 0) {
            throw new IllegalArgumentException("Low-stock threshold must be greater than zero.");
        }
        return quantity < threshold;
    }

    /**
     * Creates a detached copy. Action snapshots use copies so that later edits
     * to the live product cannot change the undo/redo history.
     */
    public Product snapshot() {
        Product copy = new Product(sku, name, category, price, quantity);
        copy.lastUpdated = lastUpdated;
        return copy;
    }

    @Override
    public int compareTo(Product other) {
        Objects.requireNonNull(other, "Product to compare cannot be null.");
        return this.sku.compareTo(other.sku);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Product)) {
            return false;
        }
        Product other = (Product) object;
        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "SKU: %s | Name: %s | Category: %s | Price: Rs.%.2f | Qty: %d | Value: Rs.%.2f",
                sku, name, category, price, quantity, getInventoryValue());
    }

    private static String requireText(String value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null.");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return trimmed;
    }

    private static double validatePrice(double price) {
        if (!Double.isFinite(price) || price <= 0.0) {
            throw new IllegalArgumentException("Price must be a finite number greater than zero.");
        }
        return price;
    }

    private static int validateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        return quantity;
    }
}
