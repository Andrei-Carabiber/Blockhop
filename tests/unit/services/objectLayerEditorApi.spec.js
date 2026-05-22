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

        it('rejects with the backend message on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(500, 'boom'))
            await expect(objectLayerEditorApi.getObjectLayer(42)).rejects.toThrow('boom')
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

        it('rejects with the default message on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(400))
            await expect(objectLayerEditorApi.addObject(42, 0, 0, 'snail'))
                .rejects.toThrow('Failed to add object')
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

        it('rejects with the backend message on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(409, 'conflict'))
            await expect(objectLayerEditorApi.removeObject(42, 0, 0, 'snail'))
                .rejects.toThrow('conflict')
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

        it('rejects with the default message on failure', async () => {
            global.fetch.mockResolvedValueOnce(fail(422))
            await expect(objectLayerEditorApi.updateObjectProperty(42, 0, 0, 'shell'))
                .rejects.toThrow('Failed to update object property')
        })
    })
})