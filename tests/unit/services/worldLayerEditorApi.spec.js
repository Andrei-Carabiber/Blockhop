import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import worldLayerEditorApi from '@/services/worldLayerEditorApi.js'

const BASE = 'http://localhost:8080'

const ok = (json) => ({
    ok: true,
    status: 200,
    json: () => Promise.resolve(json),
    text: () => Promise.resolve(JSON.stringify(json)),
})

const fail = (status, body = '') => ({
    ok: false,
    status,
    text: () => Promise.resolve(body),
})

const failWithUnreadableBody = (status) => ({
    ok: false,
    status,
    text: () => Promise.reject(new Error('stream broken')),
})

describe('worldLayerEditorApi', () => {
    beforeEach(() => {
        global.fetch = vi.fn()
    })
    afterEach(() => {
        vi.restoreAllMocks()
    })

    describe('getWorldLayer', () => {
        it('GETs /levels/:id/world-layer and returns the parsed body', async () => {
            const layer = { width: 20, height: 15, tiles: [0, 1, 2] }
            global.fetch.mockResolvedValueOnce(ok(layer))
            const result = await worldLayerEditorApi.getWorldLayer(42)
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/42/world-layer`,
                { credentials: 'include' },
            )
            expect(result).toEqual(layer)
        })

        it('forwards the level id verbatim into the URL', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.getWorldLayer('lvl-abc')
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/lvl-abc/world-layer`,
                { credentials: 'include' },
            )
        })

        it('returns the layer with all its tile data preserved', async () => {
            const layer = { width: 3, height: 2, tiles: [1, 2, 3, 4, 5, 6] }
            global.fetch.mockResolvedValueOnce(ok(layer))
            const result = await worldLayerEditorApi.getWorldLayer(42)
            expect(result.tiles).toEqual([1, 2, 3, 4, 5, 6])
        })

        it('rejects with backend message and .status on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'down'))
            await expect(worldLayerEditorApi.getWorldLayer(42))
                .rejects.toMatchObject({ message: 'down', status: 500 })
        })

        it('falls back to default message when the body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(503, ''))
            await expect(worldLayerEditorApi.getWorldLayer(42))
                .rejects.toMatchObject({ message: 'Failed to fetch world layer', status: 503 })
        })

        it('falls back to default message when the body cannot be read', async () => {
            global.fetch.mockResolvedValueOnce(failWithUnreadableBody(502))
            await expect(worldLayerEditorApi.getWorldLayer(42))
                .rejects.toMatchObject({ message: 'Failed to fetch world layer', status: 502 })
        })

        it('propagates network failures from fetch itself', async () => {
            global.fetch.mockRejectedValueOnce(new TypeError('Failed to fetch'))
            await expect(worldLayerEditorApi.getWorldLayer(42))
                .rejects.toThrow('Failed to fetch')
        })
    })

    describe('updateTileInWorldLayer', () => {
        it('PATCHes /levels/:id/world-layer/tile with body { gid, pos: { x, y } }', async () => {
            global.fetch.mockResolvedValueOnce(ok({ ok: true }))
            const result = await worldLayerEditorApi.updateTileInWorldLayer(42, 4, 7, 12)
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/world-layer/tile`, {
                method: 'PATCH',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ gid: 12, pos: { x: 4, y: 7 } }),
            })
            expect(result).toEqual({ ok: true })
        })

        it('nests the coordinates under pos (not at the top level of the body)', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.updateTileInWorldLayer(42, 4, 7, 12)
            const [, init] = global.fetch.mock.calls[0]
            const parsed = JSON.parse(init.body)
            expect(parsed).toHaveProperty('pos')
            expect(parsed.pos).toEqual({ x: 4, y: 7 })
            expect(parsed).not.toHaveProperty('x')
            expect(parsed).not.toHaveProperty('y')
        })

        it('accepts coordinates at the grid origin (0, 0)', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.updateTileInWorldLayer(42, 0, 0, 1)
            const [, init] = global.fetch.mock.calls[0]
            expect(init.body).toBe('{"gid":1,"pos":{"x":0,"y":0}}')
        })

        it('rejects with backend message on out-of-bounds error', async () => {
            global.fetch.mockResolvedValueOnce(fail(400, 'out of bounds'))
            await expect(worldLayerEditorApi.updateTileInWorldLayer(42, -1, 0, 1))
                .rejects.toMatchObject({ message: 'out of bounds', status: 400 })
        })

        it('falls back to default message when the body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, ''))
            await expect(worldLayerEditorApi.updateTileInWorldLayer(42, 0, 0, 1))
                .rejects.toMatchObject({ message: 'Failed to update the tile', status: 500 })
        })
    })

    describe('removeTileFromWorldLayer', () => {
        it('DELETEs /levels/:id/world-layer/tile with body { x, y }', async () => {
            global.fetch.mockResolvedValueOnce(ok({ removed: true }))
            const result = await worldLayerEditorApi.removeTileFromWorldLayer(42, 4, 7)
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/world-layer/tile`, {
                method: 'DELETE',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ x: 4, y: 7 }),
            })
            expect(result).toEqual({ removed: true })
        })

        it('keeps the coordinates flat at the top level of the body', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.removeTileFromWorldLayer(42, 4, 7)
            const [, init] = global.fetch.mock.calls[0]
            const parsed = JSON.parse(init.body)
            expect(parsed).toEqual({ x: 4, y: 7 })
        })

        it('sends DELETE method even though a body is present', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.removeTileFromWorldLayer(42, 0, 0)
            const [, init] = global.fetch.mock.calls[0]
            expect(init.method).toBe('DELETE')
            expect(typeof init.body).toBe('string')
        })

        it('rejects with default message when the tile does not exist', async () => {
            global.fetch.mockResolvedValueOnce(fail(404))
            await expect(worldLayerEditorApi.removeTileFromWorldLayer(42, 4, 7))
                .rejects.toMatchObject({ message: 'Failed to remove the tile', status: 404 })
        })

        it('rejects with backend message when the server returns one', async () => {
            global.fetch.mockResolvedValueOnce(fail(409, 'locked'))
            await expect(worldLayerEditorApi.removeTileFromWorldLayer(42, 4, 7))
                .rejects.toMatchObject({ message: 'locked', status: 409 })
        })
    })

    describe('saveBatch', () => {
        it('does not call fetch when the ops array is empty', async () => {
            await worldLayerEditorApi.saveBatch(42, [], vi.fn())
            expect(global.fetch).not.toHaveBeenCalled()
        })

        it('PATCHes /levels/:id/world-layer/batch with body { operations }', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            const ops = [
                { type: 'update', x: 1, y: 2, gid: 9 },
                { type: 'remove', x: 3, y: 4 },
            ]
            await worldLayerEditorApi.saveBatch(42, ops)
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/world-layer/batch`, {
                method: 'PATCH',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ operations: ops }),
            })
        })

        it('invokes onProgress with (length, length) after a successful save', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            const onProgress = vi.fn()
            const ops = [{ type: 'update', x: 0, y: 0, gid: 1 }]
            await worldLayerEditorApi.saveBatch(42, ops, onProgress)
            expect(onProgress).toHaveBeenCalledWith(1, 1)
        })

        it('does not throw when onProgress is omitted', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            await expect(worldLayerEditorApi.saveBatch(42, [{ type: 'update' }]))
                .resolves.toBeUndefined()
        })

        it('rejects with backend message when the server returns a non-ok response', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(worldLayerEditorApi.saveBatch(42, [{ type: 'update' }]))
                .rejects.toMatchObject({ message: 'boom', status: 500 })
        })

        it('falls back to default message when the body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, ''))
            await expect(worldLayerEditorApi.saveBatch(42, [{ type: 'update' }]))
                .rejects.toMatchObject({ message: 'Failed to save world layer changes', status: 500 })
        })

        it('falls back to default message when the body cannot be read', async () => {
            global.fetch.mockResolvedValueOnce(failWithUnreadableBody(502))
            await expect(worldLayerEditorApi.saveBatch(42, [{ type: 'update' }]))
                .rejects.toMatchObject({ message: 'Failed to save world layer changes', status: 502 })
        })

        it('does not call onProgress when the request fails', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            const onProgress = vi.fn()
            await expect(worldLayerEditorApi.saveBatch(42, [{ type: 'update' }], onProgress))
                .rejects.toThrow()
            expect(onProgress).not.toHaveBeenCalled()
        })
    })

    describe('shared behaviour across methods', () => {
        it('uses fetch exactly once per method call', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.getWorldLayer(42)
            expect(global.fetch).toHaveBeenCalledTimes(1)
        })

        it('does not retry on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(worldLayerEditorApi.getWorldLayer(42)).rejects.toThrow()
            expect(global.fetch).toHaveBeenCalledTimes(1)
        })

        it('always sends credentials: include', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.updateTileInWorldLayer(42, 0, 0, 1)
            const [, init] = global.fetch.mock.calls[0]
            expect(init.credentials).toBe('include')
        })

        it('always sets the JSON Content-Type for body-carrying requests', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await worldLayerEditorApi.removeTileFromWorldLayer(42, 0, 0)
            const [, init] = global.fetch.mock.calls[0]
            expect(init.headers).toEqual({ 'Content-Type': 'application/json' })
        })
    })
})