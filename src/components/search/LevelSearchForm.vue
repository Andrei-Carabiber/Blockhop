<template>
  <form @submit.prevent="$emit('search')">

    <div class="form-group">
      <label for="q">Search</label>
      <input
        id="q"
        type="text"
        :value="criteria.q"
        @input="update('q', $event.target.value)"
        placeholder="Search by description..."
      />
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minClearRate">Min clear rate</label>
        <input
          id="minClearRate"
          type="number"
          min="0"
          max="1"
          step="0.01"
          :value="criteria.minClearRate"
          @input="update('minClearRate', parseFloatOrUndefined($event.target.value))"
          placeholder="0"
        />
      </div>
      <div class="form-group">
        <label for="maxClearRate">Max clear rate</label>
        <input
          id="maxClearRate"
          type="number"
          min="0"
          max="1"
          step="0.01"
          :value="criteria.maxClearRate"
          @input="update('maxClearRate', parseFloatOrUndefined($event.target.value))"
          placeholder="1"
        />
      </div>
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minAttempts">Min attempts</label>
        <input
          id="minAttempts"
          type="number"
          min="0"
          :value="criteria.minAttempts"
          @input="update('minAttempts', parseIntOrUndefined($event.target.value))"
          placeholder="0"
        />
      </div>
      <div class="form-group">
        <label for="maxAttempts">Max attempts</label>
        <input
          id="maxAttempts"
          type="number"
          min="0"
          :value="criteria.maxAttempts"
          @input="update('maxAttempts', parseIntOrUndefined($event.target.value))"
          placeholder="Any"
        />
      </div>
    </div>

    <div class="form-group">
      <label>Themes</label>
      <div class="theme-checkboxes">
        <label
          v-for="theme in THEMES"
          :key="theme.value"
          class="checkbox-label"
        >
          <input
            type="checkbox"
            :value="theme.value"
            :checked="selectedThemes.includes(theme.value)"
            @change="toggleTheme(theme.value)"
          />
          {{ theme.label }}
        </label>
      </div>
    </div>

    <div class="form-group">
      <label for="maxResults">Max results</label>
      <input
        id="maxResults"
        type="number"
        min="1"
        :value="criteria.maxResults"
        @input="update('maxResults', parseIntOrUndefined($event.target.value))"
        placeholder="200"
      />
    </div>

    <div class="form-actions">
      <button type="submit">Search</button>
      <button type="button" @click="$emit('search-random')">Random</button>
      <button type="button" @click="$emit('reset')">Reset</button>
    </div>

  </form>
</template>

<script>
const THEMES = [
  { value: 'GROUND', label: 'Ground' },
  { value: 'DIRT',   label: 'Dirt'   },
  { value: 'SAND',   label: 'Sand'   },
  { value: 'SNOW',   label: 'Snow'   },
  { value: 'STONE',  label: 'Stone'  },
  { value: 'CASTLE', label: 'Castle' },
];

export default {
  name: 'LevelSearchForm',

  props: {
    criteria: {
      type: Object,
      default: () => ({
        q:            undefined,
        minClearRate: undefined,
        maxClearRate: undefined,
        minAttempts:  undefined,
        maxAttempts:  undefined,
        themes:       undefined,
        maxResults:   undefined,
      }),
    },
  },

  emits: ['update:criteria', 'search', 'search-random', 'reset'],

  data() {
    return { THEMES };
  },

  computed: {
    // themes is stored as a comma-separated string e.g. "GROUND,SNOW"
    // split it into an array for the checkboxes
    selectedThemes() {
      if (!this.criteria.themes) return THEMES.map(t => t.value); // all selected by default
      return this.criteria.themes.split(',').map(t => t.trim()).filter(Boolean);
    },
  },

  methods: {
    // Emit a full updated criteria object with one field changed
    update(field, value) {
      this.$emit('update:criteria', { ...this.criteria, [field]: value });
    },

    toggleTheme(theme) {
      const current = new Set(this.selectedThemes);
      if (current.has(theme)) {
        current.delete(theme);
      } else {
        current.add(theme);
      }
      // If all themes selected, set to undefined so the backend uses its default
      const allSelected = current.size === THEMES.length;
      this.update('themes', allSelected ? undefined : [...current].join(','));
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
.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.25rem;
  font-weight: bold;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  background: var(--color-background);
  color: var(--color-text);
  box-sizing: border-box;
}

.form-row {
  display: flex;
  gap: 1rem;
}

.form-row .form-group {
  flex: 1;
}

.theme-checkboxes {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-weight: normal;
  cursor: pointer;
}

.form-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}

.form-actions button {
  padding: 0.5rem 1rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  cursor: pointer;
  background: var(--color-background);
  color: var(--color-text);
}

.form-actions button[type="submit"] {
  background: var(--color-text);
  color: var(--color-background);
}
</style>