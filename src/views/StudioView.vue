<template>
  <div class="studio">

    <section class="stats">
      <div class="stat-item glass-div-lite">
        <span class="stat-label">{{ $t('studio.levelsPlayed') }}</span>
        <span class="stat-value">{{ levelsPlayed }}</span>
        <span class="stat-desc">{{ $t('studio.allTime') }}</span>

        <div class="stat-bar" :class="levelsPlayedBarClass"></div>
      </div>

      <div class="stat-item glass-div-lite">
        <span class="stat-label">{{ $t('studio.levelsCompleted') }}</span>
        <span class="stat-value">{{ levelsCompleted }}</span>
        <span class="stat-desc">{{ completitionRate }}{{ $t('studio.completionRate') }}</span>

        <div class="stat-bar" :class="completionRateBarClass"></div>
      </div>

      <div class="stat-item glass-div-lite">
        <span class="stat-label">{{ $t('studio.myLevels') }}</span>
        <span class="stat-value">{{ levels.length ?? '0' }}</span>
        <span class="stat-desc">{{ levelsPublishedCount ?? '0' }} {{ $t('studio.published') }}</span>

        <div class="stat-bar" :class="levelsPublishedBarClass"></div>
      </div>

      <div class="stat-item glass-div-lite">
        <span class="stat-label">{{ $t('studio.totalLikes') }}</span>
        <span class="stat-value">{{ likesReceived }}</span>
        <span class="stat-desc">{{ likesReceivedRatio }}{{ $t('studio.likesRatio') }}</span>

        <div class="stat-bar" :class="likesRatioBarClass"></div>
      </div>
    </section>

    <section class="created-levels">
      <div class="section-header">
        <h2 class="font-semibold">{{ $t('studio.myLevels') }}</h2>

        <button
          class="new-level-btn glass-card text-title rounded px-5 py-2 flex gap-1 hover:bg-gray-200 hover:cursor-pointer ease-in duration-200"
          @click="createNew"
        >
          <PlusIcon class="size-4"></PlusIcon>
          {{ $t('studio.create') }}
        </button>
      </div>

      <p v-if="loading">{{ $t('studio.loading') }}</p>

      <p v-else-if="error" class="error">
        {{ error }}
      </p>

      <template v-else-if="levels.length > 0">
        <CreatorLevelList
          :levels="levels"
          @publish="handlePublish"
          @unpublish="handleUnpublish"
          @edit="handleEdit"
          @duplicate="handleDuplicate"
          @delete="handleDelete"
          @editLayout="handleEditLayout"
        />
      </template>

      <p v-else>{{ $t('studio.noLevels') }}</p>
    </section>

    <p v-if="actionError" class="error">
      {{ actionError }}
    </p>
  </div>
</template>

<script>
import CreatorLevelList from '@/components/creator/CreatorLevelList.vue'
import { generateThumbnail } from '@/components/levelPlayer/thumbnail'
import creatorLevelsApi from '@/services/creatorLevelsApi'
import { getLevelPlayable } from '@/services/publishedLevelsApi'
import translateLevelToTiledJSON from '@/utils/levelTranslator'
import { PlusIcon } from '@heroicons/vue/24/solid';

