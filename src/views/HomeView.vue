<template>
  <main>
    <div class="search-bar">
      <button class="search-button" type="button" @click="isSearchOpen = true">
        {{ $t('nav.search') }}
      </button>
    </div>

    <aside v-if="isSearchOpen" class="search-panel">
      <div class="search-panel-header">
        <h2>{{ $t('nav.search') }}</h2>
        <button type="button" @click="isSearchOpen = false">{{ $t('common.close') }}</button>
      </div>

      <p v-if="hasInvalidRanges" class="form-error">
        {{ $t('home.invalidRanges') }}
      </p>
      <p v-else-if="randomError" class="form-error">
        {{ randomError }}
      </p>

      <LevelSearchForm
        v-model:criteria="criteria"
        :invalid-ranges="hasInvalidRanges"
        @search="search"
        @search-random="playRandom"
        @reset="resetSearch"
      />
    </aside>

    <div class="home-content">
      <PublishedLevelList />
    </div>

  </main>
</template>

<script>
import PublishedLevelList from '@/components/levels/PublishedLevelList.vue';
import LevelSearchForm from '@/components/search/LevelSearchForm.vue';
import { useSearchStore } from '@/stores/searchStore.js';

export default {
  name: 'HomeView',

  components: {
    PublishedLevelList,
    LevelSearchForm,
  },

  setup() {
    return {
      searchStore: useSearchStore(),
    };
  },

  data() {
    return {
      isSearchOpen: false,
      randomError: '',
    };
  },

  computed: {
    criteria: {
      get() {
        return this.searchStore.criteria;
      },
      set(criteria) {
        this.searchStore.setCriteria(criteria);
      },
    },

    hasInvalidRanges() {
      return (
        this.isInvertedRange(this.criteria.minClearRate, this.criteria.maxClearRate) ||
        this.isInvertedRange(this.criteria.minAttempts, this.criteria.maxAttempts)
      );
    },
  },

  methods: {
    isInvertedRange(min, max) {
      return min !== undefined && max !== undefined && Number(min) > Number(max);
    },

    cleanCriteria(criteria) {
      return Object.fromEntries(
        Object.entries(criteria).filter(([, value]) => (
          value !== undefined &&
          value !== null &&
          value !== ''
        ))
      );
    },

    search() {
      this.randomError = '';

      if (this.hasInvalidRanges) {
        return;
      }

      this.$router.push({
        name: 'search',
        query: this.cleanCriteria(this.criteria),
      });
    },

    async playRandom() {
      this.randomError = '';

      if (this.hasInvalidRanges) {
        return;
      }

      const level = await this.searchStore.randomMatch();
      const levelId = level?.id;

      if (levelId) {
        this.$router.push({
          name: 'play',
          params: { id: levelId },
        });
        return;
      }

      this.randomError = this.searchStore.error || this.$t('home.noMatchingLevel');
    },

    resetSearch() {
      this.randomError = '';
      this.searchStore.resetCriteria();
    },
  },
};
</script>

<style scoped>
main {
  text-align: center;
  padding-top: 5vh;
}

.search-bar {
  margin-bottom: 1.5rem;
}

.search-button,
.search-panel button {
  padding: 0.5rem 1rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  background: white;
  color: black;
}

.search-button {
  font-size: 1rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.search-panel {
  position: fixed;
  top: 0;
  right: 0;
  width: 420px;
  max-width: 100vw;
  box-sizing: border-box;
  height: 100vh;
  padding: 1.5rem;
  border-left: 1px solid #ddd;
  background: white;
  color: black;
  z-index: 1000;
  overflow-y: auto;
  text-align: left;
  box-shadow: -8px 0 24px rgba(0, 0, 0, 0.12);
}

.search-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.search-panel-header h2 {
  margin: 0;
  font-size: 1.25rem;
}

.search-panel button {
  padding: 0.5rem 1rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  background: white;
  color: black;
}

.form-error {
  color: #a00;
  margin-bottom: 1rem;
}

.home-content {
  max-width: 1200px;
  margin: 0 auto;
}

</style>
