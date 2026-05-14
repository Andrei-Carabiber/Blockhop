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
      Loading your levels...
    </div>

    <div v-else-if="error" class="state-message error">
      {{ error }}
    </div>

    <div v-else-if="levels.length === 0" class="state-message">
      You have not created any levels yet.
    </div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-2 gap-3">

      <div v-for="level in levels" :key="level.id" class="level-item dark glass-div rounded-xl">
        <div class="level-info">
          <span class="level-title">{{ level.title }}</span>
          <div class="flex gap-1">
            <div class="level-status-circle" :class="level.published ? 'published' : 'unpublished'">&#9679</div>
            <div class="level-status" :class="level.published ? 'published' : 'unpublished'">
              {{ level.published ? "Published" : "Unpublished" }}
            </div>
          </div>
        </div>
        <hr class="border-gray-300 my-2 -mx-4">

        <div class="flex justify-between">

          <div class="flex gap-2">
            <button type="button" class="btn cursor-pointer ease-in duration-200" @click="$emit('delete', level)">
              <TrashIcon class="size-4"></TrashIcon>
            </button>

            <button type="button" class="btn cursor-pointer ease-in duration-200" @click="$emit('duplicate', level)">
              <DocumentDuplicateIcon class="size-4"></DocumentDuplicateIcon>
            </button>

            <button type="button" class="btn ease-in duration-200"
              :class="level.published ? 'cursor-not-allowed bg-gray-200' : 'cursor-pointer'" :disabled="level.published"
              @click="$emit('edit', level)">
              <Cog6ToothIcon class="size-4"></Cog6ToothIcon>
            </button>

          </div>

          <div class="flex gap-2 justify-around">
            <button type="button" class="btn ease-in duration-200"
              :class="level.published ? 'cursor-not-allowed bg-gray-200' : 'cursor-pointer'" :disabled="level.published"
              @click="$emit('editLayout', level)">
              <Squares2X2Icon class="size-4"></Squares2X2Icon>
              Edit layout
            </button>

            <button  v-if="!level.published" type="button" class="btn ease-in duration-200" :class="!level.published && level.completedByCreator ? 'cursor-pointer' : 'cursor-not-allowed bg-gray-200'" @click="$emit('publish', level)">
              Publish
            </button>
            <button v-else type="button" class="btn cursor-pointer btn-unpublish ease-in duration-200"
              @click="$emit('unpublish', level)">
              Unpublish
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

.btn {
  padding: 0.5rem 0.5rem;
  border: 1px solid #bbb;
  border-radius: 8px;
  font-size: 0.85rem;
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  display: flex;
  column-gap: 5px;
  justify-content: center;
  align-items: center;
}

.btn:hover {
  background: #eee;
}

.dark .btn:hover {
  background: #9392928e;
}

.dark .btn-editor {
  color: rgb(47, 122, 201);
}

.btn-editor:hover {
  background: #e8f0fb;
}

.dark .btn-editor:hover {
  background: #92bfff;
}

.btn-publish {
  border-color: #2a7a2a;
  color: #2a7a2a;
}

.btn-publish:hover {
  background: #eaf4ea;
}

.dark .btn-publish:hover {
  background: #79ff79;
}

.btn-unpublish {
  border-color: #a00;
  color: #a00;
}

.btn-unpublish:hover {
  background: #fdecea;
}

.dark .btn-unpublish:hover {
  background: #ff7161;
}
</style>