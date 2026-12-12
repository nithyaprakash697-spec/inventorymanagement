package com.inventory.collections;

import com.inventory.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Stores products in three complementary structures:
 *
 * <ul>
 *   <li>HashSet - enforces one product per SKU in O(1) expected time.</li>
 *   <li>HashMap - provides direct SKU lookup without scanning the set.</li>
 *   <li>TreeSet - keeps the default SKU-sorted view in O(log n).</li>
 * </ul>
 *
 * <p>SKU is immutable and is the only field used by Product.equals(),
 * Product.hashCode() and Product.compareTo(). Mutating price or quantity
 * therefore does not break either set.</p>
 */
public final class ProductCatalog {

    private final Set<Product> uniqueProducts = new HashSet<>();
    private final Map<String, Product> productIndex = new HashMap<>();
    private final NavigableSet<Product> productsBySku = new TreeSet<>();

    public boolean add(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        if (!uniqueProducts.add(product)) {
            return false;
        }

        productIndex.put(product.getSku(), product);
        productsBySku.add(product);
        return true;
    }

    public Product removeBySku(String sku) {
        String normalizedSku = normalizeSkuOrNull(sku);
        if (normalizedSku == null) {
            return null;
        }

        Product removed = productIndex.remove(normalizedSku);
        if (removed == null) {
            return null;
        }

        uniqueProducts.remove(removed);
        productsBySku.remove(removed);
        return removed;
    }

    public Product findBySku(String sku) {
        String normalizedSku = normalizeSkuOrNull(sku);
        return normalizedSku == null ? null : productIndex.get(normalizedSku);
    }

    public boolean containsSku(String sku) {
        return findBySku(sku) != null;
    }

    /**
     * Returns a read-only live view of every unique product.
     */
    public Set<Product> getAll() {
        return Collections.unmodifiableSet(uniqueProducts);
    }

    /**
     * Returns products ordered by their natural ordering (SKU ascending).
     */
    public List<Product> getProductsSortedBySku() {
        return Collections.unmodifiableList(new ArrayList<>(productsBySku));
    }

    /**
     * Returns products ordered by a supplied comparator.
     * The catalog itself keeps only its SKU-sorted TreeSet; this method builds
     * a one-off sorted list without disturbing the stored data.
     */
    public List<Product> getProductsSortedBy(Comparator<? super Product> comparator) {
        Objects.requireNonNull(comparator, "Comparator cannot be null.");
        List<Product> sorted = new ArrayList<>(uniqueProducts);
        Collections.sort(sorted, comparator);
        return Collections.unmodifiableList(sorted);
    }

    public int size() {
        return uniqueProducts.size();
    }

    public boolean isEmpty() {
        return uniqueProducts.isEmpty();
    }

    private static String normalizeSkuOrNull(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            return null;
        }
        return Product.normalizeSku(sku);
    }
}
