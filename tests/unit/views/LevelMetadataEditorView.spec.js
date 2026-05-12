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

beforeEach(() => {
    vi.clearAllMocks()
    creatorLevelsApi.updateLevelProperties.mockResolvedValue({})
})

function mountView(level) {
    creatorLevelsApi.getLevelById.mockResolvedValue(level)
    return mount(LevelMetadataEditorView, {
        global: {
            mocks: { $route: { params: { id: 'L1' } }, $router: { push: vi.fn() } },
            stubs: { LevelMetadataForm: true },
        },
    })
}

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
