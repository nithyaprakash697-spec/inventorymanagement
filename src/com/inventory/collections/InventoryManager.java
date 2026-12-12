package com.inventory.collections;

import com.inventory.comparators.QuantityComparator;
import com.inventory.model.CategorySummary;
import com.inventory.model.InventoryAction;
import com.inventory.model.InventoryStatistics;
import com.inventory.model.InventoryTransaction;
import com.inventory.model.PendingQuantityUpdate;
import com.inventory.model.Product;
import com.inventory.model.TransactionType;
import com.inventory.util.InventoryUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

/**
 * Coordinates the inventory collections and exposes business operations to
 * the console layer.
 *
 * <p>This class owns collection mutation. The UI never edits a Product's
 * quantity or price directly, which keeps the transaction log, undo/redo
 * history and statistics consistent.</p>
 */
public final class InventoryManager {

    public static final int DEFAULT_LOW_STOCK_THRESHOLD = 10;

    private final ProductCatalog catalog;
    private final TransactionHistory transactionHistory;
    private final UndoRedoManager undoRedoManager;
    private final PendingUpdateQueue pendingUpdateQueue;
    private final int lowStockThreshold;

    public InventoryManager() {
        this(DEFAULT_LOW_STOCK_THRESHOLD);
    }

    public InventoryManager(int lowStockThreshold) {
        if (lowStockThreshold <= 0) {
            throw new IllegalArgumentException("Low-stock threshold must be greater than zero.");
        }
        this.catalog = new ProductCatalog();
        this.transactionHistory = new TransactionHistory();
        this.undoRedoManager = new UndoRedoManager();
        this.pendingUpdateQueue = new PendingUpdateQueue();
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public int getProductCount() {
        return catalog.size();
    }

    public boolean addProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        if (!catalog.add(product)) {
            return false;
        }

        undoRedoManager.record(InventoryAction.add(product));
        transactionHistory.record(
                TransactionType.ADD_PRODUCT,
                product.getSku(),
                "Added " + product.getName()
                        + " (category: " + product.getCategory()
                        + ", qty: " + product.getQuantity()
                        + ", price: Rs." + formatMoney(product.getPrice()) + ")");
        return true;
    }

    public Product findProduct(String sku) {
        return catalog.findBySku(sku);
    }

    public boolean updateQuantity(String sku, int newQuantity) {
        Product product = catalog.findBySku(sku);
        if (product == null) {
            return false;
        }

        int oldQuantity = product.getQuantity();
        if (oldQuantity == newQuantity) {
            return true;
        }

        Product beforeState = product.snapshot();
        product.setQuantity(newQuantity);
        Product afterState = product.snapshot();

        undoRedoManager.record(InventoryAction.update(
                beforeState,
                afterState,
                "Quantity changed from " + oldQuantity + " to " + newQuantity));
        transactionHistory.record(
                TransactionType.UPDATE_QUANTITY,
                product.getSku(),
                "Quantity changed from " + oldQuantity + " to " + newQuantity);
        return true;
    }

    public boolean updatePrice(String sku, double newPrice) {
        Product product = catalog.findBySku(sku);
        if (product == null) {
            return false;
        }

        double oldPrice = product.getPrice();
        if (Double.compare(oldPrice, newPrice) == 0) {
            return true;
        }

        Product beforeState = product.snapshot();
        product.setPrice(newPrice);
        Product afterState = product.snapshot();

        String oldPriceText = formatMoney(oldPrice);
        String newPriceText = formatMoney(newPrice);
        undoRedoManager.record(InventoryAction.update(
                beforeState,
                afterState,
                "Price changed from Rs." + oldPriceText + " to Rs." + newPriceText));
        transactionHistory.record(
                TransactionType.UPDATE_PRICE,
                product.getSku(),
                "Price changed from Rs." + oldPriceText + " to Rs." + newPriceText);
        return true;
    }

