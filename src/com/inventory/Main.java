package com.inventory;

import com.inventory.collections.InventoryManager;
import com.inventory.comparators.CategoryComparator;
import com.inventory.comparators.NameComparator;
import com.inventory.comparators.PriceComparator;
import com.inventory.comparators.QuantityComparator;
import com.inventory.comparators.ValueComparator;
import com.inventory.model.CategorySummary;
import com.inventory.model.InventoryStatistics;
import com.inventory.model.InventoryTransaction;
import com.inventory.model.PendingQuantityUpdate;
import com.inventory.model.Product;
import com.inventory.util.InventoryCsvLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console entry point for the Week 6 Inventory Management System.
 */
public final class Main {

    private static final Scanner INPUT = new Scanner(System.in);
    private static final Path SAMPLE_DATA_PATH = Paths.get("data", "sample-inventory.csv");

    private Main() {
        // Entry-point class.
    }

    public static void main(String[] args) {
        InventoryManager manager = new InventoryManager();
        printWelcome();

        boolean running = true;
        while (running) {
            printMainMenu(manager);
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 0:
                    running = false;
                    break;
                case 1:
                    addProduct(manager);
                    break;
                case 2:
                    updateQuantity(manager);
                    break;
                case 3:
                    updatePrice(manager);
                    break;
                case 4:
                    removeProduct(manager);
                    break;
                case 5:
                    viewProducts(manager);
                    break;
                case 6:
                    searchProducts(manager);
                    break;
                case 7:
                    showLowStockAlerts(manager);
                    break;
                case 8:
                    showTransactionHistory(manager);
                    break;
                case 9:
                    showStatistics(manager);
                    break;
                case 10:
                    pendingUpdateMenu(manager);
                    break;
                case 11:
                    undoLastOperation(manager);
                    break;
                case 12:
                    redoLastOperation(manager);
                    break;
                case 13:
                    loadSampleData(manager);
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option from the menu.");
                    break;
            }
        }

