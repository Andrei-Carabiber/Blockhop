/**
 * useDirtyBuffer — pure composable for managing unsaved editor changes.
 *
 * @param {Object} options
 * @param {Function} options.saveFn   - async function that persists the queued ops; receives the ops array
 * @param {Function} options.discardFn - async function that reverts to latest server state
 * @returns {{ hasUnsavedChanges, push, save, discard, tryLeave }}
 */
import { ref } from "vue";

export function useDirtyBuffer({ saveFn, discardFn }) {
  const dirtyOps = ref([]);
  const hasUnsavedChanges = ref(false);

  /**
   * Pushes a new operation onto the dirty queue.
   *
   * @param {Object} op - the operation to queue
   */
  function push(op) {
    dirtyOps.value.push(op);
    hasUnsavedChanges.value = true;
  }

  /**
   * Saves all queued operations by calling saveFn.
   * On success the queue is cleared.
   * On failure the queue is left intact so the user can retry.
   *
   * @returns {Promise<void>}
   */
  async function save() {
    await saveFn(dirtyOps.value);
    dirtyOps.value = [];
    hasUnsavedChanges.value = false;
  }

  /**
   * Discards all queued operations by calling discardFn,
   * which reverts to the latest server state.
   *
   * @returns {Promise<void>}
   */
  async function discard() {
    await discardFn();
    dirtyOps.value = [];
    hasUnsavedChanges.value = false;
  }

  /**
   * Attempts to leave the editor.
   * If there are unsaved changes, returns a Promise that resolves to:
   *   - true  if the user chose Save or Discard (safe to navigate away)
   *   - false if the user chose Cancel (stay on the page)
   * If there are no unsaved changes, resolves to true immediately.
   *
   * @param {Function} showDialog - async function that shows the dialog;
   *   must resolve to 'save' | 'discard' | 'cancel'
   * @returns {Promise<boolean>}
   */
  async function tryLeave(showDialog) {
    if (!hasUnsavedChanges.value) {
      return true;
    }
    const choice = await showDialog();
    if (choice === "save") {
      await save();
      return true;
    }
    if (choice === "discard") {
      await discard();
      return true;
    }
    return false;
  }

  return { hasUnsavedChanges, push, save, discard, tryLeave };
}