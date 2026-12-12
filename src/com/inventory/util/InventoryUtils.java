package com.inventory.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * Reusable generic operations used by the inventory collections.
 *
 * <p>These methods do not depend on Product, so they can be reused by any
 * other part of the application without duplication.</p>
 */
public final class InventoryUtils {

    private InventoryUtils() {
        // Utility classes should not be instantiated.
    }

    /**
     * Returns every element that satisfies the predicate, preserving iteration order.
     */
    public static <T> List<T> filter(Collection<? extends T> source,
                                     Predicate<? super T> predicate) {
        Objects.requireNonNull(source, "Source collection cannot be null.");
        Objects.requireNonNull(predicate, "Predicate cannot be null.");

        List<T> matches = new ArrayList<>();
        for (T item : source) {
            if (predicate.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }

    /**
     * Returns a new sorted list, leaving the original collection unchanged.
     */
    public static <T> List<T> sortedCopy(Collection<? extends T> source,
                                         Comparator<? super T> comparator) {
        Objects.requireNonNull(source, "Source collection cannot be null.");
        Objects.requireNonNull(comparator, "Comparator cannot be null.");

        List<T> copy = new ArrayList<>(source);
        Collections.sort(copy, comparator);
        return copy;
    }

    /**
     * Groups elements by a derived key while preserving the order in which
     * groups are first encountered.
     */
    public static <T, K> Map<K, List<T>> groupBy(Collection<? extends T> source,
                                                Function<? super T, ? extends K> classifier) {
        Objects.requireNonNull(source, "Source collection cannot be null.");
        Objects.requireNonNull(classifier, "Classifier cannot be null.");

        Map<K, List<T>> groups = new LinkedHashMap<>();
        for (T item : source) {
            K key = classifier.apply(item);
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
        }
        return groups;
    }

    /**
     * Sums a numeric property across a collection.
     */
    public static <T> double sumBy(Collection<? extends T> source,
                                   ToDoubleFunction<? super T> valueExtractor) {
        Objects.requireNonNull(source, "Source collection cannot be null.");
        Objects.requireNonNull(valueExtractor, "Value extractor cannot be null.");

        double total = 0.0;
        for (T item : source) {
            total += valueExtractor.applyAsDouble(item);
        }
        return total;
    }

    /**
     * Counts the elements that satisfy a predicate.
     */
    public static <T> int countBy(Collection<? extends T> source,
                                  Predicate<? super T> predicate) {
        Objects.requireNonNull(source, "Source collection cannot be null.");
        Objects.requireNonNull(predicate, "Predicate cannot be null.");

        int count = 0;
        for (T item : source) {
            if (predicate.test(item)) {
                count++;
            }
        }
        return count;
    }
}
