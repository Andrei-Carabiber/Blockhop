import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useDirtyBuffer } from '@/composables/useDirtyBuffer'


function makeBuffer({ saveFn, discardFn } = {}) {
  return useDirtyBuffer({
    saveFn:    saveFn    ?? vi.fn().mockResolvedValue(),
    discardFn: discardFn ?? vi.fn().mockResolvedValue(),
  })
}

// checks if at the start everything is clean
describe('useDirtyBuffer initial state', () => {
  it('hasUnsavedChanges is false on a fresh instance', () => {
    const { hasUnsavedChanges } = makeBuffer()
    expect(hasUnsavedChanges.value).toBe(false)
  })
})


describe('useDirtyBuffer push()', () => {
  it('flips hasUnsavedChanges to true after the first push', () => {
    const { hasUnsavedChanges, push } = makeBuffer()
    push({ kind: 'world.set', x: 0, y: 0 })
    expect(hasUnsavedChanges.value).toBe(true)
  })

  it('remains true after multiple pushes', () => {
    const { hasUnsavedChanges, push } = makeBuffer()
    push({ kind: 'world.set', x: 0, y: 0 })
    push({ kind: 'world.set', x: 1, y: 1 })
    expect(hasUnsavedChanges.value).toBe(true)
  })
})

describe('useDirtyBuffer save()', () => {
  it('calls the injected saveFn', async () => {
    const saveFn = vi.fn().mockResolvedValue()
    const { save, push } = makeBuffer({ saveFn })
    push({ kind: 'world.set' })
    await save()
    expect(saveFn).toHaveBeenCalledOnce()
  })

  it('clears hasUnsavedChanges on success', async () => {
    const { save, push, hasUnsavedChanges } = makeBuffer()
    push({ kind: 'world.set' })
    await save()
    expect(hasUnsavedChanges.value).toBe(false)
  })

  it('leaves hasUnsavedChanges true when saveFn rejects', async () => {
    const saveFn = vi.fn().mockRejectedValue(new Error('network'))
    const { save, push, hasUnsavedChanges } = makeBuffer({ saveFn })
    push({ kind: 'world.set' })
    await save().catch(() => {})
    expect(hasUnsavedChanges.value).toBe(true)
  })

  it('re-throws the error from saveFn so callers can handle it', async () => {
    const saveFn = vi.fn().mockRejectedValue(new Error('oops'))
    const { save, push } = makeBuffer({ saveFn })
    push({})
    await expect(save()).rejects.toThrow('oops')
  })
})

describe('useDirtyBuffer discard()', () => {
  it('calls the injected discardFn', async () => {
    const discardFn = vi.fn().mockResolvedValue()
    const { discard, push } = makeBuffer({ discardFn })
    push({ kind: 'world.set' })
    await discard()
    expect(discardFn).toHaveBeenCalledOnce()
  })

  it('clears hasUnsavedChanges on success', async () => {
    const { discard, push, hasUnsavedChanges } = makeBuffer()
    push({ kind: 'world.set' })
    await discard()
    expect(hasUnsavedChanges.value).toBe(false)
  })

  it('leaves hasUnsavedChanges true when discardFn rejects', async () => {
    const discardFn = vi.fn().mockRejectedValue(new Error('reload failed'))
    const { discard, push, hasUnsavedChanges } = makeBuffer({ discardFn })
    push({})
    await discard().catch(() => {})
    expect(hasUnsavedChanges.value).toBe(true)
  })
})

describe('useDirtyBuffer tryLeave()', () => {
  it('returns true immediately when there are no unsaved changes', async () => {
    const showDialog = vi.fn()
    const { tryLeave } = makeBuffer()
    const result = await tryLeave(showDialog)
    expect(result).toBe(true)
    expect(showDialog).not.toHaveBeenCalled()
  })

  it('opens the dialog when there are unsaved changes', async () => {
    const showDialog = vi.fn().mockResolvedValue('cancel')
    const { tryLeave, push } = makeBuffer()
    push({})
    await tryLeave(showDialog)
    expect(showDialog).toHaveBeenCalledOnce()
  })

  it('returns true and calls save when the user chooses Save', async () => {
    const saveFn = vi.fn().mockResolvedValue()
    const showDialog = vi.fn().mockResolvedValue('save')
    const { tryLeave, push } = makeBuffer({ saveFn })
    push({})
    const result = await tryLeave(showDialog)
    expect(saveFn).toHaveBeenCalledOnce()
    expect(result).toBe(true)
  })

  it('returns true and calls discard when the user chooses Discard', async () => {
    const discardFn = vi.fn().mockResolvedValue()
    const showDialog = vi.fn().mockResolvedValue('discard')
    const { tryLeave, push } = makeBuffer({ discardFn })
    push({})
    const result = await tryLeave(showDialog)
    expect(discardFn).toHaveBeenCalledOnce()
    expect(result).toBe(true)
  })

  it('returns false when the user chooses Cancel', async () => {
    const showDialog = vi.fn().mockResolvedValue('cancel')
    const { tryLeave, push } = makeBuffer()
    push({})
    const result = await tryLeave(showDialog)
    expect(result).toBe(false)
  })
})