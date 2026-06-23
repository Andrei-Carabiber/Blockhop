<template>
  <form @submit.prevent="$emit('search')">

    <div class="form-group">
      <label for="q">{{ $t("search.search") }}</label>
      <input id="q" type="text" :value="criteria.q" @input="update('q', $event.target.value)"
        :placeholder="$t('search.placeholder')" />
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minClearRate">{{ $t("search.minClearRate") }}</label>
        <input id="minClearRate" type="number" min="0" max="1" step="0.01" :value="criteria.minClearRate"
          @input="update('minClearRate', parseFloatOrUndefined($event.target.value))" :placeholder="$t('search.minPlaceholder')" />
      </div>
      <div class="form-group">
        <label for="maxClearRate">{{ $t("search.maxClearRate") }}</label>
        <input id="maxClearRate" type="number" min="0" max="1" step="0.01" :value="criteria.maxClearRate"
          @input="update('maxClearRate', parseFloatOrUndefined($event.target.value))" :placeholder="$t('search.maxPlaceholder')" />
      </div>
    </div>

    <div class="form-row">
      <div class="form-group">
        <label for="minAttempts">{{ $t("search.minAttempts") }}</label>
        <input id="minAttempts" type="number" min="0" :value="criteria.minAttempts"
          @input="update('minAttempts', parseIntOrUndefined($event.target.value))" :placeholder="$t('search.minPlaceholder')" />
      </div>
      <div class="form-group">
        <label for="maxAttempts">{{ $t("search.maxAttempts") }}</label>
        <input id="maxAttempts" type="number" min="0" :value="criteria.maxAttempts"
          @input="update('maxAttempts', parseIntOrUndefined($event.target.value))" :placeholder="$t('search.anyPlaceholder')" />
      </div>
    </div>

    <div class="form-group">
      <label for="theme">{{ $t("editor.theme") }}</label>
      <select id="theme" :value="criteria.theme" @change="update('theme', $event.target.value || undefined)">
        <option value="">{{ $t("search.anyTheme") }}</option>
        <option v-for="theme in THEMES" :key="theme.value" :value="theme.value">
          {{ $t(theme.label) }}
        </option>
      </select>
    </div>

    <div class="form-group">
      <label for="maxResults">{{ $t("search.maxResults") }}</label>
      <input id="maxResults" type="number" min="1" :value="criteria.maxResults"
        @input="update('maxResults', parseIntOrUndefined($event.target.value))" :placeholder="$t('search.defaultMaxResults')" />
    </div>

    <div class="form-actions">
      <button type="submit" :disabled="invalidRanges">{{ $t("search.search") }}</button>
      <button type="button" :disabled="invalidRanges" @click="$emit('search-random')">{{ $t("search.playRandom") }}</button>
      <button type="button" @click="$emit('reset')">{{ $t("search.reset") }}</button>
    </div>

  </form>
</template>

<script>
const THEMES = [
  { value: 'GROUND', label: 'editor.themeGround' },
  { value: 'DIRT', label: 'editor.themeDirt' },
  { value: 'SAND', label: 'editor.themeSand' },
  { value: 'SNOW', label: 'editor.themeSnow' },
  { value: 'STONE', label: 'editor.themeStone' },
  { value: 'CASTLE', label: 'editor.themeCastle' },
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
