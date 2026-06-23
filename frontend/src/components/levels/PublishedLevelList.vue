<template>
  <div>
    <div class="sorting">
      <label for="sort">{{ $t('levels.sortBy') }}: </label>
      <select v-model="sortOption" @change="fetchLevels">
        <option value="ATTEMPTS">{{ $t('levels.popularity') }}</option>
        <option value="RATIO">{{ $t('levels.clearRate') }}</option>
      </select>
      <select v-model="sortDirection" @change="fetchLevels">
        <option :value="true">{{ $t('levels.desc') }}</option>
        <option :value="false">{{ $t('levels.asc') }}</option>
      </select>
    </div>

    <div v-if="loading">{{ $t('levels.loading') }}</div>

    <div v-else-if="error">{{ error }}</div>

    <div v-else-if="levels.length === 0">{{ $t('levels.noLevels') }}</div>

    <div v-else>
      <div class="list gap-5">
        <PublishedLevelCard
            v-for="level in levels"
            :key="level.id"
            :level="level"
            @select="goToDetails"
        />
      </div>
    </div>
  </div>
</template>

<script>
import {getAllLevels} from '@/services/publishedLevelsApi';
import PublishedLevelCard from './PublishedLevelCard.vue';

export default {
  components: { PublishedLevelCard },
  data() {
    return {
      levels: [],
      loading: false,
      error: null,
      sortOption: 'ATTEMPTS',
      sortDirection: true
    };
  },
  methods: {
    async fetchLevels() {
      this.loading = true;
      this.error = null;
      try {
        this.levels = await getAllLevels(this.sortOption, this.sortDirection);
      } catch (err) {
        this.error = this.$t('levels.error');
      } finally {
        this.loading = false;
      }
    },
    goToDetails(id) {
      this.$router.push({ name: 'about', params: { id } });
    },
  },
  mounted() {
    this.fetchLevels();
  }
}
</script>

<style scoped>

.list {
  display: flex;
  flex-direction: column;
}

.sorting {
  margin-bottom: 25px;
}

select {
  margin: 5px;
}
</style>