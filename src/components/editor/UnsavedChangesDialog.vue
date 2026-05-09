<script setup>
/**
 * UnsavedChangesDialog
 *
 * Modal dialog shown when the user tries to leave the editor with unsaved changes.
 * Emits 'save', 'discard', or 'cancel'.
 */
defineProps({
  visible: { type: Boolean, default: false },
});

const emit = defineEmits(["save", "discard", "cancel"]);
</script>

<template>
  <div v-if="visible" class="dialog-overlay" @click.self="emit('cancel')">
    <div class="dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
      <h2 id="dialog-title" class="dialog-title">Unsaved Changes</h2>
      <p class="dialog-message">You have unsaved changes. What would you like to do?</p>
      <div class="dialog-actions">
        <button type="button" class="btn btn-primary" @click="emit('save')">Save</button>
        <button type="button" class="btn btn-secondary" @click="emit('discard')">Discard</button>
        <button type="button" class="btn btn-cancel" @click="emit('cancel')">Cancel</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  background: var(--color-background);
  color: var(--color-text);
  border: 1px solid var(--color-border);
  border-radius: 6px;
  padding: 1.5rem;
  max-width: 360px;
  width: 100%;
}

.dialog-title {
  margin: 0 0 0.75rem;
  font-size: 1.1rem;
  font-weight: 600;
}

.dialog-message {
  margin: 0 0 1.25rem;
  font-size: 0.95rem;
}

.dialog-actions {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
}

.btn {
  padding: 0.4rem 0.9rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  border: 1px solid var(--color-border);
}

.btn-primary {
  background: var(--color-text);
  color: var(--color-background);
  border-color: var(--color-text);
}

.btn-secondary {
  background: var(--color-background);
  color: var(--color-text);
}

.btn-cancel {
  background: var(--color-background);
  color: var(--color-text);
}
</style>