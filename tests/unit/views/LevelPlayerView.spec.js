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
    it('forwards checkpoint index from LevelStarted payload to startAttempt', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: 0 })
        expect(startAttempt).toHaveBeenCalledWith('L1', 0)
        expect(w.vm.startedFromCheckpoint).toBe(0)
    })

    it('defaults startedFromCheckpoint to null when payload is missing or undefined', async () => {
        const w = await mountView()
        await w.vm.onStart()
        expect(startAttempt).toHaveBeenCalledWith('L1', null)
        expect(w.vm.startedFromCheckpoint).toBe(null)
    })

    it('creates attempt when checkpoint is reached', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: null })
        vi.clearAllMocks()
        startAttempt.mockResolvedValueOnce({ id: 'A2' })

        await w.vm.onCheckpointReached(0)
        expect(startAttempt).toHaveBeenCalledWith('L1', 0)
        expect(w.vm.attemptId).toBe('A2')
        expect(w.vm.attempts.get(0)).toBe('A2')
    })

    it('completes ALL attempts when level is completed', async () => {
        const w = await mountView()
        // Start from spawn
        await w.vm.onStart({ startedFromCheckpoint: null })
        // Touch checkpoints (creates attempts)
        startAttempt.mockResolvedValueOnce({ id: 'A2' })
        await w.vm.onCheckpointReached(0)
        startAttempt.mockResolvedValueOnce({ id: 'A3' })
        await w.vm.onCheckpointReached(1)

        vi.clearAllMocks()
        await w.vm.onLevelCompleted()

        // Should complete all 3 attempts
        expect(completeAttempt).toHaveBeenCalledTimes(3)
        expect(completeAttempt).toHaveBeenCalledWith('L1', 'A1', true, 0, 0, 0, 0)
        expect(completeAttempt).toHaveBeenCalledWith('L1', 'A2', true, 0, 0, 0, 0)
        expect(completeAttempt).toHaveBeenCalledWith('L1', 'A3', true, 0, 0, 0, 0)
    })

    it('completes current attempt and clears all on death', async () => {
        const w = await mountView()
        // Create attempts for spawn and checkpoints
        await w.vm.onStart({ startedFromCheckpoint: null })
        startAttempt.mockResolvedValueOnce({ id: 'A2' })
        await w.vm.onCheckpointReached(0)
        startAttempt.mockResolvedValueOnce({ id: 'A3' })
        await w.vm.onCheckpointReached(1)
        w.vm.coins = 30
        w.vm.snailsKilled = 2
        w.vm.slimesKilled = 1
        w.vm.boxesBroken = 4

        vi.clearAllMocks()
        await w.vm.onDeath()

        // Only current attempt should be marked as failed
        expect(completeAttempt).toHaveBeenCalledTimes(1)
        expect(completeAttempt).toHaveBeenCalledWith('L1', 'A3', false, 30, 2, 1, 4)
        // Attempts map should be cleared
        expect(w.vm.attempts.size).toBe(0)
        expect(w.vm.attemptId).toBe(null)
    })

    it('resets local stats when the scene restarts after death', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: null })
        w.vm.coins = 30
        w.vm.snailsKilled = 2
        w.vm.slimesKilled = 1
        w.vm.boxesBroken = 4
        await w.vm.onDeath()

        vi.clearAllMocks()
        startAttempt.mockResolvedValueOnce({ id: 'A2' })

        await w.vm.onStart({ startedFromCheckpoint: 0 })

        expect(startAttempt).toHaveBeenCalledWith('L1', 0)
        expect(w.vm.attemptId).toBe('A2')
        expect(w.vm.attempts.get(0)).toBe('A2')
        expect(w.vm.coins).toBe(0)
        expect(w.vm.snailsKilled).toBe(0)
        expect(w.vm.slimesKilled).toBe(0)
        expect(w.vm.boxesBroken).toBe(0)
    })

    it('keeps the new attempt if the failed-attempt request resolves after restart', async () => {
        const w = await mountView()
        await w.vm.onStart({ startedFromCheckpoint: null })
        let resolveFailedAttempt
        completeAttempt.mockReturnValueOnce(new Promise((resolve) => {
            resolveFailedAttempt = resolve
        }))

        const deathPromise = w.vm.onDeath()
        startAttempt.mockResolvedValueOnce({ id: 'A2' })
        await w.vm.onStart({ startedFromCheckpoint: 0 })

        resolveFailedAttempt({})
        await deathPromise

        expect(w.vm.attemptId).toBe('A2')
        expect(w.vm.attempts.get(0)).toBe('A2')
    })
})
