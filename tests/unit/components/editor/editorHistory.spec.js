// Unit tests for the editor history module.
//
// The module is a pure JS factory with no Vue / DOM dependency, so the slide
// guidance ("test the unit in isolation, mock the dependents") translates here
// to: no mocks needed, just exercise every public method and every decision /
// condition of the implementation (white box).

import { describe, it, expect, beforeEach } from 'vitest'
import { createHistory } from '@/components/editor/editorHistory.js'

const opA = { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
const opB = { kind: 'world.set', x: 1, y: 0, prevGid: 0, nextGid: 2 }
const opC = { kind: 'world.set', x: 2, y: 0, prevGid: 0, nextGid: 3 }

describe('createHistory - factory and initial state', () => {
  it('returns an object exposing the expected public API', () => {
    const h = createHistory({ limit: 10 })
    expect(typeof h.push).toBe('function')
    expect(typeof h.undo).toBe('function')
    expect(typeof h.redo).toBe('function')
    expect(typeof h.canUndo).toBe('function')
    expect(typeof h.canRedo).toBe('function')
    expect(typeof h.clear).toBe('function')
  })

  it('starts with both stacks empty (canUndo and canRedo are false)', () => {
    const h = createHistory({ limit: 10 })
    expect(h.canUndo()).toBe(false)
    expect(h.canRedo()).toBe(false)
  })

  it('uses the default limit of 100 when called without arguments', () => {
    // Decision coverage on the destructuring default `{limit = 100} = {}`.
    const h = createHistory()
    for (let i = 0; i < 100; i++) h.push({ id: i })
    expect(h.canUndo()).toBe(true)

    // The 101st push must drop the oldest, but never throw.
    h.push({ id: 100 })
    // Pop everything: we expect exactly 100 ops to come back.
    let popped = 0
    while (h.canUndo()) {
      h.undo()
      popped++
    }
    expect(popped).toBe(100)
  })

  it('accepts an explicit limit of 1 (minimal-buffer edge case)', () => {
    const h = createHistory({ limit: 1 })
    h.push(opA)
    h.push(opB)
    expect(h.undo()).toBe(opB)
    expect(h.canUndo()).toBe(false)
  })

  it('treats every new createHistory instance as fully independent', () => {
    const h1 = createHistory({ limit: 5 })
    const h2 = createHistory({ limit: 5 })
    h1.push(opA)
    expect(h2.canUndo()).toBe(false)
    expect(h1.canUndo()).toBe(true)
  })
})

describe('createHistory - push', () => {
  let h
  beforeEach(() => {
    h = createHistory({ limit: 3 })
  })

  it('makes canUndo true after a single push', () => {
    h.push(opA)
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(false)
  })

  it('drops the redo stack on a new push (standard editor behaviour)', () => {
    h.push(opA)
    h.undo() // opA is now on the redo stack
    expect(h.canRedo()).toBe(true)

    h.push(opB) // a new edit must drop redo
    expect(h.canRedo()).toBe(false)
  })

  it('enforces the depth limit by dropping the oldest op (FIFO eviction on overflow)', () => {
    h.push(opA)
    h.push(opB)
    h.push(opC)
    h.push({ kind: 'world.set', x: 99, y: 99, prevGid: 0, nextGid: 9 }) // 4th push, limit = 3

    // Undoing must NOT return opA (the oldest), it must return the 4th op first
    // and then opC, opB. opA must have been evicted.
    const u1 = h.undo()
    const u2 = h.undo()
    const u3 = h.undo()
    expect(h.canUndo()).toBe(false)
    expect(u1.x).toBe(99)
    expect(u2).toBe(opC)
    expect(u3).toBe(opB)
  })

  it('does not drop anything when push count is exactly at the limit', () => {
    h.push(opA)
    h.push(opB)
    h.push(opC)
    // Three pushes, limit 3 → undo three times must yield C, B, A.
    expect(h.undo()).toBe(opC)
    expect(h.undo()).toBe(opB)
    expect(h.undo()).toBe(opA)
    expect(h.canUndo()).toBe(false)
  })

  it('keeps evicting the oldest when pushes go far beyond the limit', () => {
    for (let i = 0; i < 6; i++) {
      h.push({ kind: 'world.set', x: i, y: 0, prevGid: 0, nextGid: i + 1 })
    }
    expect(h.undo().x).toBe(5)
    expect(h.undo().x).toBe(4)
    expect(h.undo().x).toBe(3)
    expect(h.canUndo()).toBe(false)
  })

  it('does not touch the redo stack on push when there was nothing to redo', () => {
    expect(h.canRedo()).toBe(false)
    h.push(opA)
    expect(h.canRedo()).toBe(false)
  })

  it('stores the op by reference (no defensive cloning)', () => {
    const op = { kind: 'world.set', x: 1, y: 1, prevGid: 0, nextGid: 5 }
    h.push(op)
    expect(h.undo()).toBe(op)
  })
})

describe('createHistory - undo', () => {
  it('returns undefined and is a no-op on an empty stack (never throws)', () => {
    const h = createHistory({ limit: 5 })
    expect(() => h.undo()).not.toThrow()
    expect(h.undo()).toBeUndefined()
    expect(h.canUndo()).toBe(false)
    expect(h.canRedo()).toBe(false)
  })

  it('returns the most recent op and moves it to the redo stack', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    expect(h.undo()).toBe(opB)
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(true)
  })

  it('makes canUndo false once the undo stack is fully drained', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    expect(h.canUndo()).toBe(false)
  })

  it('additional undo on a fully drained stack stays a safe no-op', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    expect(h.undo()).toBeUndefined()
    expect(h.undo()).toBeUndefined()
    expect(h.canRedo()).toBe(true)
  })
})

