// The history system for the editor.

// Saves a stack of elements to support undo/redo.
//
// Requires: nothing.
// Modifies: undoStack, redoStack.
// Returns: push(op), undo(), redo(), canUndo, canRedo, clear().
export function createHistory({limit = 100} = {}) {
    let undoStack = [];
    let redoStack = [];

    return {
        push: function (op) {
            undoStack.push(op);
            redoStack = [];

            if (undoStack.length > limit) {
                undoStack.shift();
            }
        },

        undo: function () {
            if (undoStack.length === 0) return;

            let op = undoStack.pop();
            redoStack.push(op);

            return op;
        },

        redo: function () {
            if (redoStack.length === 0) return;

            let op = redoStack.pop();
            undoStack.push(op);

            return op;
        },

        canUndo: function () {
            return undoStack.length > 0;
        },

        canRedo: function () {
            return redoStack.length > 0;
        },

        clear: function () {
            undoStack = [];
            redoStack = [];
        }
    }
}