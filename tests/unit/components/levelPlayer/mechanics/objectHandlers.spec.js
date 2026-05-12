import { describe, it, expect, vi } from 'vitest'
import { createObjectHandlers } from '@/components/levelPlayer/mechanics/objectHandlers.js'
import { createCheckpointState } from '@/components/levelPlayer/mechanics/checkpoints.js'

function makeScene() {
    return {
        add: { sprite: vi.fn(() => ({ setTint: vi.fn() })), image: vi.fn() },
        matter: {
            add: {
                sprite: vi.fn(() => ({
                    setDisplaySize: vi.fn(), setRectangle: vi.fn(), setFixedRotation: vi.fn(),
                    setCollisionCategory: vi.fn(), setCollidesWith: vi.fn(),
                    body: { id: 1, inertia: 0, inverseInertia: 0 },
                    anims: { play: vi.fn() },
                })),
                rectangle: vi.fn(() => ({ id: 42, collisionFilter: { category: 0, mask: 0 } })),
            },
        },
        anims: { exists: vi.fn(() => true), create: vi.fn() },
        time: { delayedCall: vi.fn() },
    }
}

const groundTileset = { tileData: {} }

function makeCtx(checkpointState) {
    return {
        destructibles: new Map(),
        coinMap: new Map(),
        enemies: [],
        shells: [],
        doors: [],
        damageBodies: new Set(),
        spawn: { x: 0, y: 0 },
        checkpointState,
        checkpointSprites: new Map(),
    }
}

describe('createObjectHandlers - Checkpoint', () => {
    it('exposes a Checkpoint key in the dispatch table', () => {
        const ctx = makeCtx(createCheckpointState({ checkpoints: [{ x: 0, y: 0 }] }))
        const handlers = createObjectHandlers(makeScene(), groundTileset, ctx)
        expect(typeof handlers.Checkpoint).toBe('function')
    })

    it('registers a sprite + sensor body in checkpointSprites with the index from properties', () => {
        const cps = [{ x: 0, y: 0 }, { x: 1, y: 1 }]
        const state = createCheckpointState({ checkpoints: cps })
        const ctx = makeCtx(state)
        const scene = makeScene()
        const handlers = createObjectHandlers(scene, groundTileset, ctx)

        handlers.Checkpoint(scene, {
            width: 128, height: 128,
            properties: [{ name: 'checkpointIndex', type: 'int', value: 1 }],
        }, 68, 100, 200)

        expect(scene.add.sprite).toHaveBeenCalledWith(100, 200, 'tiles', 68)
        expect(scene.matter.add.rectangle).toHaveBeenCalledWith(100, 200, 128, 128, expect.objectContaining({
            isStatic: true, isSensor: true, label: 'checkpoint',
        }))
        expect(ctx.checkpointSprites.get(42)).toMatchObject({ idx: 1 })
    })

    it('defaults the index to 0 when the properties list is missing the field', () => {
        const state = createCheckpointState({ checkpoints: [{ x: 0, y: 0 }] })
        const ctx = makeCtx(state)
        const scene = makeScene()
        const handlers = createObjectHandlers(scene, groundTileset, ctx)

        handlers.Checkpoint(scene, { width: 128, height: 128 }, 68, 0, 0)
        expect(ctx.checkpointSprites.get(42)).toMatchObject({ idx: 0 })
    })

    it('tints the sprite red when the checkpoint is already the active one', () => {
        const state = createCheckpointState({ checkpoints: [{ x: 0, y: 0 }, { x: 1, y: 1 }] })
        state.setActive(1)
        const ctx = makeCtx(state)
        const scene = makeScene()
        const tintedSprite = { setTint: vi.fn() }
        scene.add.sprite = vi.fn(() => tintedSprite)
        const handlers = createObjectHandlers(scene, groundTileset, ctx)

        handlers.Checkpoint(scene, {
            width: 128, height: 128,
            properties: [{ name: 'checkpointIndex', type: 'int', value: 1 }],
        }, 68, 0, 0)

        expect(tintedSprite.setTint).toHaveBeenCalledWith(0xff5555)
    })

    it('tints the sprite green when the checkpoint is not the active one', () => {
        const state = createCheckpointState({ checkpoints: [{ x: 0, y: 0 }] })
        const ctx = makeCtx(state)
        const scene = makeScene()
        const tintedSprite = { setTint: vi.fn() }
        scene.add.sprite = vi.fn(() => tintedSprite)
        const handlers = createObjectHandlers(scene, groundTileset, ctx)

        handlers.Checkpoint(scene, {
            width: 128, height: 128,
            properties: [{ name: 'checkpointIndex', type: 'int', value: 0 }],
        }, 68, 0, 0)

        expect(tintedSprite.setTint).toHaveBeenCalledWith(0x55ff55)
    })
})
