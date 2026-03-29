<template>
  <div class="metadata-editor">
    <h1>Edit Level</h1>

    <p v-if="loading">Loading...</p>
    <p v-else-if="error" class="error">{{ error }}</p>

    <template v-else>
      <LevelMetadataForm
        v-model:title="title"
        v-model:description="description"
        v-model:clearCondition="clearCondition"
        @save="saveLevel"
        @cancel="goBack"
      />
      <p v-if="saveError" class="error">{{ saveError }}</p>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import LevelMetadataForm from '@/components/creator/LevelMetadataForm.vue'
import creatorLevelsApi from '@/services/creatorLevelsApi'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const error = ref('')
const saveError = ref('')

const title = ref('')
const description = ref('')
const clearCondition = ref({ type: 'NONE', value: 0 })

onMounted(async () => {
  try {
    const level = await creatorLevelsApi.getLevelById(route.params.id)
    title.value = level.title || ''
    description.value = level.description || ''
    clearCondition.value = level.clearCondition || { type: 'NONE', value: 0 }
  } catch (e) {
    error.value = 'Failed to load level.'
  } finally {
    loading.value = false
  }
})

async function saveLevel() {
  saveError.value = ''
  try {
    await creatorLevelsApi.updateLevelProperties(
      route.params.id,
      title.value,
      description.value,
      clearCondition.value,
    )
    router.push({ name: 'dashboard' })
  } catch (e) {
    saveError.value = 'Failed to save level.'
  }
}

function goBack() {
  router.push({ name: 'dashboard' })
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
