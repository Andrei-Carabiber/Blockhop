import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'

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



beforeEach(() => {
    vi.clearAllMocks()
    creatorLevelsApi.updateLevelProperties.mockResolvedValue({})
})

function mountView(level = BASE_LEVEL) {
    creatorLevelsApi.getLevelById.mockResolvedValue(level)
    return mount(LevelMetadataEditorView, {
        global: {
            mocks: { $route: { params: { id: 'L1' } }, $router: { push: vi.fn() } },
            stubs: { 
                LevelMetadataForm: true,
                UnsavedChangesDialog: true,
            },
        },
    })
}


describe('LevelMetadataEditorView - loading state', () => {
  it('shows a loading paragraph before the API resolves', () => {
    creatorLevelsApi.getLevelById.mockResolvedValue(BASE_LEVEL)
    const w = mountView()
    expect(w.find('p').text()).toBe('Loading...')
  })

  it('hides the loading paragraph after the fetch completes', async () => {
    const w = mountView()
    await flushPromises()
    expect(w.find('p').exists()).toBe(false)
  })

  it('shows an error paragraph when the API rejects', async () => {
    creatorLevelsApi.getLevelById.mockRejectedValue(new Error('not found'))
    const w = mountView()
    await flushPromises()
    expect(w.find('.error').exists()).toBe(true)
  })

  it('hides the form while loading', () => {
    const w = mountView()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).exists()).toBe(false)
  })

  it('renders the form after loading completes', async () => {
    const w = mountView()
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).exists()).toBe(true)
  })
})



//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - initial props passed to form', () => {
  it('passes the loaded title to the form', async () => {
    const w = mountView({ ...BASE_LEVEL, title: 'Cool Level' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('title')).toBe('Cool Level')
  })

  it('passes the loaded description to the form', async () => {
    const w = mountView({ ...BASE_LEVEL, description: 'Great desc' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('description')).toBe('Great desc')
  })

  it('passes the loaded theme to the form', async () => {
    const w = mountView({ ...BASE_LEVEL, theme: 'SNOW' })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('theme')).toBe('SNOW')
  })

  it('passes the loaded clearCondition to the form', async () => {
    const w = mountView({ ...BASE_LEVEL, clearCondition: { type: 'KILL_ENEMIES', targetValue: 3 } })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('clearCondition'))
      .toEqual({ type: 'KILL_ENEMIES', targetValue: 3 })
  })

  it('defaults title to empty string when the API omits it', async () => {
    const w = mountView({ ...BASE_LEVEL, title: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('title')).toBe('')
  })

  it('defaults theme to GROUND when the API omits it', async () => {
    const w = mountView({ ...BASE_LEVEL, theme: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('theme')).toBe('GROUND')
  })

  it('defaults clearCondition to NONE when the API omits it', async () => {
    const w = mountView({ ...BASE_LEVEL, clearCondition: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('clearCondition'))
      .toEqual({ type: 'NONE', targetValue: 0 })
  })
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - checkpointCount prop', () => {
  it('passes checkpointCount 2 when the level has two checkpoints', async () => {
    const w = mountView({ ...BASE_LEVEL, checkpoints: [{ x: 1, y: 1 }, { x: 2, y: 2 }] })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(2)
  })

  it('passes checkpointCount 0 when the level has no checkpoints', async () => {
    const w = mountView({ ...BASE_LEVEL, checkpoints: [] })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(0)
  })

  it('passes checkpointCount 0 when checkpoints is undefined', async () => {
    const w = mountView({ ...BASE_LEVEL, checkpoints: undefined })
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('checkpointCount')).toBe(0)
    })

  it('passes checkpointCount 3 when the level has three checkpoints', async () => {
    const w = mountView({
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
    const w = mountView()
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
  })

  it('marks the buffer dirty when the form emits update:title', async () => {
    const w = mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'New Title')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:description', async () => {
    const w = mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:description', 'New Desc')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:theme', async () => {
    const w = mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:theme', 'SNOW')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('marks the buffer dirty when the form emits update:clearCondition', async () => {
    const w = mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:clearCondition', { type: 'KILL_ENEMIES', targetValue: 3 })
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('does NOT show dialog on goBack when nothing was edited', async () => {
    const w = mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
  })
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - saveLevel()', () => {
  it('calls updateLevelProperties when the form emits save', async () => {
    const w = mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledOnce()
  })

  it('calls updateLevelProperties with the correct arguments', async () => {
    const w = mountView({ ...BASE_LEVEL, title: 'T', description: 'D', theme: 'SNOW' })
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledWith(
      'L1', 'T', 'D', BASE_LEVEL.clearCondition, 'SNOW',
    )
  })

  it('navigates to studio after a successful save', async () => {
    const w = mountView(BASE_LEVEL)
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(push).toHaveBeenCalledWith({ name: 'studio' })
  })

  it('shows saveError paragraph when the API rejects with a generic error', async () => {
    creatorLevelsApi.updateLevelProperties.mockRejectedValue(new Error('network'))
    const w = mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(w.find('.error').exists()).toBe(true)
  })

  it('passes themeError to the form when the API rejects with a theme error', async () => {
    creatorLevelsApi.updateLevelProperties.mockRejectedValue(new Error('Invalid theme provided'))
    const w = mountView()
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    expect(w.findComponent({ name: 'LevelMetadataForm' }).props('themeError')).toBeTruthy()
  })

  it('clears the buffer after a successful save so no dialog shows on goBack', async () => {
    const w = mountView(BASE_LEVEL)
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'Changed')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('save')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(false)
    expect(w.vm.$router.push).toHaveBeenCalledWith({ name: 'studio' })
})
})

//---------------------------------------------------------------------------

describe('LevelMetadataEditorView - unsaved changes dialog', () => {
  it('dialog visible becomes true when goBack is called with unsaved changes', async () => {
    const w = mountView()
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.findComponent({ name: 'UnsavedChangesDialog' }).props('visible')).toBe(true)
  })

  it('dialog visible becomes false after it emits cancel', async () => {
    const w = mountView()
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
    const w = mountView(BASE_LEVEL)
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('save')
    await flushPromises()
    expect(creatorLevelsApi.updateLevelProperties).toHaveBeenCalledOnce()
    expect(w.vm.$router.push).toHaveBeenCalledWith({ name: 'studio' })
  })

  it('discards and navigates when the dialog emits discard', async () => {
    const w = mountView(BASE_LEVEL)
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('discard')
    await flushPromises()
    expect(creatorLevelsApi.getLevelById).toHaveBeenCalledTimes(2)
    expect(w.vm.$router.push).toHaveBeenCalledWith({ name: 'studio' })
  })

  it('stays on the page when the dialog emits cancel', async () => {

    const w = mountView(BASE_LEVEL)
    await flushPromises()
    await w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('update:title', 'dirty')
    await flushPromises()
    w.findComponent({ name: 'LevelMetadataForm' }).vm.$emit('cancel')
    await flushPromises()
    w.findComponent({ name: 'UnsavedChangesDialog' }).vm.$emit('cancel')
    await flushPromises()
    expect(w.vm.$router.push).not.toHaveBeenCalled()
  })
})
