import { describe, it, expect } from 'vitest'
import translateLevelToTiledJSON from '@/utils/levelTranslator.js'

const TILE_SIZE = 128

function makeBackendLevel(extra = {}) {
    return {
        worldLayer: { tiles: [[0, 0], [0, 0]] },
        objectLayer: { objects: [] },
        ...extra,
    }
}

describe('translateLevelToTiledJSON - checkpoints', () => {
    it('keeps the backend map width so Phaser bounds match the editor', () => {
        const wideRows = Array.from(
            { length: 14 },
            () => Array.from({ length: 256 }, () => 0)
        )

        const out = translateLevelToTiledJSON(makeBackendLevel({
            worldLayer: { tiles: wideRows }
        }))

        expect(out.width).toBe(256)
        expect(out.layers[0].width).toBe(256)
        expect(out.layers[0].data).toHaveLength(14 * 256)
    })

    it('produces no Checkpoint objects when the level has none', () => {
        const out = translateLevelToTiledJSON(makeBackendLevel())
        const objects = out.layers[1].objects
        expect(objects.filter(o => o.type === 'Checkpoint')).toEqual([])
        expect(out.checkpoints).toEqual([])
    })

    it('translates each checkpoint into a Tiled object with type "Checkpoint" and an index property', () => {
        const out = translateLevelToTiledJSON(makeBackendLevel({
            checkpoints: [{ x: 2, y: 3 }, { x: 5, y: 1 }]
        }))
        const cps = out.layers[1].objects.filter(o => o.type === 'Checkpoint')
        expect(cps).toHaveLength(2)

        expect(cps[0].x).toBe(2 * TILE_SIZE)
        expect(cps[0].y).toBe((3 + 1) * TILE_SIZE)
        expect(cps[0].properties).toEqual([{ name: 'checkpointIndex', type: 'int', value: 0 }])

        expect(cps[1].properties[0].value).toBe(1)
    })

    it('places the checkpoints into the top-level pixel-space array used by Phaser', () => {
        const out = translateLevelToTiledJSON(makeBackendLevel({
            checkpoints: [{ x: 2, y: 3 }]
        }))
        expect(out.checkpoints).toEqual([
            { x: 2 * TILE_SIZE + TILE_SIZE / 2, y: (3 + 1) * TILE_SIZE - TILE_SIZE / 2 }
        ])
    })
})
