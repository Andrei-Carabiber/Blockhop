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
  title: 'My Level',
  description: 'A description',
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
                LevelMetadataForm: true ,
                UnsavedChangesDialog: true,
            },
        },
    })
}

describe('LevelMetadataEditorView - initial data loading', () => {
  it('loads title from the API response', async () => {
    const w = mountView({ ...BASE_LEVEL, title: 'Cool Level' })
    await flushPromises()
    expect(w.vm.title).toBe('Cool Level')
  })

  it('loads description from the API response', async () => {
    const w = mountView({ ...BASE_LEVEL, description: 'A great level' })
    await flushPromises()
    expect(w.vm.description).toBe('A great level')
  })

  it('loads theme from the API response', async () => {
    const w = mountView({ ...BASE_LEVEL, theme: 'SNOW' })
    await flushPromises()
    expect(w.vm.theme).toBe('SNOW')
  })

  it('loads clearCondition from the API response', async () => {
    const w = mountView({ ...BASE_LEVEL, clearCondition: { type: 'KILL_ENEMIES', targetValue: 3 } })
    await flushPromises()
    expect(w.vm.clearCondition.type).toBe('KILL_ENEMIES')
    expect(w.vm.clearCondition.targetValue).toBe(3)
  })

  it('defaults title to empty string when API returns none', async () => {
    const w = mountView({ ...BASE_LEVEL, title: undefined })
    await flushPromises()
    expect(w.vm.title).toBe('')
  })

  it('defaults theme to GROUND when API returns none', async () => {
    const w = mountView({ ...BASE_LEVEL, theme: undefined })
    await flushPromises()
    expect(w.vm.theme).toBe('GROUND')
  })

  it('defaults clearCondition to NONE when API returns none', async () => {
    const w = mountView({ ...BASE_LEVEL, clearCondition: undefined })
    await flushPromises()
    expect(w.vm.clearCondition).toEqual({ type: 'NONE', targetValue: 0 })
  })

  it('surfaces an error message when the API call fails', async () => {
    creatorLevelsApi.getLevelById.mockRejectedValue(new Error('not found'))
    const w = mountView()
    await flushPromises()
    expect(w.vm.error).toBeTruthy()
  })

  it('sets loading to false after the API call resolves', async () => {
    const w = mountView()
    await flushPromises()
    expect(w.vm.loading).toBe(false)
  })

  it('sets loading to false even when the API call fails', async () => {
    creatorLevelsApi.getLevelById.mockRejectedValue(new Error('boom'))
    const w = mountView()
    await flushPromises()
    expect(w.vm.loading).toBe(false)
  })
})
describe('LevelMetadataEditorView - checkpointCount loading', () => {
    it('passes the number of checkpoints from the loaded level to the form', async () => {
        const w = mountView({
            title: 'T', description: 'D',
            clearCondition: { type: 'NONE', targetValue: 0 },
            theme: 'GROUND',
            checkpoints: [{ x: 1, y: 1 }, { x: 2, y: 2 }],
        })
        await flushPromises()
        expect(w.vm.checkpointCount).toBe(2)
    })

    it('defaults checkpointCount to 0 when the backend returns no checkpoints', async () => {
        const w = mountView({
            title: 'T', description: 'D',
            clearCondition: { type: 'NONE', targetValue: 0 },
            theme: 'GROUND',
        })
        await flushPromises()
        expect(w.vm.checkpointCount).toBe(0)
    })
})
