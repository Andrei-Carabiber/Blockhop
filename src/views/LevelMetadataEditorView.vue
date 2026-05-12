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

    <UnsavedChangesDialog
      :visible="dialogVisible"
      @save="onDialogSave"
      @discard="onDialogDiscard"
      @cancel="onDialogCancel"
    />
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter, onBeforeRouteLeave } from 'vue-router'
import LevelMetadataForm from '@/components/creator/LevelMetadataForm.vue'
import UnsavedChangesDialog from '@/components/editor/UnsavedChangesDialog.vue'
import creatorLevelsApi from '@/services/creatorLevelsApi'
import { useDirtyBuffer } from '@/composables/useDirtyBuffer'

const route = useRoute()
const router = useRouter()

// Form state
const loading = ref(true)
const error = ref('')
const saveError = ref('')
const themeError = ref('')
const title = ref('')
const description = ref('')
const clearCondition = ref({ type: 'NONE', targetValue: 0 })
const theme = ref('GROUND')
const checkpointCount = ref(0)

// Dialog bridge
const dialogVisible = ref(false)
let dialogResolve = null

function showDialog() {
  dialogVisible.value = true
  return new Promise(resolve => {
    dialogResolve = resolve
  })
}

function onDialogSave() {
  dialogVisible.value = false
  dialogResolve?.('save')
}

function onDialogDiscard() {
  dialogVisible.value = false
  dialogResolve?.('discard')
}

function onDialogCancel() {
  dialogVisible.value = false
  dialogResolve?.('cancel')
}

// Dirty buffer
const { hasUnsavedChanges, push, save, discard, tryLeave } = useDirtyBuffer({
  saveFn: async () => {
    saveError.value = ''
    themeError.value = ''
    try {
      await creatorLevelsApi.updateLevelProperties(
        route.params.id,
        title.value,
        description.value,
        clearCondition.value,
        theme.value,
      )
    } catch (e) {
      const msg = e?.message || ''
      if (msg.toLowerCase().includes('theme')) {
        themeError.value = msg
      } else {
        saveError.value = 'Failed to save level.'
      }
      throw e
    }
  },
  discardFn: async () => {
    try {
      const level = await creatorLevelsApi.getLevelById(route.params.id)
      title.value = level.title || ''
      description.value = level.description || ''
      clearCondition.value = level.clearCondition || { type: 'NONE', targetValue: 0 }
      theme.value = level.theme || 'GROUND'
      checkpointCount.value = Array.isArray(level.checkpoints) ? level.checkpoints.length : 0
    } catch {
      error.value = 'Failed to reload level.'
    }
  },
})

// Load on mount
const ready = ref(false)

onMounted(async () => {
  try {
    const level = await creatorLevelsApi.getLevelById(route.params.id)
    title.value = level.title || ''
    description.value = level.description || ''
    clearCondition.value = level.clearCondition || { type: 'NONE', targetValue: 0 }
    theme.value = level.theme || 'GROUND'
    checkpointCount.value = Array.isArray(level.checkpoints) ? level.checkpoints.length : 0
  } catch {
    error.value = 'Failed to load level.'
  } finally {
    loading.value = false
    ready.value = true
  }
})

// Dirty tracking
watch([title, description, theme], () => {
  if (ready.value) push({})
})

watch(clearCondition, () => {
  if (ready.value) push({})
}, { deep: true })

// Save
async function saveLevel() {
  try {
    await save()
    router.push({ name: 'dashboard' })
  } catch {
    // error already surfaced via saveError / themeError
  }
}

// Navigate away
async function goBack() {
  try {
    const canLeave = await tryLeave(showDialog)
    if (canLeave) router.push({ name: 'dashboard' })
  } catch {
    // save failed — stay on page, error already shown
  }
}

// Route guard
onBeforeRouteLeave(async (_to, _from, next) => {
  try {
    const canLeave = await tryLeave(showDialog)
    next(canLeave)
  } catch {
    next(false)
  }
})

// Tab-close guard
function onBeforeUnload(event) {
  if (hasUnsavedChanges.value) {
    event.preventDefault()
    event.returnValue = ''
  }
}

onMounted(() => window.addEventListener('beforeunload', onBeforeUnload))
onUnmounted(() => window.removeEventListener('beforeunload', onBeforeUnload))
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
