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
  <Transition name="overlay">
    <div v-if="visible" class="dialog-overlay" @click.self="emit('cancel')">
      <div class="!bg-gray-100/50 glass-div rounded-xl dialog" role="dialog" aria-modal="true"
        aria-labelledby="dialog-title">
        <h2 id="dialog-title" class="dialog-title">{{ $t('editor.unsavedChanges') }}</h2>
        <p class="dialog-message">{{ $t('editor.unsavedChangesMessage') }}</p>
        <div class="flex flex-col gap-1">
          <button type="button" class="btn-text !rounded-2xl !bg-green-300 dark:!bg-green-600" @click="emit('save')">{{ $t('editor.save') }}</button>
          <button type="button" class="btn-text !rounded-2xl !bg-red-300 dark:!bg-red-600/60" @click="emit('discard')">{{ $t('editor.discard') }}</button>
          <button type="button" class="btn-text !rounded-2xl" @click="emit('cancel')">{{ $t('common.close') }}</button>
        </div>
      </div>
    </div>
  </Transition>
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
  padding: 1.5rem;
  max-width: 360px;
  width: 100%;
  animation: dialog-appear 0.25s ease-out forwards;
}

@keyframes dialog-appear {
  from {
    transform: scale(1.15);
    filter: blur(8px);
    opacity: 0;
  }

  to {
    transform: scale(1);
    filter: blur(0px);
    opacity: 1;
  }
}

/* Overlay fade-in via Vue's <Transition> */
.overlay-enter-active {
  transition: opacity 0.2s ease;
}

.overlay-enter-from {
  opacity: 0;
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