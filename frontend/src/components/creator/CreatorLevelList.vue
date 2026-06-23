<script>

import { TrashIcon, DocumentDuplicateIcon, Cog6ToothIcon, Squares2X2Icon } from '@heroicons/vue/24/solid';
/**
 * CreatorLevelList
 *
 * Displays a list of levels created by the authenticated user.
 * Emits events for publish, unpublish, and edit actions.
 * Shows loading, empty, and error states.
 */
export default {
  components: {
    TrashIcon,
    DocumentDuplicateIcon,
    Cog6ToothIcon,
    Squares2X2Icon
  },
  props: {
    /** Array of level objects to display */
    levels: { type: Array, required: true },
    /** Whether the list is currently loading */
    loading: { type: Boolean, default: false },
    /** Error message to display, or null if no error */
    error: { type: String, default: null },
  },
  emits: ['publish', 'unpublish', 'edit', 'editLayout', 'duplicate', 'delete'],
}
</script>

<template>

  <div class="creator-level-list">

    <div v-if="loading" class="state-message">
      {{ $t('studio.loading') }}
    </div>

    <div v-else-if="error" class="state-message error">
      {{ error }}
    </div>

    <div v-else-if="levels.length === 0" class="state-message">
      {{ $t('studio.noLevels') }}
    </div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-2 gap-3">

      <div v-for="level in levels" :key="level.id" class="level-item glass-div rounded-xl">
        <div class="level-info">
          <span class="level-title">{{ level.title }}</span>
          <div class="flex gap-1">
            <div class="level-status-circle" :class="level.published ? 'published' : 'unpublished'">&#9679</div>
            <div class="level-status" :class="level.published ? 'published' : 'unpublished'">
              {{ level.published ? $t('studio.myLevelPublished') : $t('studio.myLevelUnpublished') }}
            </div>
          </div>
        </div>
        <hr class="border-gray-300 my-2 -mx-4">

        <div class="flex justify-between">

          <div class="flex gap-2">
            <button type="button" class="btn-icon" @click="$emit('delete', level)" :title="$t('levels.duplicate')">
              <TrashIcon class="size-4"></TrashIcon>
            </button>

            <button type="button" class="btn-icon" @click="$emit('duplicate', level)" :title="$t('levels.duplicate')">
              <DocumentDuplicateIcon class="size-4"></DocumentDuplicateIcon>
            </button>

            <button type="button" class="btn-icon" :disabled="level.published"
              @click="$emit('edit', level)" :title="$t('common.close')">
              <Cog6ToothIcon class="size-4"></Cog6ToothIcon>
            </button>

          </div>

          <div class="flex gap-2 justify-around">
            <button type="button" class="btn-text-icon" :disabled="level.published"
              @click="$emit('editLayout', level)">
              <Squares2X2Icon class="size-4"></Squares2X2Icon>
              {{ $t('studio.editLayout') }}
            </button>

            <button
                v-if="!level.published"
                type="button"
                class="btn-text ease-in duration-200"
                :class="!level.published && level.completedByCreator ? 'cursor-pointer btn-publish' : 'cursor-not-allowed bg-slate-200 dark:bg-black/30'"
                :disabled="level.published || !level.completedByCreator"
                @click="$emit('publish', level)">
              {{ $t('studio.myLevelPublishButton') }}
            </button>
            <button v-else type="button" class="btn-text cursor-pointer ease-in duration-200"
              @click="$emit('unpublish', level)">
              {{ $t('studio.myLevelUnpublishButton') }}
            </button>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
.creator-level-list {
  width: 100%;
}

.state-message {
  padding: 1rem;
  color: #666;
  text-align: center;
}

.state-message.error {
  color: #a00;
}

.level-list {
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.level-item {
  display: flex;
  flex-direction: column;
  padding: 0.75rem 1rem;
}

.level-info {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.level-title {
  font-weight: 600;
  font-size: 1rem;
}

.level-status,
.level-status-circle {
  font-size: 0.85rem;
}

.level-status-circle.published {
  color: #2a7a2a;
}

.level-status-circle.unpublished {
  color: #888;
}

.level-status {
  color: #888;
}

.level-actions {
  display: flex;
  gap: 0.5rem;
}
</style>