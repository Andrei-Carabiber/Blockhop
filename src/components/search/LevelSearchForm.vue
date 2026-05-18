<template>
  <form @submit.prevent="$emit('search')">

    <div class="form-group">
      <label for="q">Search</label>
      <input id="q" type="text" :value="criteria.q" @input="update('q', $event.target.value)"
        placeholder="Search by description..." />
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minClearRate">Min clear rate</label>
        <input id="minClearRate" type="number" min="0" max="1" step="0.01" :value="criteria.minClearRate"
          @input="update('minClearRate', parseFloatOrUndefined($event.target.value))" placeholder="0" />
      </div>
      <div class="form-group">
        <label for="maxClearRate">Max clear rate</label>
        <input id="maxClearRate" type="number" min="0" max="1" step="0.01" :value="criteria.maxClearRate"
          @input="update('maxClearRate', parseFloatOrUndefined($event.target.value))" placeholder="1" />
      </div>
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minAttempts">Min attempts</label>
        <input id="minAttempts" type="number" min="0" :value="criteria.minAttempts"
          @input="update('minAttempts', parseIntOrUndefined($event.target.value))" placeholder="0" />
      </div>
      <div class="form-group">
        <label for="maxAttempts">Max attempts</label>
        <input id="maxAttempts" type="number" min="0" :value="criteria.maxAttempts"
          @input="update('maxAttempts', parseIntOrUndefined($event.target.value))" placeholder="Any" />
      </div>
    </div>

    <div class="form-group">
      <label for="theme">Theme</label>
      <select id="theme" :value="criteria.theme" @change="update('theme', $event.target.value || undefined)">
        <option value="">Any theme</option>
        <option v-for="theme in THEMES" :key="theme.value" :value="theme.value">
          {{ theme.label }}
        </option>
      </select>
    </div>

    <div class="form-group">
      <label for="maxResults">Max results</label>
      <input id="maxResults" type="number" min="1" :value="criteria.maxResults"
        @input="update('maxResults', parseIntOrUndefined($event.target.value))" placeholder="200" />
    </div>

    <div class="form-actions">
      <button type="submit" :disabled="invalidRanges">Search</button>
      <button type="button" :disabled="invalidRanges" @click="$emit('search-random')">Play random</button>
      <button type="button" @click="$emit('reset')">Reset</button>
    </div>

  </form>
</template>

<script>
const THEMES = [
  { value: 'GROUND', label: 'Ground' },
  { value: 'DIRT', label: 'Dirt' },
  { value: 'SAND', label: 'Sand' },
  { value: 'SNOW', label: 'Snow' },
  { value: 'STONE', label: 'Stone' },
  { value: 'CASTLE', label: 'Castle' },
];

export default {
  name: 'LevelSearchForm',

  props: {
    criteria: {
      type: Object,
      default: () => ({
        q: undefined,
        minClearRate: undefined,
        maxClearRate: undefined,
        minAttempts: undefined,
        maxAttempts: undefined,
        theme: undefined,
        maxResults: undefined,
      }),
    },
    invalidRanges: {
      type: Boolean,
      default: false,
    },
  },

  emits: ['update:criteria', 'search', 'search-random', 'reset'],

  data() {
    return { THEMES };
  },

  methods: {
    // Emit a full updated criteria object with one field changed
    update(field, value) {
      this.$emit('update:criteria', { ...this.criteria, [field]: value });
    },

    parseFloatOrUndefined(value) {
      const n = parseFloat(value);
      return isNaN(n) ? undefined : n;
    },

    parseIntOrUndefined(value) {
      const n = parseInt(value);
      return isNaN(n) ? undefined : n;
    },
  },
};
</script>

<style scoped>

@import "tailwindcss";

@tailwind base;
@tailwind components;
@tailwind utilities;

.form-row {
  @apply flex gap-4;
}
.form-row .form-group {
  @apply flex-1;
}
.form-actions {
  @apply mt-4 flex gap-2;
}

</style>