    public Product removeProduct(String sku) {
        Product removed = catalog.removeBySku(sku);
        if (removed == null) {
            return null;
        }

        undoRedoManager.record(InventoryAction.remove(removed));
        transactionHistory.record(
                TransactionType.REMOVE_PRODUCT,
                removed.getSku(),
                "Removed " + removed.getName()
                        + " (qty: " + removed.getQuantity()
                        + ", value: Rs." + formatMoney(removed.getInventoryValue()) + ")");
        return removed;
    }

    public List<Product> getProductsSortedBySku() {
        return catalog.getProductsSortedBySku();
    }

    public List<Product> getProductsSortedBy(Comparator<Product> comparator) {
        return catalog.getProductsSortedBy(comparator);
    }

    /**
     * Case-insensitive search across SKU, name and category.
     * A blank keyword returns every product sorted by SKU.
     */
    public List<Product> search(String keyword) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return getProductsSortedBySku();
        }

        List<Product> matches = InventoryUtils.filter(catalog.getAll(), product ->
                product.getSku().toLowerCase(Locale.ROOT).contains(needle)
                        || product.getName().toLowerCase(Locale.ROOT).contains(needle)
                        || product.getCategory().toLowerCase(Locale.ROOT).contains(needle));
        return InventoryUtils.sortedCopy(matches, Comparator.comparing(Product::getSku));
    }

    /**
     * Builds a fresh PriorityQueue of low-stock products, then drains it so the
     * caller receives an ordered list. Rebuilding avoids stale alerts after a
     * quantity update. The lowest quantities are listed first.
     */
    public List<Product> getLowStockProducts() {
        Comparator<Product> comparator = new QuantityComparator();
        Queue<Product> lowStockQueue = new PriorityQueue<>(comparator);
        lowStockQueue.addAll(InventoryUtils.filter(
                catalog.getAll(),
                product -> product.isLowStock(lowStockThreshold)));

        List<Product> alerts = new ArrayList<>(lowStockQueue.size());
        while (!lowStockQueue.isEmpty()) {
            alerts.add(lowStockQueue.poll());
        }
        return Collections.unmodifiableList(alerts);
    }

    /**
     * Queues a quantity update for later processing.
     *
     * @return false when the SKU does not exist
     */
    public boolean scheduleQuantityUpdate(String sku, int newQuantity) {
        if (catalog.findBySku(sku) == null) {
            return false;
        }
        pendingUpdateQueue.enqueue(new PendingQuantityUpdate(sku, newQuantity));
        return true;
    }

    public List<PendingQuantityUpdate> getPendingUpdates() {
        return pendingUpdateQueue.getQueuedUpdates();
    }

    public int getPendingUpdateCount() {
        return pendingUpdateQueue.size();
    }

    /**
     * Applies queued updates in FIFO order and returns a human-readable result
     * for each request. Every applied change is recorded in undo/redo history.
     */
    public List<String> processPendingUpdates() {
        List<String> results = new ArrayList<>();
        while (!pendingUpdateQueue.isEmpty()) {
            PendingQuantityUpdate pending = pendingUpdateQueue.poll();
            Product product = catalog.findBySku(pending.getSku());
            if (product == null) {
                results.add("Skipped " + pending.getSku() + ": product no longer exists.");
                continue;
            }

            int previousQuantity = product.getQuantity();
            boolean updated = updateQuantity(pending.getSku(), pending.getNewQuantity());
            if (!updated) {
                results.add("Failed to update " + pending.getSku() + ".");
            } else if (previousQuantity == pending.getNewQuantity()) {
                results.add("No change for " + pending.getSku()
                        + ": quantity already " + pending.getNewQuantity() + ".");
            } else {
                results.add("Updated " + pending.getSku()
                        + ": quantity " + previousQuantity + " -> " + pending.getNewQuantity() + ".");
            }
        }
        return results;
    }

    /**
     * Reverses the most recent inventory operation.
     *
     * @return a description of the reversed operation, or null when nothing can be undone
     */
    public String undoLastOperation() {
        InventoryAction action = undoRedoManager.undo();
        if (action == null) {
            return null;
        }

        if (!applyUndo(action)) {
            throw new IllegalStateException("Could not undo: " + action.getDescription());
        }

        transactionHistory.record(
                TransactionType.UNDO,
                action.getSku(),
                "Undid operation: " + action.getDescription());
        return action.getDescription();
    }

    /**
     * Re-applies the most recently undone operation.
     *
     * @return a description of the re-applied operation, or null when nothing can be redone
     */
    public String redoLastOperation() {
        InventoryAction action = undoRedoManager.redo();
        if (action == null) {
            return null;
        }

        if (!applyRedo(action)) {
            throw new IllegalStateException("Could not redo: " + action.getDescription());
        }

        transactionHistory.record(
                TransactionType.REDO,
                action.getSku(),
                "Redid operation: " + action.getDescription());
        return action.getDescription();
    }

    public int getUndoCount() {
        return undoRedoManager.getUndoCount();
    }

    public int getRedoCount() {
        return undoRedoManager.getRedoCount();
    }

    public List<InventoryTransaction> getRecentTransactions(int limit) {
        return transactionHistory.getRecent(limit);
    }

    public int getTransactionCount() {
        return transactionHistory.size();
    }

    public InventoryStatistics getStatistics() {
        Collection<Product> products = catalog.getAll();
        double totalValue = InventoryUtils.sumBy(products, Product::getInventoryValue);
        int totalUnits = 0;
        for (Product product : products) {
            totalUnits += product.getQuantity();
        }

        int lowStockCount = InventoryUtils.countBy(
                products,
                product -> product.isLowStock(lowStockThreshold));
        Map<String, List<Product>> productsByCategory =
                InventoryUtils.groupBy(products, Product::getCategory);

        Map<String, CategorySummary> categorySummaries = new TreeMap<>();
        for (Map.Entry<String, List<Product>> entry : productsByCategory.entrySet()) {
            List<Product> categoryProducts = entry.getValue();
            int categoryUnits = 0;
            for (Product product : categoryProducts) {
                categoryUnits += product.getQuantity();
            }
            double categoryValue = InventoryUtils.sumBy(
                    categoryProducts,
                    Product::getInventoryValue);

            categorySummaries.put(
                    entry.getKey(),
                    new CategorySummary(
                            entry.getKey(),
                            categoryProducts.size(),
                            categoryUnits,
                            categoryValue));
        }

        return new InventoryStatistics(
                catalog.size(),
                totalUnits,
                totalValue,
                lowStockThreshold,
                lowStockCount,
                categorySummaries);
    }

    private boolean applyUndo(InventoryAction action) {
        switch (action.getOperation()) {
            case ADD:
                return catalog.removeBySku(action.getSku()) != null;
            case REMOVE:
                return catalog.add(action.getBeforeState());
            case UPDATE:
                return restoreState(action.getBeforeState());
            default:
                throw new IllegalStateException("Unsupported undo operation: " + action.getOperation());
        }
    }

    private boolean applyRedo(InventoryAction action) {
        switch (action.getOperation()) {
            case ADD:
                return catalog.add(action.getAfterState());
            case REMOVE:
                return catalog.removeBySku(action.getSku()) != null;
            case UPDATE:
                return restoreState(action.getAfterState());
            default:
                throw new IllegalStateException("Unsupported redo operation: " + action.getOperation());
        }
    }

    private boolean restoreState(Product snapshot) {
        Product current = catalog.findBySku(snapshot.getSku());
        if (current == null) {
            return false;
        }
        current.setPrice(snapshot.getPrice());
        current.setQuantity(snapshot.getQuantity());
        return true;
    }

    private static String formatMoney(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
