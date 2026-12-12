package com.inventory.model;

import java.util.Objects;

/**
 * Snapshot-based undo/redo action.
 *
 * <p>Each action stores copies of the product before and after the operation.
 * ADD has no before-state, REMOVE has no after-state, and UPDATE has both.</p>
 */
public final class InventoryAction {

    public enum Operation {
        ADD,
        UPDATE,
        REMOVE
    }

    private final Operation operation;
    private final Product beforeState;
    private final Product afterState;
    private final String description;

    private InventoryAction(Operation operation,
                            Product beforeState,
                            Product afterState,
                            String description) {
        this.operation = Objects.requireNonNull(operation, "Operation cannot be null.");
        this.beforeState = beforeState;
        this.afterState = afterState;
        this.description = Objects.requireNonNull(description, "Description cannot be null.");
        validateStates();
    }

    public static InventoryAction add(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        Product snapshot = product.snapshot();
        return new InventoryAction(
                Operation.ADD,
                null,
                snapshot,
                "Added product " + snapshot.getSku() + " (" + snapshot.getName() + ")");
    }

    public static InventoryAction update(Product beforeState, Product afterState, String description) {
        Objects.requireNonNull(beforeState, "Before-state cannot be null.");
        Objects.requireNonNull(afterState, "After-state cannot be null.");
        if (!beforeState.getSku().equals(afterState.getSku())) {
            throw new IllegalArgumentException("Before and after states must have the same SKU.");
        }
        return new InventoryAction(
                Operation.UPDATE,
                beforeState.snapshot(),
                afterState.snapshot(),
                description);
    }

    public static InventoryAction remove(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        Product snapshot = product.snapshot();
        return new InventoryAction(
                Operation.REMOVE,
                snapshot,
                null,
                "Removed product " + snapshot.getSku() + " (" + snapshot.getName() + ")");
    }

    public Operation getOperation() {
        return operation;
    }

    public String getSku() {
        Product source = beforeState != null ? beforeState : afterState;
        return source.getSku();
    }

    public Product getBeforeState() {
        return beforeState == null ? null : beforeState.snapshot();
    }

    public Product getAfterState() {
        return afterState == null ? null : afterState.snapshot();
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return operation + ": " + description;
    }

    private void validateStates() {
        if (operation == Operation.ADD && (beforeState != null || afterState == null)) {
            throw new IllegalArgumentException("ADD action requires only an after-state.");
        }
        if (operation == Operation.REMOVE && (beforeState == null || afterState != null)) {
            throw new IllegalArgumentException("REMOVE action requires only a before-state.");
        }
        if (operation == Operation.UPDATE && (beforeState == null || afterState == null)) {
            throw new IllegalArgumentException("UPDATE action requires both states.");
        }
    }
}
