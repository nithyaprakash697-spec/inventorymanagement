package com.inventory.model;

/**
 * Types of inventory changes recorded in transaction history.
 */
public enum TransactionType {

    ADD_PRODUCT("ADD"),
    UPDATE_QUANTITY("UPDATE"),
    UPDATE_PRICE("PRICE"),
    REMOVE_PRODUCT("REMOVE"),
    UNDO("UNDO"),
    REDO("REDO");

    private final String code;

    TransactionType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
