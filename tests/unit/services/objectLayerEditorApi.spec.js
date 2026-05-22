import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import objectLayerEditorApi from '@/services/objectLayerEditorApi.js'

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

describe('objectLayerEditorApi', () => {
    beforeEach(() => {
        global.fetch = vi.fn()
    })
    afterEach(() => {
        vi.restoreAllMocks()
    })

    describe('getObjectLayer', () => {
        it('GETs /levels/:id/objectlayer and returns the parsed body', async () => {
            global.fetch.mockResolvedValueOnce(ok({ objects: [] }))
            const result = await objectLayerEditorApi.getObjectLayer(42)
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/42/objectlayer`,
                { credentials: 'include' },
            )
            expect(result).toEqual({ objects: [] })
        })

        it('forwards the level id verbatim into the URL', async () => {
            global.fetch.mockResolvedValueOnce(ok({ objects: [] }))
            await objectLayerEditorApi.getObjectLayer('abc-123')
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/abc-123/objectlayer`,
                { credentials: 'include' },
            )
        })

        it('returns a populated object layer with nested objects', async () => {
            const layer = {
                objects: [
                    { x: 0, y: 0, type: 'snail' },
                    { x: 1, y: 2, type: 'shell', content: 'gold' },
                ],
            }
            global.fetch.mockResolvedValueOnce(ok(layer))
            const result = await objectLayerEditorApi.getObjectLayer(42)
            expect(result).toEqual(layer)
        })

        it('rejects with backend message and exposes the .status property', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(objectLayerEditorApi.getObjectLayer(42))
                .rejects.toMatchObject({ message: 'boom', status: 500 })
        })

        it('falls back to default message when the response body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(503, ''))
            await expect(objectLayerEditorApi.getObjectLayer(42))
                .rejects.toMatchObject({ message: 'Failed to fetch object layer', status: 503 })
        })

        it('falls back to default message when the body cannot be read', async () => {
            global.fetch.mockResolvedValueOnce(failWithUnreadableBody(502))
            await expect(objectLayerEditorApi.getObjectLayer(42))
                .rejects.toMatchObject({ message: 'Failed to fetch object layer', status: 502 })
        })

        it('propagates network failures from fetch itself', async () => {
            global.fetch.mockRejectedValueOnce(new TypeError('Failed to fetch'))
            await expect(objectLayerEditorApi.getObjectLayer(42))
                .rejects.toThrow('Failed to fetch')
        })
    })

    describe('getObjectAt', () => {
        it('GETs /levels/:id/objects/:x/:y and returns the parsed body', async () => {
            global.fetch.mockResolvedValueOnce(ok({ type: 'shell' }))
            const result = await objectLayerEditorApi.getObjectAt(42, 3, 5)
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/42/objects/3/5`,
                { credentials: 'include' },
            )
            expect(result).toEqual({ type: 'shell' })
        })

        it('serialises numeric coordinates into the URL path', async () => {
            global.fetch.mockResolvedValueOnce(ok({ type: 'snail' }))
            await objectLayerEditorApi.getObjectAt(42, 0, 0)
            expect(global.fetch).toHaveBeenCalledWith(
                `${BASE}/levels/42/objects/0/0`,
                { credentials: 'include' },
            )
        })

        it('rejects with default message when not found', async () => {
            global.fetch.mockResolvedValueOnce(fail(404))
            await expect(objectLayerEditorApi.getObjectAt(42, 3, 5))
                .rejects.toMatchObject({ message: 'Failed to fetch object', status: 404 })
        })
    })

    describe('addObject', () => {
        it('POSTs /levels/:id/objects with body { x, y, type }', async () => {
            const created = { x: 10, y: 20, type: 'snail' }
            global.fetch.mockResolvedValueOnce(ok(created))
            const result = await objectLayerEditorApi.addObject(42, 10, 20, 'snail')
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/objects`, {
                method: 'POST',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ x: 10, y: 20, type: 'snail' }),
            })
            expect(result).toEqual(created)
        })

        it('sets the Content-Type header to application/json', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await objectLayerEditorApi.addObject(42, 0, 0, 'snail')
            const [, init] = global.fetch.mock.calls[0]
            expect(init.headers).toEqual({ 'Content-Type': 'application/json' })
        })

        it('sends credentials with the request', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await objectLayerEditorApi.addObject(42, 0, 0, 'snail')
            const [, init] = global.fetch.mock.calls[0]
            expect(init.credentials).toBe('include')
        })

        it('serialises the body in the documented field order', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await objectLayerEditorApi.addObject(42, 5, 6, 'shell')
            const [, init] = global.fetch.mock.calls[0]
            expect(init.body).toBe('{"x":5,"y":6,"type":"shell"}')
        })

        it('rejects with default message on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(400))
            await expect(objectLayerEditorApi.addObject(42, 0, 0, 'snail'))
                .rejects.toMatchObject({ message: 'Failed to add object', status: 400 })
        })

        it('rejects with backend message when the server returns one', async () => {
            global.fetch.mockResolvedValueOnce(fail(422, 'invalid type'))
            await expect(objectLayerEditorApi.addObject(42, 0, 0, 'unknown'))
                .rejects.toMatchObject({ message: 'invalid type', status: 422 })
        })
    })

    describe('removeObject', () => {
        it('DELETEs /levels/:id/objects with body { x, y, objectType }', async () => {
            global.fetch.mockResolvedValueOnce(ok({ removed: true }))
            const result = await objectLayerEditorApi.removeObject(42, 10, 20, 'snail')
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/objects`, {
                method: 'DELETE',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ x: 10, y: 20, objectType: 'snail' }),
            })
            expect(result).toEqual({ removed: true })
        })

        it('keeps DELETE method even with a body payload', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await objectLayerEditorApi.removeObject(42, 0, 0, 'snail')
            const [, init] = global.fetch.mock.calls[0]
            expect(init.method).toBe('DELETE')
            expect(typeof init.body).toBe('string')
        })

        it('rejects with backend message on conflict', async () => {
            global.fetch.mockResolvedValueOnce(fail(409, 'conflict'))
            await expect(objectLayerEditorApi.removeObject(42, 0, 0, 'snail'))
                .rejects.toMatchObject({ message: 'conflict', status: 409 })
        })

        it('falls back to default message when the body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, ''))
            await expect(objectLayerEditorApi.removeObject(42, 0, 0, 'snail'))
                .rejects.toMatchObject({ message: 'Failed to remove object', status: 500 })
        })
    })

    describe('updateObjectProperty', () => {
        it('PATCHes /levels/:id/objects/:x/:y with body { newContent }', async () => {
            const updated = { x: 10, y: 20, content: 'shell' }
            global.fetch.mockResolvedValueOnce(ok(updated))
            const result = await objectLayerEditorApi.updateObjectProperty(42, 10, 20, 'shell')
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/objects/10/20`, {
                method: 'PATCH',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ newContent: 'shell' }),
            })
            expect(result).toEqual(updated)
        })

        it('accepts an empty-string newContent without altering the body shape', async () => {
            global.fetch.mockResolvedValueOnce(ok({}))
            await objectLayerEditorApi.updateObjectProperty(42, 0, 0, '')
            const [, init] = global.fetch.mock.calls[0]
            expect(init.body).toBe('{"newContent":""}')
        })

        it('rejects with default message on validation failure with empty body', async () => {
            global.fetch.mockResolvedValueOnce(fail(422))
            await expect(objectLayerEditorApi.updateObjectProperty(42, 0, 0, 'shell'))
                .rejects.toMatchObject({ message: 'Failed to update object property', status: 422 })
        })

        it('rejects with backend message when the server explains the error', async () => {
            global.fetch.mockResolvedValueOnce(fail(422, 'invalid content'))
            await expect(objectLayerEditorApi.updateObjectProperty(42, 0, 0, 'shell'))
                .rejects.toMatchObject({ message: 'invalid content', status: 422 })
        })
    })

    describe('saveBatch', () => {
        it('does not call fetch when the ops array is empty', async () => {
            await objectLayerEditorApi.saveBatch(42, [], vi.fn())
            expect(global.fetch).not.toHaveBeenCalled()
        })

        it('PATCHes /levels/:id/objects/batch with body { operations }', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            const ops = [
                { type: 'add', x: 1, y: 2, objectType: 'snail' },
                { type: 'remove', x: 3, y: 4, objectType: 'shell' },
            ]
            await objectLayerEditorApi.saveBatch(42, ops)
            expect(global.fetch).toHaveBeenCalledWith(`${BASE}/levels/42/objects/batch`, {
                method: 'PATCH',
                credentials: 'include',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ operations: ops }),
            })
        })

        it('invokes onProgress with (length, length) after a successful save', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            const onProgress = vi.fn()
            const ops = [{ type: 'add', x: 0, y: 0, objectType: 'snail' }]
            await objectLayerEditorApi.saveBatch(42, ops, onProgress)
            expect(onProgress).toHaveBeenCalledWith(1, 1)
        })

        it('does not throw when onProgress is omitted', async () => {
            global.fetch.mockResolvedValueOnce(ok(null))
            await expect(objectLayerEditorApi.saveBatch(42, [{ type: 'add' }]))
                .resolves.toBeUndefined()
        })

        it('rejects with backend message when the server returns a non-ok response', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(objectLayerEditorApi.saveBatch(42, [{ type: 'add' }]))
                .rejects.toMatchObject({ message: 'boom', status: 500 })
        })

        it('falls back to default message when the body is empty', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, ''))
            await expect(objectLayerEditorApi.saveBatch(42, [{ type: 'add' }]))
                .rejects.toMatchObject({ message: 'Failed to save object layer changes', status: 500 })
        })

        it('falls back to default message when the body cannot be read', async () => {
            global.fetch.mockResolvedValueOnce(failWithUnreadableBody(502))
            await expect(objectLayerEditorApi.saveBatch(42, [{ type: 'add' }]))
                .rejects.toMatchObject({ message: 'Failed to save object layer changes', status: 502 })
        })

        it('does not call onProgress when the request fails', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            const onProgress = vi.fn()
            await expect(objectLayerEditorApi.saveBatch(42, [{ type: 'add' }], onProgress))
                .rejects.toThrow()
            expect(onProgress).not.toHaveBeenCalled()
        })
    })

    describe('shared behaviour across methods', () => {
        it('uses fetch exactly once per method call', async () => {
            global.fetch.mockResolvedValueOnce(ok({ objects: [] }))
            await objectLayerEditorApi.getObjectLayer(42)
            expect(global.fetch).toHaveBeenCalledTimes(1)
        })

        it('does not retry on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(objectLayerEditorApi.getObjectLayer(42)).rejects.toThrow()
            expect(global.fetch).toHaveBeenCalledTimes(1)
        })
    })
})