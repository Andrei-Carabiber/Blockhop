import { describe, expect, it, vi } from 'vitest'

import {
    DEATH_LAUNCH_VY,
    RESTART_DELAY_DEATH_MS,
    RESTART_DELAY_FALL_MS,
    SHAKE_DEATH_DURATION_MS,
    SHAKE_DEATH_INTENSITY,
} from '@/components/levelPlayer/mechanics/constants.js'
import { resetGame } from '@/components/levelPlayer/mechanics/playerDamage.js'

function makeScene() {
    return {
        cameras: { main: { shake: vi.fn() } },
        scene: { restart: vi.fn() },
        time: { delayedCall: vi.fn() },
    }
}

function makePlayer() {
    return {
        setVelocity: vi.fn(),
    }
}

function makeState() {
    return {
        isDying: false,
        isInvincible: false,
        isSmall: true,
        knockbackFrames: 3,
    }
}

describe('resetGame', () => {
    it('restarts the scene after a fall so collectibles and enemies are restored', () => {
        const scene = makeScene()
        const player = makePlayer()
        const state = makeState()
        scene.time.delayedCall.mockImplementation((_delay, callback) => callback())

        resetGame(scene, player, state, true)

        expect(state.isDying).toBe(true)
        expect(state.isInvincible).toBe(true)
        expect(state.isSmall).toBe(false)
        expect(scene.time.delayedCall).toHaveBeenCalledWith(RESTART_DELAY_FALL_MS, expect.any(Function))
        expect(scene.scene.restart).toHaveBeenCalledTimes(1)
        expect(player.setVelocity).not.toHaveBeenCalled()
    })

    it('plays the death arc and then restarts the scene', () => {
        const scene = makeScene()
        const player = makePlayer()
        const state = makeState()
        let delayedCallback
        scene.time.delayedCall.mockImplementation((_delay, callback) => {
            delayedCallback = callback
        })

        resetGame(scene, player, state)

        expect(scene.cameras.main.shake).toHaveBeenCalledWith(
            SHAKE_DEATH_DURATION_MS,
            SHAKE_DEATH_INTENSITY,
        )
        expect(state.knockbackFrames).toBe(0)
        expect(player.setVelocity).toHaveBeenCalledWith(0, DEATH_LAUNCH_VY)
        expect(scene.time.delayedCall).toHaveBeenCalledWith(RESTART_DELAY_DEATH_MS, expect.any(Function))

        delayedCallback()
        expect(scene.scene.restart).toHaveBeenCalledTimes(1)
    })

    it('ignores duplicate restart requests while death is already in progress', () => {
        const scene = makeScene()
        const player = makePlayer()
        const state = makeState()
        state.isDying = true

        resetGame(scene, player, state)

        expect(scene.time.delayedCall).not.toHaveBeenCalled()
        expect(scene.scene.restart).not.toHaveBeenCalled()
    })
})
