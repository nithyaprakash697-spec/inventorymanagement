package com.inventory;

import com.inventory.collections.InventoryManager;
import com.inventory.comparators.PriceComparator;
import com.inventory.comparators.ValueComparator;
import com.inventory.model.CategorySummary;
import com.inventory.model.InventoryStatistics;
import com.inventory.model.Product;

import java.util.List;

/**
 * Lightweight regression tests for the collection-heavy parts of the system.
 *
 * <p>Run from the project root after compiling both src and test:</p>
 * <pre>
 * javac -d out (all src files)
 * javac -cp out -d test-out (all test files)
 * java -cp "out;test-out" com.inventory.InventoryManagerTest
 * </pre>
 */
public final class InventoryManagerTest {

    private static int passed;
    private static int failed;

    private InventoryManagerTest() {
    }

    public static void main(String[] args) {
        run("duplicate SKUs are rejected, including different casing", InventoryManagerTest::duplicateSkuIsRejected);
        run("TreeSet view is naturally ordered by SKU", InventoryManagerTest::naturalSkuOrder);
        run("undo and redo an add operation", InventoryManagerTest::undoRedoAdd);
        run("undo and redo a quantity update", InventoryManagerTest::undoRedoQuantity);
        run("undo and redo a price update", InventoryManagerTest::undoRedoPrice);
        run("undo and redo a removal", InventoryManagerTest::undoRedoRemove);
        run("pending updates are applied FIFO", InventoryManagerTest::pendingUpdatesAreFifo);
        run("low-stock alerts refresh after quantity changes", InventoryManagerTest::lowStockAlertsRefresh);
        run("search is case-insensitive and covers three fields", InventoryManagerTest::searchAcrossFields);
        run("statistics aggregate units, value and categories", InventoryManagerTest::statisticsAggregateCorrectly);
        run("a new action clears the redo branch", InventoryManagerTest::newActionClearsRedo);
        run("price and value comparators keep tied products", InventoryManagerTest::comparatorsKeepTies);

        System.out.println();
        System.out.println("Tests passed: " + passed + " | failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void duplicateSkuIsRejected() {
        InventoryManager manager = new InventoryManager();
        requireTrue(manager.addProduct(product("sku-1", "Laptop", "Electronics", 1000.0, 2)),
                "First product should be added.");
        requireTrue(!manager.addProduct(product("SKU-1", "Another laptop", "Electronics", 2000.0, 1)),
                "A duplicate SKU should be rejected.");
        requireEquals(1, manager.getProductCount(), "Catalog should contain one product.");
        requireEquals("SKU-1", manager.findProduct("sku-1").getSku(), "SKU should be normalized.");
    }

    private static void naturalSkuOrder() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-C", "C", "Test", 10.0, 1));
        manager.addProduct(product("SKU-A", "A", "Test", 10.0, 1));
        manager.addProduct(product("SKU-B", "B", "Test", 10.0, 1));

        List<Product> sorted = manager.getProductsSortedBySku();
        requireEquals("SKU-A", sorted.get(0).getSku(), "First SKU should be SKU-A.");
        requireEquals("SKU-B", sorted.get(1).getSku(), "Second SKU should be SKU-B.");
        requireEquals("SKU-C", sorted.get(2).getSku(), "Third SKU should be SKU-C.");
    }

