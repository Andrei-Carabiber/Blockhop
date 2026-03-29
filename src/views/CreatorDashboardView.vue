<template>
  <div class="dashboard">
    <h1>My Dashboard</h1>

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
        <h2>My Levels</h2>
        <button @click="createNew">New Level</button>
      </div>

      <p v-if="loading">Loading...</p>
      <p v-else-if="error" class="error">{{ error }}</p>

      <template v-else-if="levels.length > 0">
        <CreatorLevelList
          :levels="levels"
          @publish="handlePublish"
          @unpublish="handleUnpublish"
          @edit="handleEdit"
        />
      </template>
      <p v-else>No levels created yet.</p>
    </section>

    <p v-if="actionError" class="error">{{ actionError }}</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import CreatorLevelList from '@/components/creator/CreatorLevelList.vue'
import creatorLevelsApi from '@/services/creatorLevelsApi'

const router = useRouter()

const levels = ref([])
const loading = ref(true)
const error = ref('')
const actionError = ref('')
const levelsPlayed = ref(0)
const levelsCompleted = ref(0)

onMounted(async () => {
  await loadProfile()
  await loadLevels()
})

async function loadProfile() {
  try {
    const res = await fetch('http://localhost:8080/myprofile', { credentials: 'include' })
    if (res.ok) {
      const profile = await res.json()
      levelsPlayed.value = profile.levelsPlayed ?? 0
      levelsCompleted.value = profile.levelsCompleted ?? 0
    }
  } catch {
    // Stats not available yet
  }
}

async function loadLevels() {
  loading.value = true
  error.value = ''
  try {
    levels.value = await creatorLevelsApi.getLevelsCreatedByUser('me')
  } catch {
    error.value = 'Failed to load levels.'
  } finally {
    loading.value = false
  }
}

async function createNew() {
  actionError.value = ''
  try {
    const newLevel = await creatorLevelsApi.createLevel('Untitled Level', '', { type: 'NONE', value: 0 })
    router.push({ name: 'editMetadata', params: { id: newLevel.id } })
  } catch {
    actionError.value = 'Failed to create level.'
  }
}

async function handlePublish(level) {
  actionError.value = ''
  try {
    await creatorLevelsApi.publishLevel(level.id)
    await loadLevels()
  } catch {
    actionError.value = 'Failed to publish level. Make sure you have completed it first.'
  }
}

async function handleUnpublish(level) {
  actionError.value = ''
  try {
    await creatorLevelsApi.unpublishLevel(level.id)
    await loadLevels()
  } catch {
    actionError.value = 'Failed to unpublish level.'
  }
}

function handleEdit(level) {
  router.push({ name: 'editMetadata', params: { id: level.id } })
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

.section-header button {
  padding: 0.5rem 1rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  cursor: pointer;
  background: var(--color-text);
  color: var(--color-background);
}

.error {
  color: red;
}
</style>
