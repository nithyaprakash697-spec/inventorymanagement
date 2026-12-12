package com.inventory.util;

import com.inventory.model.Product;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Loads products from a simple CSV file with five columns:
 * sku,name,category,price,quantity.
 *
 * <p>Blank lines and lines starting with # are ignored. The optional header
 * row is skipped. Fields containing commas are not supported by this simple
 * loader.</p>
 */
public final class InventoryCsvLoader {

    private InventoryCsvLoader() {
        // Utility class.
    }

    public static List<Product> load(Path path) throws IOException {
        Objects.requireNonNull(path, "CSV path cannot be null.");
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<Product> products = new ArrayList<>();

        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (index == 0) {
                line = stripByteOrderMark(line);
            }
            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] columns = line.split(",", -1);
            if (columns.length != 5) {
                throw new IOException("Line " + (index + 1)
                        + ": expected 5 columns but found " + columns.length + ".");
            }
            if (columns[0].trim().equalsIgnoreCase("sku")) {
                continue;
            }

            try {
                String sku = columns[0];
                String name = columns[1];
                String category = columns[2];
                double price = Double.parseDouble(columns[3].trim());
                int quantity = Integer.parseInt(columns[4].trim());
                products.add(new Product(sku, name, category, price, quantity));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Line " + (index + 1) + ": " + exception.getMessage(), exception);
            }
        }
        return products;
    }

    private static String stripByteOrderMark(String value) {
        if (!value.isEmpty() && value.charAt(0) == '\uFEFF') {
            return value.substring(1);
        }
        return value;
    }
}
