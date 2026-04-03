<template>
  <RouterLink to="/">Go back</RouterLink>

  <div class="flex justify-center items-center pt-12">
    <div v-if="loading">Loading level details...</div>

    <div v-else-if="error">
      {{ error }}
    </div>

    <div v-else-if="level" class="w-full max-w-4/5">
      <LevelDetailsPanel :level="level"/>
    </div>

    <div v-else>
      Something went wrong
    </div>
  </div>

</template>

<script>

import {getLevelById} from '@/services/publishedLevelsApi';
import LevelDetailsPanel from '@/components/levels/LevelDetailsPanel.vue';

export default {
  name: 'AboutView',
  components: {
    LevelDetailsPanel
  },
  data() {
    return {
      level: null,
      loading: true,
      error: null
    };
  },
  methods: {
    async fetchLevelData() {
      this.loading = true;
      this.error = null;

      const levelId = this.$route.params.id;

      if (!levelId) {
        this.error = "No level ID provided.";
        this.loading = false;
        return;
      }

      try {
        const data = await getLevelById(levelId);
        this.level = data;
      } catch (err) {
        this.error = "Could not load level. Please try again later.";
        console.error("Fetch error:", err);
      } finally {
        this.loading = false;
      }
    },
  },
  mounted() {
    this.fetchLevelData();
  }
};
</script>

<style>

</style>
