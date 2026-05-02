<template>
  <div class="dashboard">
    <h1 class="font-semibold">My Dashboard</h1>

    <section class="stats">
      <div class="stat-item">
        <span class="stat-value">{{ levelsPlayed }}</span>
        <span class="stat-label">Levels Played</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ levelsCompleted }}</span>
        <span class="stat-label">Levels Completed</span>
      </div>
    </section>

    <section class="created-levels">
      <div class="section-header">
        <h2 class="font-semibold">My Levels</h2>
        <button class="glass-card text-title bg-gray-100 rounded px-5 py-2 flex gap-1 hover:bg-gray-200 ease-in duration-200" @click="createNew">New Level</button>
      </div>

      <p v-if="loading">Loading...</p>
      <p v-else-if="error" class="error">{{ error }}</p>

      <template v-else-if="levels.length > 0">
        <CreatorLevelList :levels="levels" @publish="handlePublish" @unpublish="handleUnpublish" @edit="handleEdit"
          @duplicate="handleDuplicate" @delete="handleDelete" @editLayout="handleEditLayout" />
      </template>
      <p v-else>No levels created yet.</p>
    </section>

    <p v-if="actionError" class="error">{{ actionError }}</p>
  </div>
</template>

<script>
import CreatorLevelList from '@/components/creator/CreatorLevelList.vue'
import { generateThumbnail } from '@/components/levelPlayer/thumbnail';
import creatorLevelsApi from '@/services/creatorLevelsApi';
import { getLevelPlayable } from '@/services/publishedLevelsApi';
import translateLevelToTiledJSON from '@/utils/levelTranslator';

export default {
  components: {
    CreatorLevelList,
  },
  data() {
    return {
      levels: [],
      loading: true,
      error: '',
      actionError: '',
      levelsPlayed: 0,
      levelsCompleted: 0,
    }
  },
  async mounted() {
    await this.loadProfile()
    await this.loadLevels()
  },
  methods: {
    async loadProfile() {
      try {
        const stats = await creatorLevelsApi.getUserStats()
        this.levelsPlayed = stats.levelsPlayed ?? 0
        this.levelsCompleted = stats.levelsCompleted ?? 0
      } catch {
        // Stats not available yet
      }
    },
    async loadLevels() {
      this.loading = true
      this.error = ''
      try {
        this.levels = await creatorLevelsApi.getLevelsCreatedByUser('me')
      } catch {
        this.error = 'Failed to load levels.'
      } finally {
        this.loading = false
      }
    },
    async createNew() {
      this.actionError = ''
      try {
        const newLevel = await creatorLevelsApi.createLevel('Untitled Level', '', { type: 'NONE', targetValue: 0 })
        this.$router.push({ name: 'editMetadata', params: { id: newLevel.id } })
      } catch {
        this.actionError = 'Failed to create level.'
      }
    },
    async handlePublish(level) {
      this.actionError = ''
      try {
        const rawLevel = await getLevelPlayable(level.id);
        const mapData = translateLevelToTiledJSON(rawLevel);

        const blob = await generateThumbnail({
          width: 1536,
          height: 768,
          mapData,
        });
        await creatorLevelsApi.uploadLevelThumbnail(level.id, blob);

        await creatorLevelsApi.publishLevel(level.id);

        await this.loadLevels();
      } catch (error) {
        console.error(error);
        this.actionError = 'Failed to publish level. Make sure you have completed it first.'
      }
    },
    async handleUnpublish(level) {
      this.actionError = ''
      try {
        await creatorLevelsApi.unpublishLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = 'Failed to unpublish level.'
      }
    },
    handleEdit(level) {
      this.$router.push({ name: 'editMetadata', params: { id: level.id } })
    },
    handleEditLayout(level) {
      this.$router.push({ name: 'editor', params: { levelId: level.id } })
    },
    async handleDuplicate(level) {
      this.actionError = ''
      try {
        await creatorLevelsApi.duplicateLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = 'Failed to duplicate level.'
      }
    },
    async handleDelete(level) {
      this.actionError = ''
      try {
        await creatorLevelsApi.deleteLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = 'Failed to delete level.'
      }
    }
  },
}
</script>

<style scoped>
.dashboard {
  max-width: 800px;
  margin: 0 auto;
  padding: 1rem;
}

.stats {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 1rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  min-width: 120px;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: bold;
}

.stat-label {
  font-size: 0.85rem;
  color: var(--color-text);
  opacity: 0.7;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.error {
  color: red;
}
</style>
