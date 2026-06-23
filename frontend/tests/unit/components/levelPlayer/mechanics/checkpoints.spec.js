// White-box tests for createCheckpointState.
// Targets statement, decision and condition coverage on every branch of the
// factory and its public methods.

import { describe, it, expect } from 'vitest'
import { createCheckpointState } from '@/components/levelPlayer/mechanics/checkpoints.js'

const cps = [
    { x: 100, y: 200 },
    { x: 300, y: 400 },
    { x: 500, y: 600 },
]

describe('createCheckpointState - factory', () => {
    it('exposes the public API and starts with no active checkpoint', () => {
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.activeIndex).toBeNull()
        expect(s.count).toBe(3)
        expect(typeof s.setActive).toBe('function')
        expect(typeof s.reset).toBe('function')
        expect(typeof s.getActivePosition).toBe('function')
    })

    it('defaults to an empty list when called with no arguments', () => {
        // Decision coverage: `{checkpoints = []} = {}` default branch.
        const s = createCheckpointState()
        expect(s.count).toBe(0)
    })

    it('treats a non-array checkpoints argument as empty', () => {
        // Decision coverage: Array.isArray() false branch.
        const s = createCheckpointState({ checkpoints: 'not-an-array' })
        expect(s.count).toBe(0)
    })
})

describe('createCheckpointState - setActive', () => {
    it('sets a valid integer index as active and returns true', () => {
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.setActive(1)).toBe(true)
        expect(s.activeIndex).toBe(1)
    })

    it('returns false on a non-numeric argument', () => {
        // Condition coverage: `typeof index !== "number"` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.setActive('1')).toBe(false)
        expect(s.activeIndex).toBeNull()
    })

    it('returns false on a non-integer numeric index', () => {
        // Condition coverage: `!Number.isInteger(index)` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.setActive(1.5)).toBe(false)
    })

    it('returns false on a negative index', () => {
        // Condition coverage: `index < 0` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.setActive(-1)).toBe(false)
    })

    it('returns false on an out-of-range index', () => {
        // Condition coverage: `index >= internal.length` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.setActive(3)).toBe(false)
    })

    it('returns false when called with the currently active index (no-op)', () => {
        // Decision coverage: `activeIndex === index` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        s.setActive(0)
        expect(s.setActive(0)).toBe(false)
        expect(s.activeIndex).toBe(0)
    })
})

describe('createCheckpointState - reset', () => {
    it('clears the active index back to null', () => {
        const s = createCheckpointState({ checkpoints: cps })
        s.setActive(1)
        s.reset()
        expect(s.activeIndex).toBeNull()
    })
})

describe('createCheckpointState - getActivePosition', () => {
    const spawn = { x: 50, y: 60 }

    it('returns the spawn point when no checkpoint is active', () => {
        // Decision coverage: `activeIndex === null` true branch.
        const s = createCheckpointState({ checkpoints: cps })
        expect(s.getActivePosition(spawn)).toEqual(spawn)
    })

    it('returns the active checkpoint coordinates after setActive', () => {
        // Decision coverage: `activeIndex === null` false branch.
        const s = createCheckpointState({ checkpoints: cps })
        s.setActive(1)
        expect(s.getActivePosition(spawn)).toEqual({ x: 300, y: 400 })
    })
})
