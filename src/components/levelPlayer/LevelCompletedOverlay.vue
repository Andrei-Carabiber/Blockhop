<script>
/**
 * LevelCompletedOverlay
 *
 * Shown when the player finishes a level. Two modes:
 *  - "draft" (own level being built): emits `back-to-editor`, `play-again`,
 *    and conditionally `publish` when `canPublish` is true.
 *  - "published" (someone else's published level, or just plain play):
 *    emits `play-again` and `back-to-home`.
 *
 * Styling intentionally minimal but consistent with the game's alien-green
 * accent (the same #22c55e used by the global background pulse).
 */
export default {
  name: 'LevelCompletedOverlay',

  props: {
    /** 'draft' when the user came from the editor, 'published' otherwise. */
    mode: {
      type: String,
      required: true,
      validator: (value) => ['draft', 'published'].includes(value),
    },
    /** Whether the publish requirements are currently met. */
    canPublish: { type: Boolean, default: false },
    /** Whether a publish request is in flight. */
    publishing: { type: Boolean, default: false },
    /** Optional error message to surface (e.g. failed publish). */
    errorMessage: { type: String, default: '' },
  },

  emits: ['play-again', 'back-to-editor', 'back-to-home', 'publish'],
};
</script>

<template>
  <div class="lc-overlay" role="dialog" aria-modal="true" aria-labelledby="lc-title">
    <div class="lc-panel glass-card">
      <h2 id="lc-title" class="lc-title">{{ $t('levelComplete.title') }}</h2>
      <p class="lc-subtitle">
        {{ mode === 'draft' ? $t('levelComplete.subtitleDraft') : $t('levelComplete.subtitlePublished') }}
      </p>

      <p v-if="errorMessage" class="lc-error">{{ errorMessage }}</p>

      <div class="lc-actions">
        <template v-if="mode === 'draft'">
          <button
            type="button"
            class="lc-btn"
            :disabled="publishing"
            @click="$emit('back-to-editor')"
          >
            {{ $t('levelComplete.backToEditor') }}
          </button>
          <button
            type="button"
            class="lc-btn"
            :disabled="publishing"
            @click="$emit('play-again')"
          >
            {{ $t('levelComplete.playAgain') }}
          </button>
          <button
            v-if="canPublish"
            type="button"
            class="lc-btn lc-btn-primary"
            :disabled="publishing"
            @click="$emit('publish')"
          >
            {{ publishing ? $t('levelComplete.publishing') : $t('levelComplete.publish') }}
          </button>
        </template>

        <template v-else>
          <button
            type="button"
            class="lc-btn"
            @click="$emit('back-to-home')"
          >
            {{ $t('levelComplete.backToHome') }}
          </button>
          <button
            type="button"
            class="lc-btn lc-btn-primary"
            @click="$emit('play-again')"
          >
            {{ $t('levelComplete.playAgain') }}
          </button>
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.lc-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background: radial-gradient(
    ellipse 80% 60% at 50% 60%,
    rgba(34, 197, 94, 0.18) 0%,
    rgba(0, 0, 0, 0.78) 70%
  );
  backdrop-filter: blur(6px) saturate(140%);
  -webkit-backdrop-filter: blur(6px) saturate(140%);
  z-index: 50;
  animation: lc-fade-in 0.3s ease-out;
}

.lc-panel {
  min-width: 280px;
  max-width: 90vw;
  padding: 1.75rem 2rem;
  border-radius: 18px;
  text-align: center;
  border: 1px solid rgba(34, 197, 94, 0.45);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.45),
    0 0 0 1px rgba(34, 197, 94, 0.15),
    0 0 24px rgba(34, 197, 94, 0.25),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.92);
}

.lc-title {
  margin: 0 0 0.35rem 0;
  font-size: 1.6rem;
  font-weight: 700;
  letter-spacing: 0.5px;
  color: #86efac;
  text-shadow: 0 0 14px rgba(34, 197, 94, 0.55);
}

.lc-subtitle {
  margin: 0 0 1.25rem 0;
  font-size: 0.95rem;
  color: rgba(255, 255, 255, 0.75);
}

.lc-error {
  margin: 0 0 1rem 0;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  background: rgba(220, 38, 38, 0.18);
  border: 1px solid rgba(220, 38, 38, 0.4);
  color: #fecaca;
  font-size: 0.85rem;
}

.lc-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
  justify-content: center;
}

.lc-btn {
  min-width: 9rem;
  padding: 0.6rem 1.1rem;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.18);
  color: rgba(255, 255, 255, 0.92);
  cursor: pointer;
  transition: background 0.2s ease, transform 0.15s ease, box-shadow 0.2s ease;
}

.lc-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-1px);
}

.lc-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.lc-btn-primary {
  background: rgba(34, 197, 94, 0.22);
  border-color: rgba(34, 197, 94, 0.55);
  color: #d1fae5;
  box-shadow:
    inset 0 1px 0 rgba(134, 239, 172, 0.35),
    0 2px 14px rgba(34, 197, 94, 0.25);
}

.lc-btn-primary:hover:not(:disabled) {
  background: rgba(34, 197, 94, 0.32);
  box-shadow:
    inset 0 1px 0 rgba(134, 239, 172, 0.5),
    0 4px 20px rgba(34, 197, 94, 0.4);
}

@keyframes lc-fade-in {
  from { opacity: 0; transform: scale(0.98); }
  to   { opacity: 1; transform: scale(1); }
}
</style>
