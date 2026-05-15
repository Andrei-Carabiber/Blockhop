<template>
  <main>
    <div class="results-header">
      <span class="results-count">
        {{ results.length }} {{ $tc('search.results', results.length) }}
      </span>
    </div>

    <div v-if="loading" class="state-message">{{ $t('search.loading') }}</div>
    <div v-else-if="error" class="state-message error">{{ error }}</div>
    <div v-else-if="results.length === 0" class="state-message">{{ $t('search.noResults') }}</div>

    <div v-else class="results-grid">
      <PublishedLevelCard v-for="level in results" :key="level.id" :level="level" @select="goToLevel" />
    </div>
  </main>
</template>

<script>
import PublishedLevelCard from '@/components/levels/PublishedLevelCard.vue';
import { useSearchStore } from '@/stores/searchStore.js';

export default {
  name: 'SearchResultsView',
  components: { PublishedLevelCard },

  setup() {
    return {
      searchStore: useSearchStore(),
    };
  },

  computed: {
    results() {
      return this.searchStore.results;
    },

    loading() {
      return this.searchStore.loading;
    },

    error() {
      return this.searchStore.error;
    },
  },

  methods: {
    parseCriteriaFromQuery(query) {
      return {
        q: query.q || undefined,
        theme: query.theme || undefined,
        minClearRate: this.parseNumberOrUndefined(query.minClearRate),
        maxClearRate: this.parseNumberOrUndefined(query.maxClearRate),
        minAttempts: this.parseNumberOrUndefined(query.minAttempts),
        maxAttempts: this.parseNumberOrUndefined(query.maxAttempts),
        maxResults: this.parseNumberOrUndefined(query.maxResults),
      };
    },

    parseNumberOrUndefined(value) {
      if (value === undefined || value === null || value === '') {
        return undefined;
      }

      const numberValue = Number(value);
      return Number.isNaN(numberValue) ? undefined : numberValue;
    },

    async loadResultsFromRoute() {
      const criteria = this.parseCriteriaFromQuery(this.$route.query);
      this.searchStore.setCriteria(criteria);
      await this.searchStore.search();
    },

    goToLevel(id) {
      this.$router.push({
        name: 'play',
        params: { id },
      });
    },
  },

  mounted() {
    this.loadResultsFromRoute();
  },

  watch: {
    '$route.query': {
      handler() {
        this.loadResultsFromRoute();
      },
    },
  },
};
</script>


<style scoped>
main {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.results-header {
  display: flex;
  align-items: center;
  margin-bottom: 1.5rem;
  min-height: 1.5rem;
}

.results-count {
  font-size: 0.9rem;
  opacity: 0.6;
  font-weight: 500;
}

.state-message {
  text-align: center;
  padding: 4rem 1rem;
  opacity: 0.5;
  font-size: 1.1rem;
}

.state-message.error {
  opacity: 1;
  color: #a00;
}

.results-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}
</style>