describe('createHistory - redo', () => {
  it('returns undefined and is a no-op on an empty redo stack (never throws)', () => {
    const h = createHistory({ limit: 5 })
    expect(() => h.redo()).not.toThrow()
    expect(h.redo()).toBeUndefined()

    // Even after a push (which clears redo), redo must still no-op.
    h.push(opA)
    expect(h.redo()).toBeUndefined()
  })

  it('returns the previously undone op and moves it back onto the undo stack', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    const r = h.redo()
    expect(r).toBe(opA)
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(false)
  })

  it('walks back the redo stack in LIFO order', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.push(opC)
    h.undo() // C → redo
    h.undo() // B → redo (now redo = [C, B], top = B)

    expect(h.redo()).toBe(opB)
    expect(h.redo()).toBe(opC)
    expect(h.canRedo()).toBe(false)
  })

  it('additional redo on a drained redo stack stays a safe no-op', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    h.redo()
    expect(h.redo()).toBeUndefined()
    expect(h.redo()).toBeUndefined()
  })
})

describe('createHistory - canUndo / canRedo flags', () => {
  it('canUndo only reflects the undo stack (not the redo stack)', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    expect(h.canUndo()).toBe(false) // the op is now on redo, not undo
    expect(h.canRedo()).toBe(true)
  })

  it('canRedo flips back to false once the redo stack is fully drained', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.undo()
    h.redo()
    expect(h.canRedo()).toBe(false)
  })

  it('both flags can be true at the same time when a stack split occurs', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.undo()
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(true)
  })
})

describe('createHistory - clear', () => {
  it('empties both undo and redo stacks', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.undo() // one in undo, one in redo
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(true)

    h.clear()
    expect(h.canUndo()).toBe(false)
    expect(h.canRedo()).toBe(false)
    expect(h.undo()).toBeUndefined()
    expect(h.redo()).toBeUndefined()
  })

  it('does not throw when called on an already-empty history', () => {
    const h = createHistory({ limit: 5 })
    expect(() => h.clear()).not.toThrow()
    expect(h.canUndo()).toBe(false)
    expect(h.canRedo()).toBe(false)
  })

  it('leaves the instance reusable: pushes after clear behave as on a fresh instance', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.clear()

    h.push(opC)
    expect(h.canUndo()).toBe(true)
    expect(h.undo()).toBe(opC)
    expect(h.canUndo()).toBe(false)
  })

  it('respects the configured limit after a clear', () => {
    const h = createHistory({ limit: 2 })
    h.push(opA)
    h.push(opB)
    h.push(opC)
    h.clear()

    h.push(opA)
    h.push(opB)
    h.push(opC)
    expect(h.undo()).toBe(opC)
    expect(h.undo()).toBe(opB)
    expect(h.canUndo()).toBe(false)
  })
})

