package com.inventory.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Immutable audit record for one inventory operation.
 */
public final class InventoryTransaction {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TransactionType type;
    private final String sku;
    private final String description;
    private final LocalDateTime timestamp;

    public InventoryTransaction(TransactionType type, String sku, String description) {
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null.");
        this.sku = requireText(sku, "SKU");
        this.description = requireText(description, "Transaction description");
        this.timestamp = LocalDateTime.now();
    }

    public TransactionType getType() {
        return type;
    }

    public String getSku() {
        return sku;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIMESTAMP_FORMAT);
    }

    @Override
    public String toString() {
        return String.format("%s | %-8s | %-12s | %s",
                getFormattedTimestamp(), type.getCode(), sku, description);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }
}