        INPUT.close();
        System.out.println("\nThank you for using the Inventory Management System.");
    }

    private static void printWelcome() {
        System.out.println("======================================================");
        System.out.println("          INVENTORY MANAGEMENT SYSTEM");
        System.out.println("          Week 6 - Advanced Collections");
        System.out.println("======================================================");
        System.out.println("Collections used: HashSet, TreeSet, LinkedList, Stack, Queue");
    }

    private static void printMainMenu(InventoryManager manager) {
        System.out.println();
        System.out.println("=== INVENTORY MANAGEMENT SYSTEM ===");
        System.out.println("1.  Add product");
        System.out.println("2.  Update quantity");
        System.out.println("3.  Update price");
        System.out.println("4.  Remove product");
        System.out.println("5.  View products (sorted)");
        System.out.println("6.  Search products");
        System.out.println("7.  Low-stock alerts");
        System.out.println("8.  Transaction history");
        System.out.println("9.  Inventory statistics");
        System.out.println("10. Pending update queue");
        System.out.println("11. Undo last operation");
        System.out.println("12. Redo last undone operation");
        System.out.println("13. Load sample data");
        System.out.println("0.  Exit");
        System.out.printf("Products: %d | Undo: %d | Redo: %d | Pending: %d%n",
                manager.getProductCount(),
                manager.getUndoCount(),
                manager.getRedoCount(),
                manager.getPendingUpdateCount());
    }

    private static void addProduct(InventoryManager manager) {
        printSection("ADD NEW PRODUCT");
        String sku = readRequiredLine("Enter SKU: ");
        String name = readRequiredLine("Enter product name: ");
        String category = readRequiredLine("Enter category: ");
        double price = readPositiveDouble("Enter price (INR): ");
        int quantity = readNonNegativeInt("Enter quantity: ");

        try {
            Product product = new Product(sku, name, category, price, quantity);
            if (manager.addProduct(product)) {
                System.out.println("Product added successfully.");
                if (product.isLowStock(manager.getLowStockThreshold())) {
                    System.out.println("Low-stock alert: quantity is below "
                            + manager.getLowStockThreshold() + ".");
                }
            } else {
                System.out.println("A product with SKU " + product.getSku() + " already exists.");
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not add product: " + exception.getMessage());
        }
    }

    private static void updateQuantity(InventoryManager manager) {
        printSection("UPDATE PRODUCT QUANTITY");
        String sku = readRequiredLine("Enter SKU: ");
        Product product = manager.findProduct(sku);
        if (product == null) {
            System.out.println("No product found with SKU " + sku + ".");
            return;
        }

        int oldQuantity = product.getQuantity();
        int newQuantity = readNonNegativeInt("Enter new quantity: ");
        try {
            if (manager.updateQuantity(sku, newQuantity)) {
                if (oldQuantity == newQuantity) {
                    System.out.println("Quantity is already " + newQuantity + "; nothing changed.");
                } else {
                    System.out.printf("Quantity for %s updated from %d to %d.%n",
                            product.getSku(), oldQuantity, newQuantity);
                }
            } else {
                System.out.println("Quantity update failed because the product no longer exists.");
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not update quantity: " + exception.getMessage());
        }
    }

    private static void updatePrice(InventoryManager manager) {
        printSection("UPDATE PRODUCT PRICE");
        String sku = readRequiredLine("Enter SKU: ");
        Product product = manager.findProduct(sku);
        if (product == null) {
            System.out.println("No product found with SKU " + sku + ".");
            return;
        }

        double oldPrice = product.getPrice();
        double newPrice = readPositiveDouble("Enter new price (INR): ");
        try {
            if (manager.updatePrice(sku, newPrice)) {
                if (Double.compare(oldPrice, newPrice) == 0) {
                    System.out.println("Price is already Rs." + formatMoney(newPrice) + ".");
                } else {
                    System.out.printf("Price for %s updated from Rs.%s to Rs.%s.%n",
                            product.getSku(), formatMoney(oldPrice), formatMoney(newPrice));
                }
            } else {
                System.out.println("Price update failed because the product no longer exists.");
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not update price: " + exception.getMessage());
        }
    }

    private static void removeProduct(InventoryManager manager) {
        printSection("REMOVE PRODUCT");
        String sku = readRequiredLine("Enter SKU: ");
        Product removed = manager.removeProduct(sku);
        if (removed == null) {
            System.out.println("No product found with SKU " + sku + ".");
            return;
        }

        System.out.println("Removed " + removed.getSku() + " - " + removed.getName() + ".");
        System.out.println("Use Undo if this was a mistake.");
    }

    private static void viewProducts(InventoryManager manager) {
        printSection("VIEW PRODUCTS");
        String criteria = readRequiredLine(
                "Sort by (sku/price/value/name/category/quantity): ")
                .toLowerCase(Locale.ROOT);

        List<Product> products;
        switch (criteria) {
            case "sku":
                products = manager.getProductsSortedBySku();
                break;
            case "price":
                products = manager.getProductsSortedBy(new PriceComparator());
                break;
            case "value":
                products = manager.getProductsSortedBy(new ValueComparator());
                break;
            case "name":
                products = manager.getProductsSortedBy(new NameComparator());
                break;
            case "category":
                products = manager.getProductsSortedBy(new CategoryComparator());
                break;
            case "quantity":
                products = manager.getProductsSortedBy(new QuantityComparator());
                break;
            default:
                System.out.println("Unknown sort option. Use sku, price, value, name, category or quantity.");
                return;
        }

        System.out.println("Sort order: " + criteria);
        printProductTable(products);
    }

    private static void searchProducts(InventoryManager manager) {
        printSection("SEARCH PRODUCTS");
        String keyword = readLine("Enter SKU, name or category keyword: ");
        List<Product> results = manager.search(keyword);

        if (keyword.trim().isEmpty()) {
            System.out.println("Blank keyword - showing all products.");
        }
        System.out.println("Matches found: " + results.size());
        printProductTable(results);
    }

    private static void showLowStockAlerts(InventoryManager manager) {
        printSection("LOW-STOCK ALERTS");
        List<Product> alerts = manager.getLowStockProducts();
        int threshold = manager.getLowStockThreshold();

        if (alerts.isEmpty()) {
            System.out.println("No products are below the threshold of " + threshold + " units.");
            return;
        }

        System.out.println("Products with quantity below " + threshold + ", lowest first:");
        System.out.printf(Locale.US, "%-4s %-12s %-24s %-16s %8s%n",
                "No.", "SKU", "Name", "Category", "Qty");
        System.out.println("-".repeat(70));
        int number = 1;
        for (Product product : alerts) {
            System.out.printf(Locale.US, "%-4d %-12s %-24s %-16s %8d%n",
                    number++,
                    truncate(product.getSku(), 12),
                    truncate(product.getName(), 24),
                    truncate(product.getCategory(), 16),
                    product.getQuantity());
        }
    }

    private static void showTransactionHistory(InventoryManager manager) {
        printSection("TRANSACTION HISTORY");
        int requested = readPositiveInt("Enter number of transactions to view: ");
        List<InventoryTransaction> transactions = manager.getRecentTransactions(requested);

        if (transactions.isEmpty()) {
            System.out.println("No transactions have been recorded yet.");
            return;
        }

        System.out.println("Showing " + transactions.size() + " of "
                + manager.getTransactionCount() + " transactions (newest first):");
        System.out.printf(Locale.US, "%-20s %-8s %-12s %s%n",
                "Timestamp", "Type", "SKU", "Details");
        System.out.println("-".repeat(100));
        for (InventoryTransaction transaction : transactions) {
            System.out.printf(Locale.US, "%-20s %-8s %-12s %s%n",
                    transaction.getFormattedTimestamp(),
                    transaction.getType().getCode(),
                    transaction.getSku(),
                    transaction.getDescription());
        }
    }

    private static void showStatistics(InventoryManager manager) {
        printSection("INVENTORY STATISTICS");
        InventoryStatistics statistics = manager.getStatistics();

        System.out.println("Total products      : " + statistics.getTotalProducts());
        System.out.println("Total units in stock : " + statistics.getTotalUnits());
        System.out.println("Total inventory value: Rs." + formatMoney(statistics.getTotalInventoryValue()));
        System.out.printf("Low-stock products   : %d (quantity below %d)%n",
                statistics.getLowStockProductCount(),
                statistics.getLowStockThreshold());

        if (statistics.getCategorySummaries().isEmpty()) {
            System.out.println("\nNo category data available.");
            return;
        }

        System.out.println("\nCategory breakdown:");
        for (CategorySummary summary : statistics.getCategorySummaries().values()) {
            double percentage = statistics.getTotalInventoryValue() == 0.0
                    ? 0.0
                    : (summary.getTotalValue() / statistics.getTotalInventoryValue()) * 100.0;
            System.out.printf(Locale.US,
                    "- %s: %d products, %d units, Rs.%s (%.1f%%)%n",
                    summary.getCategory(),
                    summary.getProductCount(),
                    summary.getTotalUnits(),
                    formatMoney(summary.getTotalValue()),
                    percentage);
        }
    }

    private static void pendingUpdateMenu(InventoryManager manager) {
        boolean back = false;
        while (!back) {
            printSection("PENDING UPDATE QUEUE");
            System.out.println("Queued updates: " + manager.getPendingUpdateCount());
            System.out.println("1. Schedule a quantity update");
            System.out.println("2. View queued updates");
            System.out.println("3. Process all queued updates");
            System.out.println("0. Back to main menu");

            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 0:
                    back = true;
                    break;
                case 1:
                    schedulePendingUpdate(manager);
                    break;
                case 2:
                    showPendingUpdates(manager);
                    break;
                case 3:
                    processPendingUpdates(manager);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    private static void schedulePendingUpdate(InventoryManager manager) {
        String sku = readRequiredLine("Enter SKU: ");
        if (manager.findProduct(sku) == null) {
            System.out.println("No product found with SKU " + sku + ".");
            return;
        }

        int newQuantity = readNonNegativeInt("Enter requested quantity: ");
        if (manager.scheduleQuantityUpdate(sku, newQuantity)) {
            System.out.println("Update queued. Total pending: " + manager.getPendingUpdateCount() + ".");
        } else {
            System.out.println("Update could not be queued.");
        }
    }

    private static void showPendingUpdates(InventoryManager manager) {
        List<PendingQuantityUpdate> updates = manager.getPendingUpdates();
        if (updates.isEmpty()) {
            System.out.println("The pending update queue is empty.");
            return;
        }

        System.out.println("FIFO queue contents:");
        int number = 1;
        for (PendingQuantityUpdate update : updates) {
            System.out.printf("%d. %s%n", number++, update);
        }
    }

    private static void processPendingUpdates(InventoryManager manager) {
        if (manager.getPendingUpdateCount() == 0) {
            System.out.println("The pending update queue is empty.");
            return;
        }

        int queued = manager.getPendingUpdateCount();
        List<String> results = manager.processPendingUpdates();
        System.out.println("Processed " + queued + " queued update(s):");
        for (String result : results) {
            System.out.println(" - " + result);
        }
    }

    private static void undoLastOperation(InventoryManager manager) {
        printSection("UNDO");
        try {
            String description = manager.undoLastOperation();
            if (description == null) {
                System.out.println("Nothing to undo.");
                return;
            }
            System.out.println("Undo successful.");
            System.out.println("Reverted: " + description);
            System.out.println("Undo available: " + manager.getUndoCount()
                    + " | Redo available: " + manager.getRedoCount());
        } catch (IllegalStateException exception) {
            System.out.println("Undo failed: " + exception.getMessage());
        }
    }

    private static void redoLastOperation(InventoryManager manager) {
        printSection("REDO");
        try {
            String description = manager.redoLastOperation();
            if (description == null) {
                System.out.println("Nothing to redo.");
                return;
            }
            System.out.println("Redo successful.");
            System.out.println("Reapplied: " + description);
            System.out.println("Undo available: " + manager.getUndoCount()
                    + " | Redo available: " + manager.getRedoCount());
        } catch (IllegalStateException exception) {
            System.out.println("Redo failed: " + exception.getMessage());
        }
    }

    private static void loadSampleData(InventoryManager manager) {
        printSection("LOAD SAMPLE DATA");
        if (!Files.exists(SAMPLE_DATA_PATH)) {
            System.out.println("Sample file not found at " + SAMPLE_DATA_PATH.toAbsolutePath());
            return;
        }

        try {
            List<Product> products = InventoryCsvLoader.load(SAMPLE_DATA_PATH);
            int loaded = 0;
            int duplicates = 0;
            for (Product product : products) {
                if (manager.addProduct(product)) {
                    loaded++;
                } else {
                    duplicates++;
                }
            }

            System.out.println("Loaded products: " + loaded);
            if (duplicates > 0) {
                System.out.println("Skipped duplicate SKUs: " + duplicates);
            }
            System.out.println("Total products now: " + manager.getProductCount());
        } catch (IOException exception) {
            System.out.println("Could not load sample data: " + exception.getMessage());
        }
    }

    private static void printProductTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products to display.");
            return;
        }

        System.out.println("All amounts are in INR.");
        System.out.printf(Locale.US, "%-12s %-24s %-16s %14s %8s %16s%n",
                "SKU", "Name", "Category", "Price (INR)", "Qty", "Value (INR)");
        System.out.println("-".repeat(96));

        double combinedValue = 0.0;
        for (Product product : products) {
            combinedValue += product.getInventoryValue();
            System.out.printf(Locale.US, "%-12s %-24s %-16s %14s %8d %16s%n",
                    truncate(product.getSku(), 12),
                    truncate(product.getName(), 24),
                    truncate(product.getCategory(), 16),
                    formatMoney(product.getPrice()),
                    product.getQuantity(),
                    formatMoney(product.getInventoryValue()));
        }

        System.out.println("-".repeat(96));
        System.out.printf(Locale.US, "Products: %d | Combined inventory value: Rs.%s%n",
                products.size(), formatMoney(combinedValue));
    }

    private static void printSection(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!INPUT.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Exiting.");
            INPUT.close();
            System.exit(0);
        }
        return INPUT.nextLine().trim();
    }

    private static String readRequiredLine(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be blank.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter zero or a positive number.");
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                double parsed = Double.parseDouble(value);
                if (Double.isFinite(parsed) && parsed > 0.0) {
                    return parsed;
                }
            } catch (NumberFormatException exception) {
                // Fall through to the validation message below.
            }
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private static String truncate(String value, int maximumLength) {
        if (value.length() <= maximumLength) {
            return value;
        }
        if (maximumLength <= 3) {
            return value.substring(0, maximumLength);
        }
        return value.substring(0, maximumLength - 3) + "...";
    }

    private static String formatMoney(double amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }
}
