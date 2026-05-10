<template>
  <main>
    <div class="results-header">
      <span class="results-count" v-if="results.length > 0">
        {{ results.length }} result{{ results.length === 1 ? '' : 's' }}
      </span>
    </div>

    <div v-if="loading" class="state-message">Loading…</div>

    <div v-else-if="error" class="state-message error">{{ error }}</div>

    <div v-else-if="results.length === 0" class="state-message">
      No level matches your search.
    </div>

    <div v-else class="results-grid">
      <PublishedLevelCard
        v-for="level in results"
        :key="level.id"
        :level="level"
        @select="goToLevel"
      />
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
    return { searchStore: useSearchStore() };
  },

  computed: {
    results(){ 
        return this.searchStore.results; 
    },
    loading(){
         return this.searchStore.loading;  
    },
    error(){ 
        return this.searchStore.error;   
    },
  },

  methods: {
    goToLevel(id) {
      this.$router.push({ name: 'play', params: { id } });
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