package com.inventory.collections;

import com.inventory.model.InventoryAction;

import java.util.Objects;
import java.util.Stack;

/**
 * Manages two LIFO stacks for undo and redo.
 *
 * <p>Recording a new action pushes it onto the undo stack and clears the redo
 * stack, because the old redo branch is no longer valid. Undo and redo move
 * actions between the two stacks in O(1) time.</p>
 */
public final class UndoRedoManager {

    private final Stack<InventoryAction> undoStack = new Stack<>();
    private final Stack<InventoryAction> redoStack = new Stack<>();

    public void record(InventoryAction action) {
        undoStack.push(Objects.requireNonNull(action, "Action cannot be null."));
        redoStack.clear();
    }

    /**
     * Moves the newest action to the redo stack and returns it.
     *
     * @return the action to undo, or null when the undo stack is empty
     */
    public InventoryAction undo() {
        if (undoStack.isEmpty()) {
            return null;
        }
        InventoryAction action = undoStack.pop();
        redoStack.push(action);
        return action;
    }

    /**
     * Moves the newest undone action back to the undo stack and returns it.
     *
     * @return the action to redo, or null when the redo stack is empty
     */
    public InventoryAction redo() {
        if (redoStack.isEmpty()) {
            return null;
        }
        InventoryAction action = redoStack.pop();
        undoStack.push(action);
        return action;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public int getUndoCount() {
        return undoStack.size();
    }

    public int getRedoCount() {
        return redoStack.size();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
