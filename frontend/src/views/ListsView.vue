<template>
  <div>
    <div class="filter-buttons">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        :class="['filter-btn', { active: activeTab === tab.key }]"
        @click="setTab(tab.key)"
      >
        {{ tab.label }}
      </button>
    </div>
    
    <div v-if="loading">{{ $t('lists.loading') }}</div>
    <div v-else-if="error">{{ error }}</div>
    <div v-else-if="levels.length === 0">{{ $t('lists.noLevels') }}</div>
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
import userApi from "@/services/userApi";
import PublishedLevelCard from '../components/levels/PublishedLevelCard.vue';

export default {
  components: { PublishedLevelCard },
  data() {
    return {
      levels: [],
      loading: false,
      error: null,
      activeTab: 'favorites',
      tabs: [
        { key: 'favorites', label: this.$t('lists.favorites') },
        { key: 'liked',     label: this.$t('lists.liked') },
        { key: 'disliked',  label: this.$t('lists.disliked') },
      ],
    };
  },
  methods: {
    setTab(tab) {
      if (this.activeTab === tab) return;
      this.activeTab = tab;
      this.fetchLevels();
    },
    async fetchLevels() {
      this.loading = true;
      this.error = null;
      try {
        if (this.activeTab === 'favorites') {
          this.levels = await userApi.getFavorites();
        } else if (this.activeTab === 'liked') {
          this.levels = await userApi.getLiked();
        } else if (this.activeTab === 'disliked') {
          this.levels = await userApi.getDisliked();
        }
      } catch (err) {
        console.log(err);
        this.error = "Failed to load levels.";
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
  },
};
</script>

<style scoped>
.filter-buttons {
  display: flex;
  gap: 8px;
  margin-bottom: 1.5rem;
}

.filter-btn {
  padding: 8px 20px;
  border: 2px solid #ccc;
  border-radius: 20px;
  background: transparent;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.2s ease;
  color: inherit;
}

.filter-btn:hover {
  border-color: #888;
}

.filter-btn.active {
  background: #333;
  border-color: #333;
  color: #fff;
}

.list {
  display: flex;
  flex-direction: column;
}
</style>