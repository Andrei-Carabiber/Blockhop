import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'

import LevelPlayerView from '@/views/LevelPlayerView.vue'
import { startAttempt, completeAttempt } from '@/services/playSessionApi.js'
import { getLevelPlayable } from '@/services/publishedLevelsApi.js'

vi.mock('@/services/playSessionApi.js', () => ({
    startAttempt: vi.fn(),
    completeAttempt: vi.fn(),
}))

vi.mock('@/services/publishedLevelsApi.js', () => ({
    getLevelPlayable: vi.fn(),
}))

vi.mock('@/utils/levelTranslator.js', () => ({
    default: vi.fn(() => ({})),
}))

vi.mock('@/components/LevelPlayer.vue', () => ({ default: { name: 'LevelPlayer', render: () => null } }))

vi.mock('../../../src/components/levelPlayer/EventBus', () => ({
    EventBus: { on: vi.fn(), off: vi.fn(), emit: vi.fn() },
}))

beforeEach(() => {
    vi.clearAllMocks()
    getLevelPlayable.mockResolvedValue({
        clearCondition: { type: 'NONE', targetValue: 0 },
        worldLayer: { tiles: [[0]] },
        objectLayer: { objects: [] },
    })
    startAttempt.mockResolvedValue({ id: 'A1' })
    completeAttempt.mockResolvedValue({})
})

async function mountView() {
    const w = mount(LevelPlayerView, {
        global: {
            mocks: { $route: { params: { id: 'L1' }, query: {} }, $router: { push: vi.fn() } },
            stubs: { LevelPlayer: true },
        },
    })
    await flushPromises()
    return w
}

describe('LevelPlayerView - startedFromCheckpoint flow', () => {
    it('forwards startedFromCheckpoint=true from the LevelStarted payload to startAttempt', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: true })
        expect(startAttempt).toHaveBeenCalledWith('L1', true)
        expect(w.vm.startedFromCheckpoint).toBe(true)
    })

    it('defaults startedFromCheckpoint to false when the payload is missing or undefined', async () => {
        const w = await mountView()
        await w.vm.onStart()
        expect(startAttempt).toHaveBeenCalledWith('L1', false)
        expect(w.vm.startedFromCheckpoint).toBe(false)
    })

    it('passes the same flag to completeAttempt on level completion', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: true })
        await w.vm.onLevelCompleted()
        const lastArg = completeAttempt.mock.calls[0].at(-1)
        expect(lastArg).toBe(true)
    })

    it('passes the same flag to completeAttempt on death', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: true })
        await w.vm.onDeath()
        const lastArg = completeAttempt.mock.calls[0].at(-1)
        expect(lastArg).toBe(true)
    })
})