    private static void undoRedoAdd() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 2));

        String undone = manager.undoLastOperation();
        requireTrue(undone != null, "Undo should return a description.");
        requireEquals(0, manager.getProductCount(), "Undo of add should remove the product.");
        requireEquals(0, manager.getUndoCount(), "Undo stack should be empty.");
        requireEquals(1, manager.getRedoCount(), "Redo stack should contain one action.");

        String redone = manager.redoLastOperation();
        requireTrue(redone != null, "Redo should return a description.");
        requireEquals(1, manager.getProductCount(), "Redo should restore the product.");
    }

    private static void undoRedoQuantity() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.updateQuantity("sku-1", 9);

        requireEquals(9, manager.findProduct("SKU-1").getQuantity(), "Quantity should update.");
        manager.undoLastOperation();
        requireEquals(5, manager.findProduct("SKU-1").getQuantity(), "Undo should restore quantity.");
        manager.redoLastOperation();
        requireEquals(9, manager.findProduct("SKU-1").getQuantity(), "Redo should reapply quantity.");
    }

    private static void undoRedoPrice() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.updatePrice("SKU-1", 1250.0);

        requireDoubleEquals(1250.0, manager.findProduct("SKU-1").getPrice(), "Price should update.");
        manager.undoLastOperation();
        requireDoubleEquals(1000.0, manager.findProduct("SKU-1").getPrice(), "Undo should restore price.");
        manager.redoLastOperation();
        requireDoubleEquals(1250.0, manager.findProduct("SKU-1").getPrice(), "Redo should reapply price.");
    }

    private static void undoRedoRemove() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.removeProduct("SKU-1");

        requireTrue(manager.findProduct("SKU-1") == null, "Remove should delete the product.");
        manager.undoLastOperation();
        requireTrue(manager.findProduct("SKU-1") != null, "Undo should restore the product.");
        manager.redoLastOperation();
        requireTrue(manager.findProduct("SKU-1") == null, "Redo should remove the product again.");
    }

    private static void pendingUpdatesAreFifo() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.scheduleQuantityUpdate("SKU-1", 10);
        manager.scheduleQuantityUpdate("SKU-1", 3);

        requireEquals(2, manager.getPendingUpdateCount(), "Two updates should be queued.");
        List<String> results = manager.processPendingUpdates();

        requireEquals(2, results.size(), "Two results should be returned.");
        requireEquals(0, manager.getPendingUpdateCount(), "Queue should be empty after processing.");
        requireEquals(3, manager.findProduct("SKU-1").getQuantity(), "Last queued value should win.");

        manager.undoLastOperation();
        requireEquals(10, manager.findProduct("SKU-1").getQuantity(),
                "One undo should reverse only the last queued update.");
    }

    private static void lowStockAlertsRefresh() {
        InventoryManager manager = new InventoryManager(10);
        manager.addProduct(product("SKU-1", "Low", "Test", 10.0, 5));
        manager.addProduct(product("SKU-2", "Healthy", "Test", 10.0, 20));

        List<Product> alerts = manager.getLowStockProducts();
        requireEquals(1, alerts.size(), "One low-stock product expected.");
        requireEquals("SKU-1", alerts.get(0).getSku(), "SKU-1 should be the alert.");

        manager.updateQuantity("SKU-1", 15);
        requireEquals(0, manager.getLowStockProducts().size(),
                "Low-stock alert should disappear after restocking.");
    }

    private static void searchAcrossFields() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.addProduct(product("SKU-2", "Pen", "Stationery", 10.0, 50));

        requireEquals(1, manager.search("lap").size(), "Name search should match Laptop.");
        requireEquals(1, manager.search("STATION").size(), "Category search should be case-insensitive.");
        requireEquals(1, manager.search("sku-2").size(), "SKU search should work.");
        requireEquals(2, manager.search("").size(), "Blank search should return all products.");
    }

    private static void statisticsAggregateCorrectly() {
        InventoryManager manager = new InventoryManager(10);
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 100.0, 2));
        manager.addProduct(product("SKU-2", "Pen", "Stationery", 10.0, 5));

        InventoryStatistics stats = manager.getStatistics();
        requireEquals(2, stats.getTotalProducts(), "Two products expected.");
        requireEquals(7, stats.getTotalUnits(), "Seven units expected.");
        requireDoubleEquals(250.0, stats.getTotalInventoryValue(), "Inventory value should be 250.");
        requireEquals(2, stats.getCategorySummaries().size(), "Two categories expected.");

        CategorySummary electronics = stats.getCategorySummaries().get("Electronics");
        requireTrue(electronics != null, "Electronics category should exist.");
        requireDoubleEquals(200.0, electronics.getTotalValue(), "Electronics value should be 200.");
    }

    private static void newActionClearsRedo() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-1", "Laptop", "Electronics", 1000.0, 5));
        manager.updateQuantity("SKU-1", 8);
        manager.undoLastOperation();
        requireEquals(1, manager.getRedoCount(), "Redo should be available before a new action.");

        manager.updatePrice("SKU-1", 1200.0);
        requireEquals(0, manager.getRedoCount(), "A new action should clear the redo branch.");
    }

    private static void comparatorsKeepTies() {
        InventoryManager manager = new InventoryManager();
        manager.addProduct(product("SKU-B", "Beta", "Test", 10.0, 1));
        manager.addProduct(product("SKU-A", "Alpha", "Test", 10.0, 2));

        requireEquals(2, manager.getProductsSortedBy(new PriceComparator()).size(),
                "Price comparator should not drop tied products.");
        requireEquals(2, manager.getProductsSortedBy(new ValueComparator()).size(),
                "Value comparator should not drop tied products.");
    }

    private static Product product(String sku, String name, String category, double price, int quantity) {
        return new Product(sku, name, category, price, quantity);
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable throwable) {
            failed++;
            System.out.println("[FAIL] " + name);
            throwable.printStackTrace(System.out);
        }
    }

    private static void requireTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void requireEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " Expected: " + expected + ", actual: " + actual);
        }
    }

    private static void requireDoubleEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError(message + " Expected: " + expected + ", actual: " + actual);
        }
    }
}
