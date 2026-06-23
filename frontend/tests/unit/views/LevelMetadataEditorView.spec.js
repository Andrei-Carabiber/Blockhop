import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createRouter, createMemoryHistory } from 'vue-router'
import LevelMetadataEditorView from '@/views/LevelMetadataEditorView.vue'
import creatorLevelsApi from '@/services/creatorLevelsApi.js'

vi.mock('@/services/creatorLevelsApi.js', () => ({
    default: {
        getLevelById: vi.fn(),
        updateLevelProperties: vi.fn(),
    },
}))

const BASE_LEVEL = {
  title: 'L',
  description: 'D',
  clearCondition: { type: 'NONE', targetValue: 0 },
  theme: 'GROUND',
  checkpoints: [],
}

const FORM_STUB = {
  name: 'LevelMetadataForm',
  template: '<div />',
  props: ['title', 'description', 'clearCondition', 'theme', 'themeError', 'checkpointCount'],
  emits: ['update:title', 'update:description', 'update:clearCondition', 'update:theme', 'save', 'cancel'],
}

const DIALOG_STUB = {
  name: 'UnsavedChangesDialog',
  template: '<div />',
  props: ['visible'],
  emits: ['save', 'discard', 'cancel'],
}


beforeEach(() => {
    vi.clearAllMocks()
    creatorLevelsApi.updateLevelProperties.mockResolvedValue({})
})

async function mountView(level = BASE_LEVEL, { rejectLoad = false } = {}) {
  if (rejectLoad) {
    creatorLevelsApi.getLevelById.mockRejectedValue(new Error('not found'))
  } else {
    creatorLevelsApi.getLevelById.mockResolvedValue(level)
  }

  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/levels/:id/edit', name: 'edit', component: LevelMetadataEditorView },
      { path: '/studio', name: 'studio', component: { template: '<div />' } },
    ],
  })


  await router.push('/levels/L1/edit')
  await router.isReady()

  const w = mount(LevelMetadataEditorView, {
    global: {
      plugins: [router],
      stubs: {
        LevelMetadataForm: FORM_STUB,
        UnsavedChangesDialog: DIALOG_STUB,
      },
    },
  })
  return { w, router }
}


describe('LevelMetadataEditorView - loading state', () => {
  it('shows a loading paragraph before the API resolves', async () => {
    const { w } = await mountView()
    expect(w.find('p').text()).toBe('Loading...')
  })

  it('hides the loading paragraph after the fetch completes', async () => {
    const { w } = await mountView()
    await flushPromises()
    expect(w.findAll('p').some(p => p.text() === 'Loading...')).toBe(false)
  })

  it('shows an error paragraph when the API rejects', async () => {
     const { w } = await mountView(BASE_LEVEL, { rejectLoad: true })
      await flushPromises()
      expect(w.find('.error').exists()).toBe(true)
  })

  it('hides the form while loading', async () => {
    const { w } = await mountView()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).exists()).toBe(false)
  })

  it('renders the form after loading completes', async () => {
    const { w } = await mountView()
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).exists()).toBe(true)
  })
})



//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - initial props passed to form', () => {
  it('passes the loaded title to the form', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, title: 'Cool Level' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('title')).toBe('Cool Level')
  })

  it('passes the loaded description to the form', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, description: 'Great desc' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('description')).toBe('Great desc')
  })

  it('passes the loaded theme to the form', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, theme: 'SNOW' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('theme')).toBe('SNOW')
  })

  it('passes the loaded clearCondition to the form', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, clearCondition: { type: 'KILL_ENEMIES', targetValue: 3 } })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('clearCondition'))
      .toEqual({ type: 'KILL_ENEMIES', targetValue: 3 })
  })

  it('defaults title to empty string when the API omits it', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, title: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('title')).toBe('')
  })

  it('defaults theme to GROUND when the API omits it', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, theme: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('theme')).toBe('GROUND')
  })

  it('defaults clearCondition to NONE when the API omits it', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, clearCondition: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('clearCondition'))
      .toEqual({ type: 'NONE', targetValue: 0 })
  })
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - checkpointCount prop', () => {
  it('passes checkpointCount 2 when the level has two checkpoints', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, checkpoints: [{ x: 1, y: 1 }, { x: 2, y: 2 }] })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(2)
  })

  it('passes checkpointCount 0 when the level has no checkpoints', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, checkpoints: [] })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(0)
  })

  it('passes checkpointCount 0 when checkpoints is undefined', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, checkpoints: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(0)
    })

  it('passes checkpointCount 3 when the level has three checkpoints', async () => {
    const { w } = await mountView({
      ...BASE_LEVEL,
      checkpoints: [{ x: 0, y: 0 }, { x: 1, y: 1 }, { x: 2, y: 2 }],
    })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(3)
  })
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - dirty tracking', () => {
  it('dialog is not visible before any edit', async () => {
    const { w } = await mountView()
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
  })

  it('marks the buffer dirty when the form emits update:title', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'New Title')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:description', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:description', 'New Desc')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:theme', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:theme', 'SNOW')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:clearCondition', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:clearCondition', { type: 'KILL_ENEMIES', targetValue: 3 })
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - saveLevel()', () => {
  it('calls updateLevelProperties when the form emits save', async () => {
    const { w } = await mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledOnce()
  })

  it('calls updateLevelProperties with the correct arguments', async () => {
    const { w } = await mountView({ ...BASE_LEVEL, title: 'T', description: 'D', theme: 'SNOW' })
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledWith(
      'L1', 'T', 'D', BASE_LEVEL.clearCondition, 'SNOW',
    )
  })

  it('navigates to studio after a successful save', async () => {
    const { w, router } = await mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('studio')
  })

  it('shows saveError paragraph when the API rejects with a generic error', async () => {
    creatorLevelsApi.updateLevelProperties.mockRejectedValue(new Error('network'))
    const { w } = await mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(w.find('.error').exists()).toBe(true)
  })

  it('passes themeError to the form when the API rejects with a theme error', async () => {
    creatorLevelsApi.updateLevelProperties.mockRejectedValue(new Error('Invalid theme provided'))
    const { w } = await mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('themeError')).toBeTruthy()
  })

  it('clears the buffer after a successful save so no dialog shows on goBack', async () => {
    const { w, router } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'Changed')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
    expect(router.currentRoute.value.name).toBe('studio')
})
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - unsaved changes dialog', () => {
  it('dialog visible becomes true when goBack is called with unsaved changes', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('dialog visible becomes false after it emits cancel', async () => {
    const { w } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
  })

  it('saves and navigates when the dialog emits save', async () => {
    const { w, router } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledOnce()
    expect(router.currentRoute.value.name).toBe('studio')
  })

  it('discards and navigates when the dialog emits discard', async () => {
    const { w, router } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('discard')
    await flushPromises()
    expect(creatorLevelsApi.getLevelById).toHaveBeenCalledTimes(2)
    expect(router.currentRoute.value.name).toBe('studio')
  })

  it('stays on the page when the dialog emits cancel', async () => {
    const { w, router } = await mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('cancel')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('edit')
  })
})
