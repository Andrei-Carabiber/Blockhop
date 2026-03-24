<template>
  <div>
    <div v-if="loading">Loading levels...</div>

    <div v-else-if="error">{{ error }}</div>

    <div v-else-if="levels.length === 0">No levels published yet.</div>

    <div v-else>
      <div>
        <button @click="fetchLevels('popularity')">Top Popular</button>
      </div>

      <div class="list">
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
import publishedLevelsApi from '@/services/publishedLevelsApi';
import PublishedLevelCard from './PublishedLevelCard.vue';

export default {
  components: { PublishedLevelCard },
  data() {
    return {
      levels: [],
      loading: false,
      error: null
    };
  },
  methods: {
    async fetchLevels() {
      this.loading = true;
      this.error = null;
      try {
        this.levels = await publishedLevelsApi.getAllLevels();
      } catch (err) {
        this.error = "Failed to load levels.";
      } finally {
        this.loading = false;
      }
    },
    goToDetails(id) {
      this.$router.push({ name: 'about', query: { id } });
    }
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
</style>