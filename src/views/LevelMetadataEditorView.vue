<template>
  <div class="metadata-editor">
    <h1 class="text-l font-semibold">Edit Level</h1>

    <p v-if="loading">Loading...</p>
    <p v-else-if="error" class="error">{{ error }}</p>

    <template v-else>
      <LevelMetadataForm
        v-model:title="title"
        v-model:description="description"
        v-model:clearCondition="clearCondition"
        v-model:theme="theme"
        :themeError="themeError"
        :checkpointCount="checkpointCount"
        @save="saveLevel"
        @cancel="goBack"
      />
      <p v-if="saveError" class="error">{{ saveError }}</p>
    </template>
  </div>
</template>

<script>
import LevelMetadataForm from '@/components/creator/LevelMetadataForm.vue'
import creatorLevelsApi from '@/services/creatorLevelsApi'

export default {
  components: {
    LevelMetadataForm,
  },
  data() {
    return {
      loading: true,
      error: '',
      saveError: '',
      title: '',
      description: '',
      clearCondition: { type: 'NONE', targetValue: 0 },
      theme: 'GROUND',
      themeError: '',
      checkpointCount: 0,
    }
  },
  async mounted() {
    try {
      const level = await creatorLevelsApi.getLevelById(this.$route.params.id)
      this.title = level.title || ''
      this.description = level.description || ''
      this.clearCondition = level.clearCondition || { type: 'NONE', targetValue: 0 }
      this.theme = level.theme || 'GROUND'
      this.checkpointCount = Array.isArray(level.checkpoints) ? level.checkpoints.length : 0
    } catch (e) {
      this.error = 'Failed to load level.'
    } finally {
      this.loading = false
    }
  },
  methods: {
    async saveLevel() {
      this.saveError = ''
      this.themeError = ''
      try {
        await creatorLevelsApi.updateLevelProperties(
          this.$route.params.id,
          this.title,
          this.description,
          this.clearCondition,
          this.theme,
        )
        this.$router.push({ name: 'dashboard' })
      } catch (e) {
        const msg = e?.message || ''
        if (msg.toLowerCase().includes('theme')) {
          this.themeError = msg
        } else {
          this.saveError = 'Failed to save level.'
        }
      }
    },
    goBack() {
      this.$router.push({ name: 'dashboard' })
    },
  },
}
</script>

<style scoped>
.metadata-editor {
  max-width: 600px;
  margin: 0 auto;
  padding: 1rem;
}

.error {
  color: red;
}
</style>