export default {
  components: {
    CreatorLevelList,
    PlusIcon
  },

  data() {
    return {
      levels: [],
      loading: true,
      error: '',
      actionError: '',

      levelsPlayed: 0,
      levelsCompleted: 0,
      completitionRate: 0,

      levelsPublishedCount: 0,

      likesReceived: 0,
      totalReactions: 0,
      likesReceivedRatio: 0,
    }
  },

  computed: {
    /*
      LEVELS PLAYED THRESHOLDS
      0-4     = gray
      5-9   = red
      10-19  = yellow
      20+    = green
    */
    levelsPlayedBarClass() {
      if (this.levelsPlayed >= 20) return 'bar-green'
      if (this.levelsPlayed >= 10) return 'bar-yellow'
      if (this.levelsPlayed >= 5) return 'bar-red'

      return 'bar-gray'
    },

    /*
      COMPLETION RATE THRESHOLDS
      0-39%   = red
      40-69%  = yellow
      70%+    = green
    */
    completionRateBarClass() {
      if (this.completitionRate >= 70) return 'bar-green'
      if (this.completitionRate >= 40) return 'bar-yellow'
      if (this.completitionRate > 0) return 'bar-red'

      return 'bar-gray'
    },

    /*
      PUBLISHED LEVELS THRESHOLDS
      0       = gray
      1-2     = red
      3-9     = yellow
      10+     = green
    */
    levelsPublishedBarClass() {
      if (this.levelsPublishedCount >= 10) return 'bar-green'
      if (this.levelsPublishedCount >= 3) return 'bar-yellow'
      if (this.levelsPublishedCount >= 1) return 'bar-red'

      return 'bar-gray'
    },

    /*
      LIKE RATIO THRESHOLDS
      0-49%   = red
      50-79%  = yellow
      80%+    = green
    */
    likesRatioBarClass() {
      if (this.likesReceivedRatio >= 80) return 'bar-green'
      if (this.likesReceivedRatio >= 50) return 'bar-yellow'
      if (this.likesReceivedRatio > 0) return 'bar-red'

      return 'bar-gray'
    },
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

        this.completitionRate =
          this.levelsPlayed > 0
            ? (
                (this.levelsCompleted / this.levelsPlayed) *
                100
              ).toFixed(0)
            : 0
      } catch {
        // Stats not available yet
      }
    },

    async loadLevels() {
      this.loading = true
      this.error = ''

      try {
        this.levels = await creatorLevelsApi.getLevelsCreatedByUser('me')

        this.levelsPublishedCount =
          this.levels.filter(level => level.published).length

        this.likesReceived = this.levels.reduce(
          (accumulator, currentLevel) =>
            accumulator + currentLevel.likes,
          0
        )

        this.totalReactions = this.levels.reduce(
          (accumulator, currentLevel) =>
            accumulator +
            currentLevel.likes +
            currentLevel.dislikes,
          0
        )

        this.likesReceivedRatio =
          this.totalReactions > 0
            ? (
                (this.likesReceived / this.totalReactions) *
                100
              ).toFixed(0)
            : 0
      } catch {
        this.error = this.$t('studio.error') || 'Failed to load levels.'
      } finally {
        this.loading = false
      }
    },

    async createNew() {
      this.actionError = ''

      try {
        const newLevel = await creatorLevelsApi.createLevel(
          'Untitled Level',
          '',
          { type: 'NONE', targetValue: 0 }
        )

        this.$router.push({
          name: 'editMetadata',
          params: { id: newLevel.id },
        })
      } catch {
        this.actionError = this.$t('studio.createError')
      }
    },

    async handlePublish(level) {
      this.actionError = ''

      try {
        const rawLevel = await getLevelPlayable(level.id)
        const mapData = translateLevelToTiledJSON(rawLevel)

        const blob = await generateThumbnail({
          width: 1536,
          height: 768,
          mapData,
        })

        await creatorLevelsApi.uploadLevelThumbnail(level.id, blob)

        await creatorLevelsApi.publishLevel(level.id)

        await this.loadLevels()
      } catch (error) {
        console.error(error)

        this.actionError = this.$t('studio.publishError')
      }
    },

    async handleUnpublish(level) {
      this.actionError = ''

      try {
        await creatorLevelsApi.unpublishLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = this.$t('studio.unpublishError')
      }
    },

    handleEdit(level) {
      this.$router.push({
        name: 'editMetadata',
        params: { id: level.id },
      })
    },

    handleEditLayout(level) {
      this.$router.push({
        name: 'editor',
        params: { levelId: level.id },
      })
    },

    async handleDuplicate(level) {
      this.actionError = ''

      try {
        await creatorLevelsApi.duplicateLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = this.$t('studio.duplicateError')
      }
    },

    async handleDelete(level) {
      this.actionError = ''

      try {
        await creatorLevelsApi.deleteLevel(level.id)
        await this.loadLevels()
      } catch {
        this.actionError = this.$t('studio.deleteError')
      }
    },
  },
}
</script>

<style scoped>
.studio {
  margin: 0 auto;
  padding: 1rem;
}

.stats {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding: 1rem;
  width: 100%;
  border-radius: 10px;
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

.stat-desc {
  color: gray;
  font-size: 0.85rem;
}

/* BAR BASE */
.stat-bar {
  width: 2rem;
  height: 0.25rem;
  border-radius: 999px;
  margin-top: 0.75rem;
  transition: background-color 0.2s ease;
}

/* BAR COLORS */
.bar-green {
  background: #22c55e;
}

.bar-yellow {
  background: #eab308;
}

.bar-red {
  background: #ef4444;
}

.bar-gray {
  background: #9ca3af;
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

.new-level-btn {
  border: 2px dashed #d6d6d6;
  align-items: center;
  column-gap: 0.5rem;
}

</style>