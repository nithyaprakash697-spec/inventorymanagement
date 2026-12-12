package com.inventory;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Small, non-JMH benchmark used for the Week 6 ArrayList vs LinkedList
 * performance discussion. The numbers are indicative only and will vary by
 * JVM, hardware and background load.
 */
public final class CollectionPerformanceDemo {

    private static final int ELEMENTS = 100_000;
    private static final int RANDOM_ACCESS_COUNT = 2_000;
    private static final int HEAD_OPERATIONS = 5_000;
    private static final int HEAD_LIST_INITIAL_SIZE = 20_000;

    private static long blackhole;

    private CollectionPerformanceDemo() {
    }

    public static void main(String[] args) {
        warmUp();

        double arrayAppend = measureAppend(new ArrayList<>());
        double linkedAppend = measureAppend(new LinkedList<>());

        double arrayAccess = measureRandomAccess(new ArrayList<>());
        double linkedAccess = measureRandomAccess(new LinkedList<>());

        double arrayHeadInsert = measureHeadInsert(true);
        double linkedHeadInsert = measureHeadInsert(false);

        double arrayHeadRemove = measureHeadRemove(true);
        double linkedHeadRemove = measureHeadRemove(false);

        System.out.println("ArrayList vs LinkedList performance comparison");
        System.out.println("JVM: " + System.getProperty("java.version")
                + " | Elements: " + ELEMENTS
                + " | Random gets: " + RANDOM_ACCESS_COUNT
                + " | Head operations: " + HEAD_OPERATIONS);
        System.out.println();
        System.out.printf(Locale.US, "%-34s %14s %14s%n", "Operation", "ArrayList", "LinkedList");
        System.out.println("-".repeat(66));
        printRow("Append 100,000 elements", arrayAppend, linkedAppend);
        printRow("2,000 random index reads", arrayAccess, linkedAccess);
        printRow("5,000 inserts at index 0", arrayHeadInsert, linkedHeadInsert);
        printRow("5,000 removes at index 0", arrayHeadRemove, linkedHeadRemove);
        System.out.println();
        System.out.println("Times are milliseconds for one warmed-up run.");
        System.out.println("Blackhole value (keeps reads observable): " + blackhole);
    }

    private static void warmUp() {
        List<Integer> arrayWarmup = new ArrayList<>();
        List<Integer> linkedWarmup = new LinkedList<>();
        for (int i = 0; i < 5_000; i++) {
            arrayWarmup.add(i);
            linkedWarmup.add(i);
        }
        for (int i = 0; i < 100; i++) {
            blackhole += arrayWarmup.get(i);
            blackhole += linkedWarmup.get(i);
        }
    }

    private static double measureAppend(List<Integer> list) {
        long start = System.nanoTime();
        for (int i = 0; i < ELEMENTS; i++) {
            list.add(i);
        }
        return toMilliseconds(System.nanoTime() - start);
    }

    private static double measureRandomAccess(List<Integer> list) {
        for (int i = 0; i < ELEMENTS; i++) {
            list.add(i);
        }

        Random random = new Random(42);
        long start = System.nanoTime();
        for (int i = 0; i < RANDOM_ACCESS_COUNT; i++) {
            int index = random.nextInt(list.size());
            blackhole += list.get(index);
        }
        return toMilliseconds(System.nanoTime() - start);
    }

    private static double measureHeadInsert(boolean useArrayList) {
        List<Integer> list = new ArrayList<>();
        if (!useArrayList) {
            list = new LinkedList<>();
        }
        fill(list, HEAD_LIST_INITIAL_SIZE);

        long start = System.nanoTime();
        for (int i = 0; i < HEAD_OPERATIONS; i++) {
            list.add(0, i);
        }
        return toMilliseconds(System.nanoTime() - start);
    }

    private static double measureHeadRemove(boolean useArrayList) {
        List<Integer> list = new ArrayList<>();
        if (!useArrayList) {
            list = new LinkedList<>();
        }
        fill(list, HEAD_LIST_INITIAL_SIZE + HEAD_OPERATIONS);

        long start = System.nanoTime();
        for (int i = 0; i < HEAD_OPERATIONS; i++) {
            list.remove(0);
        }
        return toMilliseconds(System.nanoTime() - start);
    }

    private static void fill(List<Integer> list, int size) {
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
    }

    private static double toMilliseconds(long nanoseconds) {
        return nanoseconds / 1_000_000.0;
    }

    private static void printRow(String label, double arrayValue, double linkedValue) {
        System.out.printf(Locale.US, "%-34s %13.2fms %13.2fms%n",
                label, arrayValue, linkedValue);
    }
}
