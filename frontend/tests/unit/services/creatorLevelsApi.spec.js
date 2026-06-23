import { describe, it, expect, vi, beforeEach } from 'vitest'
import creatorLevelsApi from '@/services/creatorLevelsApi.js'

const okJson = (body = '{}') => Promise.resolve({
    ok: true,
    text: () => Promise.resolve(body),
})

beforeEach(() => {
    vi.restoreAllMocks()
    global.fetch = vi.fn().mockReturnValue(okJson('{"ok":true}'))
})

function lastBody() {
    return JSON.parse(global.fetch.mock.calls[0][1].body)
}

describe('updateLevelProperties - body composition', () => {
    it('always sends newTitle, newDescription and newCondition', async () => {
        await creatorLevelsApi.updateLevelProperties('L1', 't', 'd', { type: 'NONE' })
        expect(lastBody()).toEqual({
            newTitle: 't',
            newDescription: 'd',
            newCondition: { type: 'NONE' },
        })
    })

    it('omits theme and newCheckpoints when not provided', async () => {
        await creatorLevelsApi.updateLevelProperties('L1', 't', 'd', { type: 'NONE' })
        const body = lastBody()
        expect(body.theme).toBeUndefined()
        expect(body.newCheckpoints).toBeUndefined()
    })

    it('includes theme when provided', async () => {
        await creatorLevelsApi.updateLevelProperties('L1', 't', 'd', { type: 'NONE' }, 'SAND')
        expect(lastBody().theme).toBe('SAND')
    })

    it('includes newCheckpoints when provided', async () => {
        const cps = [{ x: 1, y: 1 }, { x: 2, y: 2 }]
        await creatorLevelsApi.updateLevelProperties('L1', undefined, undefined, undefined, undefined, cps)
        expect(lastBody().newCheckpoints).toEqual(cps)
    })

    it('throws an Error with the backend message when the response is not ok', async () => {
        global.fetch = vi.fn().mockResolvedValue({
            ok: false,
            status: 400,
            text: () => Promise.resolve('bad theme'),
        })
        await expect(
            creatorLevelsApi.updateLevelProperties('L1', 't', 'd', { type: 'NONE' }, 'BAD')
        ).rejects.toThrow('bad theme')
    })
})