describe('createHistory - integrated push / undo / redo sequences', () => {
  it('push → undo → push correctly drops the previously undone op', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.undo() // opB → redo
    h.push(opC) // must drop opB from redo
    expect(h.canRedo()).toBe(false)

    // Undo order must now be C then A (B is gone).
    expect(h.undo()).toBe(opC)
    expect(h.undo()).toBe(opA)
    expect(h.canUndo()).toBe(false)
  })

  it('survives a long push/undo/redo round-trip without losing or duplicating ops', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.push(opC)
    expect(h.undo()).toBe(opC)
    expect(h.undo()).toBe(opB)
    expect(h.redo()).toBe(opB)
    expect(h.redo()).toBe(opC)
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(false)
  })

  it('multi-step undo followed by single redo only restores the top of redo', () => {
    const h = createHistory({ limit: 5 })
    h.push(opA)
    h.push(opB)
    h.push(opC)
    h.undo() // C → redo
    h.undo() // B → redo
    h.undo() // A → redo

    expect(h.redo()).toBe(opA)
    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(true)
  })

  it('a stress sequence of alternating undo/redo leaves the stacks balanced', () => {
    const h = createHistory({ limit: 10 })
    h.push(opA)
    h.push(opB)
    h.push(opC)

    for (let i = 0; i < 5; i++) {
      h.undo()
      h.redo()
    }

    expect(h.canUndo()).toBe(true)
    expect(h.canRedo()).toBe(false)
    expect(h.undo()).toBe(opC)
    expect(h.undo()).toBe(opB)
    expect(h.undo()).toBe(opA)
  })
})

describe('createHistory - op kind round-trip', () => {
  const ops = [
    { kind: 'world.set', x: 4, y: 7, prevGid: 0, nextGid: 12 },
    { kind: 'object.add', x: 10, y: 20, type: 'snail' },
    { kind: 'object.remove', x: 10, y: 20, objectType: 'snail' },
    { kind: 'object.update', x: 10, y: 20, newContent: 'shell' },
    { kind: 'checkpoint.add', x: 5, y: 5, index: 1 },
    { kind: 'checkpoint.remove', x: 5, y: 5, index: 1 },
  ]

  ops.forEach((op) => {
    it(`round-trips ${op.kind} through push / undo / redo`, () => {
      const h = createHistory({ limit: 5 })
      h.push(op)
      expect(h.undo()).toBe(op)
      expect(h.redo()).toBe(op)
      expect(h.canUndo()).toBe(true)
      expect(h.canRedo()).toBe(false)
    })
  })

  it('preserves mixed-kind ordering across an interleaved sequence', () => {
    const h = createHistory({ limit: 10 })
    h.push(ops[0])
    h.push(ops[1])
    h.push(ops[4])
    expect(h.undo()).toBe(ops[4])
    expect(h.undo()).toBe(ops[1])
    expect(h.undo()).toBe(ops[0])
  })

  it('keeps the exact reference identity of each op through the round-trip', () => {
    const h = createHistory({ limit: 10 })
    ops.forEach((op) => h.push(op))

    for (let i = ops.length - 1; i >= 0; i--) {
      expect(h.undo()).toBe(ops[i])
    }

    for (let i = 0; i < ops.length; i++) {
      expect(h.redo()).toBe(ops[i])
    }
  })

  it('does not mutate the payload of an op when storing it', () => {
    const op = { kind: 'object.update', x: 1, y: 2, newContent: 'shell' }
    const snapshot = JSON.parse(JSON.stringify(op))
    const h = createHistory({ limit: 5 })
    h.push(op)
    h.undo()
    h.redo()
    expect(op).toEqual(snapshot)
  })
})