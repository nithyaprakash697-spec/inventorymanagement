package com.inventory.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * A queued request to change a product's quantity.
 *
 * <p>Queued requests are not applied until the inventory manager processes
 * the pending-update queue.</p>
 */
public final class PendingQuantityUpdate {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String sku;
    private final int newQuantity;
    private final LocalDateTime requestedAt;

    public PendingQuantityUpdate(String sku, int newQuantity) {
        this.sku = Product.normalizeSku(sku);
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Requested quantity cannot be negative.");
        }
        this.newQuantity = newQuantity;
        this.requestedAt = LocalDateTime.now();
    }

    public String getSku() {
        return sku;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public String getFormattedRequestedAt() {
        return requestedAt.format(TIMESTAMP_FORMAT);
    }

    @Override
    public String toString() {
        return String.format("%s | %-12s | new quantity: %d",
                getFormattedRequestedAt(), sku, newQuantity);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof PendingQuantityUpdate)) {
            return false;
        }
        PendingQuantityUpdate other = (PendingQuantityUpdate) object;
        return newQuantity == other.newQuantity
                && sku.equals(other.sku)
                && requestedAt.equals(other.requestedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku, newQuantity, requestedAt);
    }
}
