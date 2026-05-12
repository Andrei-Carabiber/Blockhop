import { describe, it, expect, vi, beforeEach } from 'vitest'

vi.mock('@/services/apiClient.js', () => ({
    request: vi.fn(),
}))

import { request } from '@/services/apiClient.js'
import { startAttempt, completeAttempt } from '@/services/playSessionApi.js'

beforeEach(() => {
    vi.clearAllMocks()
    request.mockResolvedValue({ id: 'a-1' })
})

describe('startAttempt', () => {
    it('sends startedFromCheckpoint=null by default', async () => {
        await startAttempt('L1')
        expect(request).toHaveBeenCalledWith(
            '/levels/L1/attempts',
            expect.objectContaining({
                method: 'POST',
                body: JSON.stringify({ startedFromCheckpoint: null }),
            })
        )
    })

    it('forwards checkpoint index when provided', async () => {
        await startAttempt('L1', 0)
        expect(request).toHaveBeenCalledWith(
            '/levels/L1/attempts',
            expect.objectContaining({
                body: JSON.stringify({ startedFromCheckpoint: 0 }),
            })
        )
    })
})

describe('completeAttempt', () => {
    it('sends completion data without startedFromCheckpoint', async () => {
        await completeAttempt('L1', 'A1', true, 5, 1, 0, 2)
        const call = request.mock.calls[0]
        expect(call[0]).toBe('/attempts/A1/complete')
        const body = JSON.parse(call[1].body)
        expect(body).toMatchObject({
            levelId: 'L1',
            reachedEndGate: true,
            coinsCollected: 5,
            snailsKilled: 1,
            slimesKilled: 0,
            boxesBroken: 2,
        })
        expect(body.startedFromCheckpoint).toBeUndefined()
    })
})
