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
    it('sends startedFromCheckpoint=false by default', async () => {
        await startAttempt('L1')
        expect(request).toHaveBeenCalledWith(
            '/levels/L1/attempts',
            expect.objectContaining({
                method: 'POST',
                body: JSON.stringify({ startedFromCheckpoint: false }),
            })
        )
    })

    it('forwards startedFromCheckpoint=true when provided', async () => {
        await startAttempt('L1', true)
        expect(request).toHaveBeenCalledWith(
            '/levels/L1/attempts',
            expect.objectContaining({
                body: JSON.stringify({ startedFromCheckpoint: true }),
            })
        )
    })
})

describe('completeAttempt', () => {
    it('includes startedFromCheckpoint in the payload', async () => {
        await completeAttempt('L1', 'A1', true, 5, 1, 0, 2, true)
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
            startedFromCheckpoint: true,
        })
    })

    it('defaults startedFromCheckpoint to false when omitted', async () => {
        await completeAttempt('L1', 'A1', false, 0, 0, 0, 0)
        const body = JSON.parse(request.mock.calls[0][1].body)
        expect(body.startedFromCheckpoint).toBe(false)
    })
})
