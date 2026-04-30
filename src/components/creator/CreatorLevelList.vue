<script>
/**
 * CreatorLevelList
 *
 * Displays a list of levels created by the authenticated user.
 * Emits events for publish, unpublish, and edit actions.
 * Shows loading, empty, and error states.
 */
export default {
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

    <ul v-else class="level-list">
      <li
        v-for="level in levels"
        :key="level.id"
        class="level-item dark glass-div rounded"
      >
        <div class="level-info">
          <span class="level-title">{{ level.title }}</span>
          <span
            class="level-status"
            :class="level.published ? 'published' : 'unpublished'"
          >
            {{ level.published ? "Published" : "Unpublished" }}
          </span>
        </div>

        <div class="level-actions">
          <button type="button" class="btn cursor-pointer ease-in duration-200" @click="$emit('delete', level)">
            Delete
          </button>

          <button type="button" class="btn cursor-pointer ease-in duration-200" @click="$emit('duplicate', level)">
            Duplicate
          </button>

          <button v-if="!level.published" type="button" class="btn cursor-pointer ease-in duration-200" @click="$emit('edit', level)">
            Edit Properties
          </button>

          <button v-else disabled type="button" class="btn cursor-not-allowed btn bg-gray-200" @click="$emit('edit', level)">
            Edit Properties
          </button>

          <button v-if="!level.published" type="button" class="btn cursor-pointer btn-editor ease-in duration-200" @click="$emit('editLayout', level)">
            Edit Layout
          </button>

          <button v-else disabled type="button" class="cursor-not-allowed btn bg-gray-200" @click="$emit('editLayout', level)">
            Edit Layout
          </button>
          <button
            v-if="!level.published && level.completedByCreator"
            type="button"
            class="btn cursor-pointer btn-publish ease-in duration-200"
            @click="$emit('publish', level)"
          >
            Publish
          </button>
          <button
            v-else-if="!level.published && !level.completedByCreator"
            type="button"
            disabled
            class="btn cursor-not-allowed bg-gray-200"
            title="Complete the level first to unlock publishing"
          >
            Publish
          </button>
          <button
            v-else
            type="button"
            class="btn cursor-pointer btn-unpublish ease-in duration-200"
            @click="$emit('unpublish', level)"
          >
            Unpublish
          </button>
        </div>
      </li>
    </ul>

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
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.level-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.level-status {
  font-size: 0.85rem;
}

.level-status.published {
  color: #2a7a2a;
}

.level-status.unpublished {
  color: #888;
}

.level-actions {
  display: flex;
  gap: 0.5rem;
}

.btn {
  padding: 0.35rem 0.75rem;
  border: 1px solid #bbb;
  border-radius: 4px;
  font-size: 0.85rem;
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
}

.btn:hover {
  background: #eee;
}

.dark .btn:hover {
  background: #9392928e;
}

.btn-editor {
  border-color: #1a5fa8;
  color: #1a5fa8;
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