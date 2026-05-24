import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'

import LevelEditorView from '@/views/LevelEditorView.vue'
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'

// Mock the two editor API services so the view never hits the network.
vi.mock('@/services/worldLayerEditorApi.js', () => ({
  default: {
    getWorldLayer: vi.fn(),
    updateTileInWorldLayer: vi.fn(),
    removeTileFromWorldLayer: vi.fn()
  }
}))

vi.mock('@/services/objectLayerEditorApi.js', () => ({
  default: {
    getObjectLayer: vi.fn(),
    addObject: vi.fn(),
    removeObject: vi.fn(),
    updateObjectProperty: vi.fn()
  }
}))

// A non-empty world so the canvas is rendered (the v-if guard requires tiles.length > 0).
const initialTiles = Array.from({ length: 14 }, () => Array.from({ length: 256 }, () => 0))

function makeOkResponses({ tiles = initialTiles, objects = [] } = {}) {
  WorldLayerApi.getWorldLayer.mockResolvedValue({ tiles })
  WorldLayerApi.updateTileInWorldLayer.mockResolvedValue({ tiles })
  WorldLayerApi.removeTileFromWorldLayer.mockResolvedValue({ tiles })
  ObjectLayerApi.getObjectLayer.mockResolvedValue({ objects })
  ObjectLayerApi.addObject.mockResolvedValue({})
  ObjectLayerApi.removeObject.mockResolvedValue({})
  ObjectLayerApi.updateObjectProperty.mockResolvedValue({})
}

async function mountView({ objects = [] } = {}) {
  makeOkResponses({ objects })
  const wrapper = mount(LevelEditorView, {
    global: {
      mocks: {
        $route: { params: { levelId: 'L1' } },
        $router: { push: vi.fn() }
      },
      stubs: {
        LevelEditorCanvas: true,
        WorldLayerToolbar: true,
        ObjectLayerToolbar: true,
        ObjectPropertyPanel: true
      }
    }
  })
  await flushPromises()
  return wrapper
}

beforeEach(() => {
  vi.clearAllMocks()
})

// ---------------------------------------------------------------------------
// Lifecycle
// ---------------------------------------------------------------------------

describe('LevelEditorView - mount / unmount lifecycle', () => {
  it('fetches both world and object layers on mount', async () => {
    await mountView()
    expect(WorldLayerApi.getWorldLayer).toHaveBeenCalledWith('L1')
    expect(ObjectLayerApi.getObjectLayer).toHaveBeenCalledWith('L1')
  })

  it('registers a window keydown listener on mount and removes it on unmount', async () => {
    const addSpy = vi.spyOn(window, 'addEventListener')
    const removeSpy = vi.spyOn(window, 'removeEventListener')

    const wrapper = await mountView()
    const addCall = addSpy.mock.calls.find(([type]) => type === 'keydown')
    expect(addCall).toBeTruthy()
    const handler = addCall[1]

    wrapper.unmount()
    const removeCall = removeSpy.mock.calls.find(([type]) => type === 'keydown')
    expect(removeCall).toBeTruthy()
    expect(removeCall[1]).toBe(handler) // same reference, otherwise removeEventListener is silently a no-op
  })

  it('clears the history when the view is unmounted', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 1, y: 1, gid: 5 }, {
      kind: 'world.set', x: 1, y: 1, prevGid: 0, nextGid: 5
    })
    await flushPromises()
    expect(wrapper.vm.canUndo).toBe(true)

    wrapper.unmount()
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.canRedo).toBe(false)
  })
})



describe('LevelEditorView - mount calls each API exactly once', () => {
  it('calls getWorldLayer exactly once', async () => {
    await mountView()
    expect(WorldLayerApi.getWorldLayer).toHaveBeenCalledOnce()
  })

  it('calls getObjectLayer exactly once', async () => {
    await mountView()
    expect(ObjectLayerApi.getObjectLayer).toHaveBeenCalledOnce()
  })
})

// ---------------------------------------------------------------------------
// canUndo / canRedo flags
// ---------------------------------------------------------------------------

describe('LevelEditorView - canUndo / canRedo flags', () => {
  it('starts with both flags false', async () => {
    const wrapper = await mountView()
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.canRedo).toBe(false)
  })

  it('flips canUndo to true after a successful tile update', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1
    })
    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.canRedo).toBe(false)
  })

  it('flips canRedo to true after an undo, and back to false after a new edit', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1
    })
    await wrapper.vm.handleUndo()
    expect(wrapper.vm.canRedo).toBe(true)

    await wrapper.vm.handleTileUpdate({ x: 1, y: 1, gid: 2 }, {
      kind: 'world.set', x: 1, y: 1, prevGid: 0, nextGid: 2
    })
    // A new edit must drop the redo stack (standard editor behaviour).
    expect(wrapper.vm.canRedo).toBe(false)
  })
})

// ---------------------------------------------------------------------------
// Handlers - World Layer
// ---------------------------------------------------------------------------

describe('LevelEditorView - world layer handlers', () => {
  it('handleTileUpdate calls the API and pushes the op on success', async () => {
    const wrapper = await mountView()
    const op = { kind: 'world.set', x: 3, y: 4, prevGid: 0, nextGid: 7 }
    await wrapper.vm.handleTileUpdate({ x: 3, y: 4, gid: 7 }, op)
    expect(WorldLayerApi.updateTileInWorldLayer).toHaveBeenCalledWith('L1', 3, 4, 7)
    expect(wrapper.vm.canUndo).toBe(true)
  })

  it('handleTileUpdate does not push the op when the API call fails', async () => {
    const wrapper = await mountView()
    WorldLayerApi.updateTileInWorldLayer.mockRejectedValueOnce(new Error('boom'))
    await wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1
    })
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.errors.length).toBeGreaterThan(0)
  })

  it('handleTileRemove calls the API and pushes the op on success', async () => {
    const wrapper = await mountView()
    const op = { kind: 'world.clear', x: 2, y: 2, prevGid: 9 }
    await wrapper.vm.handleTileRemove({ x: 2, y: 2 }, op)
    expect(WorldLayerApi.removeTileFromWorldLayer).toHaveBeenCalledWith('L1', 2, 2)
    expect(wrapper.vm.canUndo).toBe(true)
  })
})

// ---------------------------------------------------------------------------
// Handlers - Object Layer
// ---------------------------------------------------------------------------

describe('LevelEditorView - object layer handlers', () => {
  it('handleObjectAdd calls addObject + refetch and pushes the op', async () => {
    const wrapper = await mountView()
    const op = { kind: 'object.add', x: 5, y: 5, nextObject: 'COIN_GOLD' }
    await wrapper.vm.handleObjectAdd({ x: 5, y: 5, object: 'COIN_GOLD' }, op)
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 5, 5, 'COIN_GOLD')
    expect(ObjectLayerApi.getObjectLayer).toHaveBeenCalledTimes(2) // mount + refetch
    expect(wrapper.vm.canUndo).toBe(true)
  })

  it('handleObjectRemove pushes an op carrying the prevObject snapshot (type + content)', async () => {
    const existing = { x: 6, y: 6, type: 'BOX', content: 'hello' }
    const wrapper = await mountView({ objects: [existing] })

    const opFromCanvas = {
      kind: 'object.remove',
      x: 6, y: 6,
      prevObject: { ...existing }
    }
    await wrapper.vm.handleObjectRemove({ x: 6, y: 6 }, opFromCanvas)

    expect(ObjectLayerApi.removeObject).toHaveBeenCalledWith('L1', 6, 6, 'BOX')
    expect(wrapper.vm.canUndo).toBe(true)

    // Undoing must re-add and restore content.
    await wrapper.vm.handleUndo()
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 6, 6, 'BOX')
    expect(ObjectLayerApi.updateObjectProperty).toHaveBeenCalledWith('L1', 6, 6, 'hello')
  })
})

// ---------------------------------------------------------------------------
// Handlers - property panel save
// ---------------------------------------------------------------------------

describe('LevelEditorView - handlePropertySave', () => {
  it('pushes object.update only when content actually changed', async () => {
    const before = { x: 1, y: 1, type: 'BOX', content: 'old' }
    const wrapper = await mountView({ objects: [before] })

    wrapper.vm.editingObject = { ...before, content: 'new' }
    await wrapper.vm.handlePropertySave()

    expect(ObjectLayerApi.updateObjectProperty).toHaveBeenCalledWith('L1', 1, 1, 'new')
    expect(wrapper.vm.canUndo).toBe(true)

    // Undo must write the previous content back.
    await wrapper.vm.handleUndo()
    expect(ObjectLayerApi.updateObjectProperty).toHaveBeenLastCalledWith('L1', 1, 1, 'old')
  })

  it('does not push any op when content is unchanged', async () => {
    const before = { x: 2, y: 2, type: 'BOX', content: 'same' }
    const wrapper = await mountView({ objects: [before] })

    wrapper.vm.editingObject = { ...before }
    await wrapper.vm.handlePropertySave()

    expect(ObjectLayerApi.updateObjectProperty).toHaveBeenCalledTimes(1)
    expect(wrapper.vm.canUndo).toBe(false)
  })
})

// ---------------------------------------------------------------------------
// applyOp - undo / redo dispatch for every kind
// ---------------------------------------------------------------------------

describe('LevelEditorView - undo / redo dispatch', () => {
  it('handleUndo on an empty stack is a no-op (no API call, no throw)', async () => {
    const wrapper = await mountView()
    await expect(wrapper.vm.handleUndo()).resolves.toBeUndefined()
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })

  it('handleRedo on an empty stack is a no-op', async () => {
    const wrapper = await mountView()
    await expect(wrapper.vm.handleRedo()).resolves.toBeUndefined()
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.set with prevGid != 0 restores the previous gid', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 1, y: 1, gid: 7 }, {
      kind: 'world.set', x: 1, y: 1, prevGid: 3, nextGid: 7
    })
    WorldLayerApi.updateTileInWorldLayer.mockClear()

    await wrapper.vm.handleUndo()
    expect(WorldLayerApi.updateTileInWorldLayer).toHaveBeenCalledWith('L1', 1, 1, 3)
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.set with prevGid === 0 removes the tile', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 5 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 5
    })
    WorldLayerApi.updateTileInWorldLayer.mockClear()
    WorldLayerApi.removeTileFromWorldLayer.mockClear()

    await wrapper.vm.handleUndo()
    expect(WorldLayerApi.removeTileFromWorldLayer).toHaveBeenCalledWith('L1', 0, 0)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.clear restores prevGid', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileRemove({ x: 4, y: 4 }, {
      kind: 'world.clear', x: 4, y: 4, prevGid: 11
    })
    WorldLayerApi.updateTileInWorldLayer.mockClear()

    await wrapper.vm.handleUndo()
    expect(WorldLayerApi.updateTileInWorldLayer).toHaveBeenCalledWith('L1', 4, 4, 11)
  })

  it('undo of object.add removes the added object', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleObjectAdd({ x: 1, y: 2, object: 'COIN_BRONZE' }, {
      kind: 'object.add', x: 1, y: 2, nextObject: 'COIN_BRONZE'
    })
    ObjectLayerApi.removeObject.mockClear()

    await wrapper.vm.handleUndo()
    expect(ObjectLayerApi.removeObject).toHaveBeenCalledWith('L1', 1, 2, 'COIN_BRONZE')
  })

  it('undo of object.remove without content only re-adds the object', async () => {
    const existing = { x: 8, y: 8, type: 'SPAWN' } // no content field
    const wrapper = await mountView({ objects: [existing] })

    await wrapper.vm.handleObjectRemove({ x: 8, y: 8 }, {
      kind: 'object.remove', x: 8, y: 8, prevObject: { ...existing }
    })
    ObjectLayerApi.addObject.mockClear()
    ObjectLayerApi.updateObjectProperty.mockClear()

    await wrapper.vm.handleUndo()
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 8, 8, 'SPAWN')
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })

  it('redo of world.set re-applies nextGid', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileUpdate({ x: 9, y: 9, gid: 4 }, {
      kind: 'world.set', x: 9, y: 9, prevGid: 0, nextGid: 4
    })
    await wrapper.vm.handleUndo()
    WorldLayerApi.updateTileInWorldLayer.mockClear()

    await wrapper.vm.handleRedo()
    expect(WorldLayerApi.updateTileInWorldLayer).toHaveBeenCalledWith('L1', 9, 9, 4)
  })

  it('redo of world.clear re-removes the tile', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleTileRemove({ x: 4, y: 5 }, {
      kind: 'world.clear', x: 4, y: 5, prevGid: 11
    })
    await wrapper.vm.handleUndo()
    WorldLayerApi.removeTileFromWorldLayer.mockClear()

    await wrapper.vm.handleRedo()
    expect(WorldLayerApi.removeTileFromWorldLayer).toHaveBeenCalledWith('L1', 4, 5)
  })

  it('redo of object.add re-adds the object', async () => {
    const wrapper = await mountView()
    await wrapper.vm.handleObjectAdd({ x: 2, y: 3, object: 'BOX' }, {
      kind: 'object.add', x: 2, y: 3, nextObject: 'BOX'
    })
    await wrapper.vm.handleUndo()
    ObjectLayerApi.addObject.mockClear()

    await wrapper.vm.handleRedo()
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 2, 3, 'BOX')
  })

  it('redo of object.remove re-removes the object', async () => {
    const existing = { x: 7, y: 7, type: 'COIN_GOLD', content: '' }
    const wrapper = await mountView({ objects: [existing] })
    await wrapper.vm.handleObjectRemove({ x: 7, y: 7 }, {
      kind: 'object.remove', x: 7, y: 7, prevObject: { ...existing }
    })
    await wrapper.vm.handleUndo()
    ObjectLayerApi.removeObject.mockClear()

    await wrapper.vm.handleRedo()
    expect(ObjectLayerApi.removeObject).toHaveBeenCalledWith('L1', 7, 7, 'COIN_GOLD')
  })

  it('applyOp with an unknown op kind is silently ignored', async () => {
    const wrapper = await mountView()
    await expect(wrapper.vm.applyOp({ kind: 'who.knows', x: 0, y: 0 }, true)).resolves.toBeUndefined()
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
    expect(ObjectLayerApi.addObject).not.toHaveBeenCalled()
    expect(wrapper.vm.errors).toEqual([])
  })

  it('applyOp catches API errors and surfaces them via this.errors instead of throwing', async () => {
    const wrapper = await mountView()
    WorldLayerApi.updateTileInWorldLayer.mockRejectedValueOnce(new Error('network down'))
    await expect(wrapper.vm.applyOp(
      { kind: 'world.set', x: 0, y: 0, prevGid: 1, nextGid: 2 },
      /* reverse */ true
    )).resolves.toBeUndefined()
    expect(wrapper.vm.errors.some(e => e.includes('network down'))).toBe(true)
  })

  it('pushOp ignores a falsy op (defensive guard)', async () => {
    const wrapper = await mountView()
    wrapper.vm.pushOp(undefined)
    wrapper.vm.pushOp(null)
    expect(wrapper.vm.canUndo).toBe(false)
  })
})

// ---------------------------------------------------------------------------
// onKeydown
// ---------------------------------------------------------------------------

function fakeKey({ key = 'z', metaKey = false, ctrlKey = false, shiftKey = false, target = null } = {}) {
  return {
    key, metaKey, ctrlKey, shiftKey, target,
    preventDefault: vi.fn()
  }
}

describe('LevelEditorView - onKeydown', () => {
  it('Cmd+Z triggers undo', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    const evt = fakeKey({ metaKey: true })
    wrapper.vm.onKeydown(evt)
    expect(undoSpy).toHaveBeenCalled()
    expect(evt.preventDefault).toHaveBeenCalled()
  })

  it('Cmd+Shift+Z triggers redo', async () => {
    const wrapper = await mountView()
    const redoSpy = vi.spyOn(wrapper.vm, 'handleRedo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ metaKey: true, shiftKey: true }))
    expect(redoSpy).toHaveBeenCalled()
  })

  it('Ctrl+Z triggers undo', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ ctrlKey: true }))
    expect(undoSpy).toHaveBeenCalled()
  })

  it('Ctrl+Shift+Z triggers redo', async () => {
    const wrapper = await mountView()
    const redoSpy = vi.spyOn(wrapper.vm, 'handleRedo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ ctrlKey: true, shiftKey: true }))
    expect(redoSpy).toHaveBeenCalled()
  })

  it('plain Z without any modifier is ignored', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    const redoSpy = vi.spyOn(wrapper.vm, 'handleRedo').mockResolvedValue()
    const evt = fakeKey({})
    wrapper.vm.onKeydown(evt)
    expect(undoSpy).not.toHaveBeenCalled()
    expect(redoSpy).not.toHaveBeenCalled()
    expect(evt.preventDefault).not.toHaveBeenCalled()
  })

  it('non-Z keys with modifier are ignored', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ metaKey: true, key: 's' }))
    expect(undoSpy).not.toHaveBeenCalled()
  })

  it('Cmd+Z with focus inside an INPUT is ignored', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ metaKey: true, target: { tagName: 'INPUT' } }))
    expect(undoSpy).not.toHaveBeenCalled()
  })

  it('Cmd+Z with focus inside a TEXTAREA is ignored', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ metaKey: true, target: { tagName: 'TEXTAREA' } }))
    expect(undoSpy).not.toHaveBeenCalled()
  })

  it('Cmd+Z with focus inside a contentEditable element is ignored', async () => {
    const wrapper = await mountView()
    const undoSpy = vi.spyOn(wrapper.vm, 'handleUndo').mockResolvedValue()
    wrapper.vm.onKeydown(fakeKey({ metaKey: true, target: { tagName: 'DIV', isContentEditable: true } }))
    expect(undoSpy).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// Existing state setters and error paths (smoke coverage)
// ---------------------------------------------------------------------------

describe('LevelEditorView - selection setters', () => {
  it('handleGidSelection sets the selected gid and switches mode to WorldLayer', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleGidSelection(7)
    expect(wrapper.vm.selectedWorldGid).toBe(7)
    expect(wrapper.vm.mode).toBe('WorldLayer')
    expect(wrapper.vm.selectedObject).toBe(null)
  })

  it('handleObjectSelection sets the selected object and switches mode to ObjectLayer', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleObjectSelection('SPAWN')
    expect(wrapper.vm.selectedObject).toBe('SPAWN')
    expect(wrapper.vm.mode).toBe('ObjectLayer')
    expect(wrapper.vm.selectedWorldGid).toBe(0)
  })

  it('handleObjectEdit opens the property panel with a copy of the object', async () => {
    const wrapper = await mountView()
    const obj = { x: 1, y: 2, type: 'BOX', content: 'hello' }
    wrapper.vm.handleObjectEdit(obj)
    expect(wrapper.vm.propertyPanelVisible).toBe(true)
    expect(wrapper.vm.editingObject).toEqual(obj)
    expect(wrapper.vm.editingObject).not.toBe(obj) // shallow clone
    expect(wrapper.vm.propertyError).toBe('')
  })
})

describe('LevelEditorView - error paths', () => {
  it('handleWorldLayerFetch surfaces the error message', async () => {
    const wrapper = await mountView()
    WorldLayerApi.getWorldLayer.mockRejectedValueOnce(new Error('world boom'))
    await wrapper.vm.handleWorldLayerFetch()
    expect(wrapper.vm.errors.some(e => e.includes('world boom'))).toBe(true)
  })

  it('handleObjectLayerFetch surfaces the error message', async () => {
    const wrapper = await mountView()
    ObjectLayerApi.getObjectLayer.mockRejectedValueOnce(new Error('obj boom'))
    await wrapper.vm.handleObjectLayerFetch()
    expect(wrapper.vm.errors.some(e => e.includes('obj boom'))).toBe(true)
  })

  it('handleTileRemove surfaces the error and does not push an op', async () => {
    const wrapper = await mountView()
    WorldLayerApi.removeTileFromWorldLayer.mockRejectedValueOnce(new Error('rm boom'))
    await wrapper.vm.handleTileRemove({ x: 0, y: 0 }, {
      kind: 'world.clear', x: 0, y: 0, prevGid: 1
    })
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.errors.some(e => e.includes('rm boom'))).toBe(true)
  })

  it('handleObjectAdd surfaces the error and does not push an op', async () => {
    const wrapper = await mountView()
    ObjectLayerApi.addObject.mockRejectedValueOnce(new Error('add boom'))
    await wrapper.vm.handleObjectAdd({ x: 0, y: 0, object: 'BOX' }, {
      kind: 'object.add', x: 0, y: 0, nextObject: 'BOX'
    })
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.errors.some(e => e.includes('add boom'))).toBe(true)
  })

  it('handleObjectRemove surfaces the error and does not push an op', async () => {
    const wrapper = await mountView({ objects: [{ x: 0, y: 0, type: 'BOX' }] })
    ObjectLayerApi.removeObject.mockRejectedValueOnce(new Error('rm-obj boom'))
    await wrapper.vm.handleObjectRemove({ x: 0, y: 0 }, {
      kind: 'object.remove', x: 0, y: 0, prevObject: { x: 0, y: 0, type: 'BOX' }
    })
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.errors.some(e => e.includes('rm-obj boom'))).toBe(true)
  })

  it('handlePropertySave returns early when there is no editingObject', async () => {
    const wrapper = await mountView()
    wrapper.vm.editingObject = null
    await wrapper.vm.handlePropertySave()
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
    expect(wrapper.vm.isSavingProperties).toBe(false)
  })

  it('handlePropertySave surfaces the error via propertyError without pushing an op', async () => {
    const wrapper = await mountView({ objects: [{ x: 1, y: 1, type: 'BOX', content: 'old' }] })
    wrapper.vm.editingObject = { x: 1, y: 1, type: 'BOX', content: 'new' }
    ObjectLayerApi.updateObjectProperty.mockRejectedValueOnce(new Error('patch boom'))

    await wrapper.vm.handlePropertySave()
    expect(wrapper.vm.propertyError).toBe('patch boom')
    expect(wrapper.vm.canUndo).toBe(false)
    expect(wrapper.vm.isSavingProperties).toBe(false)
  })
})


// ---------------------------------------------------------------------------
// world set goes into dirtyOps not API  
// ---------------------------------------------------------------------------

describe('LevelEditorView - dirtyOps buffer', () => {
  it('a world-set op pushes onto dirtyOps without calling updateTileInWorldLayer', async () => {
    const wrapper = await mountView()
    WorldLayerApi.updateTileInWorldLayer.mockClear()

    wrapper.vm.handleTileUpdate(
      { x: 1, y: 1, gid: 5 },
      { kind: 'world.set', x: 1, y: 1, prevGid: 0, nextGid: 5 }
    )

    expect(wrapper.vm.dirtyOps.some(op => op.kind === 'world.set')).toBe(true)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('hasUnsavedChanges becomes true after a tile update', async () => {
    const wrapper = await mountView()
    expect(wrapper.vm.hasUnsavedChanges).toBe(false)

    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )

    expect(wrapper.vm.hasUnsavedChanges).toBe(true)
  })
})



// ---------------------------------------------------------------------------
// save() 
// ---------------------------------------------------------------------------

describe('LevelEditorView - save()', () => {
  it('calls WorldLayerApi.saveBatch with collapsed world ops', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 5 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 5 }
    )

    await wrapper.vm.save()

    expect(WorldLayerApi.saveBatch).toHaveBeenCalledWith(
      'L1',
      expect.arrayContaining([expect.objectContaining({ x: 0, y: 0, gid: 5 })])
    )
  })

  it('calls ObjectLayerApi.saveBatch with object ops', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleObjectAdd(
      { x: 1, y: 1, object: 'BOX' },
      { kind: 'object.add', x: 1, y: 1, nextObject: 'BOX' }
    )

    await wrapper.vm.save()

    expect(ObjectLayerApi.saveBatch).toHaveBeenCalledWith(
      'L1',
      expect.arrayContaining([expect.objectContaining({ type: 'add', x: 1, y: 1, objectType: 'BOX' })])
    )
  })

  it('clears dirtyOps and hasUnsavedChanges after a successful save', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 3 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 3 }
    )

    await wrapper.vm.save()

    expect(wrapper.vm.dirtyOps).toHaveLength(0)
    expect(wrapper.vm.hasUnsavedChanges).toBe(false)
  })

  it('does not call saveBatch when dirtyOps is empty', async () => {
    const wrapper = await mountView()
    await wrapper.vm.save()
    expect(WorldLayerApi.saveBatch).not.toHaveBeenCalled()
    expect(ObjectLayerApi.saveBatch).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// discard() — reloads from server, no PATCH
// ---------------------------------------------------------------------------

describe('LevelEditorView - discard()', () => {
  it('calls getWorldLayer again on discard', async () => {
    const wrapper = await mountView()
    WorldLayerApi.getWorldLayer.mockClear()

    await wrapper.vm.discard()

    expect(WorldLayerApi.getWorldLayer).toHaveBeenCalledOnce()
    expect(WorldLayerApi.getWorldLayer).toHaveBeenCalledWith('L1')
  })

  it('calls getObjectLayer again on discard', async () => {
    const wrapper = await mountView()
    ObjectLayerApi.getObjectLayer.mockClear()

    await wrapper.vm.discard()

    expect(ObjectLayerApi.getObjectLayer).toHaveBeenCalledOnce()
  })

  it('does NOT call saveBatch during discard', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )
    WorldLayerApi.saveBatch.mockClear()

    await wrapper.vm.discard()

    expect(WorldLayerApi.saveBatch).not.toHaveBeenCalled()
    expect(ObjectLayerApi.saveBatch).not.toHaveBeenCalled()
  })

  it('does NOT call updateLevelProperties during discard', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )
    CreatorLevelsApi.updateLevelProperties.mockClear()

    await wrapper.vm.discard()

    expect(CreatorLevelsApi.updateLevelProperties).not.toHaveBeenCalled()
  })

  it('clears dirtyOps and hasUnsavedChanges after discard', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )

    await wrapper.vm.discard()

    expect(wrapper.vm.dirtyOps).toHaveLength(0)
    expect(wrapper.vm.hasUnsavedChanges).toBe(false)
  })
})

// ---------------------------------------------------------------------------
// UnsavedChangesDialog 
// ---------------------------------------------------------------------------

describe('LevelEditorView - UnsavedChangesDialog', () => {
  it('dialogVisible is false on mount', async () => {
    const wrapper = await mountView()
    expect(wrapper.vm.dialogVisible).toBe(false)
  })

  it('tryLeave opens the dialog when there are unsaved changes', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )

    const leavePromise = wrapper.vm.tryLeave()
    await flushPromises()

    expect(wrapper.vm.dialogVisible).toBe(true)

    // Resolve so the test does not hang
    wrapper.vm.onDialogCancel()
    await leavePromise
  })

  it('tryLeave returns true immediately when there are no unsaved changes', async () => {
    const wrapper = await mountView()
    const result = await wrapper.vm.tryLeave()
    expect(result).toBe(true)
    expect(wrapper.vm.dialogVisible).toBe(false)
  })

  it('tryLeave returns false when the user cancels the dialog', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )

    const leavePromise = wrapper.vm.tryLeave()
    await flushPromises()
    wrapper.vm.onDialogCancel()
    const result = await leavePromise

    expect(result).toBe(false)
  })

  it('tryLeave saves and returns true when the user chooses Save', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )

    const leavePromise = wrapper.vm.tryLeave()
    await flushPromises()
    wrapper.vm.onDialogSave()
    const result = await leavePromise

    expect(result).toBe(true)
    expect(WorldLayerApi.saveBatch).toHaveBeenCalledOnce()
  })

  it('tryLeave discards and returns true when the user chooses Discard', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate(
      { x: 0, y: 0, gid: 1 },
      { kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1 }
    )
    WorldLayerApi.getWorldLayer.mockClear()

    const leavePromise = wrapper.vm.tryLeave()
    await flushPromises()
    wrapper.vm.onDialogDiscard()
    const result = await leavePromise

    expect(result).toBe(true)
    expect(WorldLayerApi.getWorldLayer).toHaveBeenCalledOnce()
  })
})



// ---------------------------------------------------------------------------
// Ctrl/Cmd+S — triggers save(), and does not propagate
// NOT trigger undo, but nothing checks that it DOES trigger save.
// ---------------------------------------------------------------------------

describe('LevelEditorView - Ctrl/Cmd+S triggers save', () => {
  it('Ctrl+S triggers save() and calls preventDefault', async () => {
    const wrapper = await mountView()
    const saveSpy = vi.spyOn(wrapper.vm, 'save').mockResolvedValue()
    const evt = {
      key: 's', ctrlKey: true, metaKey: false,
      shiftKey: false, target: null, preventDefault: vi.fn(),
    }

    await wrapper.vm.onKeydown(evt)

    expect(saveSpy).toHaveBeenCalledOnce()
    expect(evt.preventDefault).toHaveBeenCalled()
  })

  it('Cmd+S triggers save() and calls preventDefault', async () => {
    const wrapper = await mountView()
    const saveSpy = vi.spyOn(wrapper.vm, 'save').mockResolvedValue()
    const evt = {
      key: 's', ctrlKey: false, metaKey: true,
      shiftKey: false, target: null, preventDefault: vi.fn(),
    }

    await wrapper.vm.onKeydown(evt)

    expect(saveSpy).toHaveBeenCalledOnce()
    expect(evt.preventDefault).toHaveBeenCalled()
  })
})


// ---------------------------------------------------------------------------
// White-box: compound conditions in applyOp / handleObjectRemove
// (See lecture slides on Condition Coverage: each sub-expression of a
//  short-circuit && chain must be exercised on its own.)
// ---------------------------------------------------------------------------

describe('LevelEditorView - condition coverage on prevContent guards', () => {
  it('object.remove undo with prevContent === null does NOT call updateObjectProperty', async () => {
    // Sub-condition: prevContent !== null is FALSE.
    const wrapper = await mountView()
    await wrapper.vm.applyOp(
      { kind: 'object.remove', x: 0, y: 0, prevObject: { type: 'BOX', content: null } },
      /* reverse */ true
    )
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 0, 0, 'BOX')
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })

  it('object.remove undo with prevContent === "" does NOT call updateObjectProperty', async () => {
    // Sub-condition: prevContent !== "" is FALSE.
    const wrapper = await mountView()
    await wrapper.vm.applyOp(
      { kind: 'object.remove', x: 1, y: 1, prevObject: { type: 'BOX', content: '' } },
      /* reverse */ true
    )
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 1, 1, 'BOX')
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })
})

describe('LevelEditorView - condition coverage on handleObjectRemove fallback', () => {
  it('falls back to the local objects copy when called WITHOUT an op argument', async () => {
    // Sub-condition: (op && op.prevObject) is FALSE because op is undefined.
    const existing = { x: 4, y: 4, type: 'COIN_GOLD', content: 'tip' }
    const wrapper = await mountView({ objects: [existing] })

    await wrapper.vm.handleObjectRemove({ x: 4, y: 4 })
    expect(wrapper.vm.canUndo).toBe(true)

    await wrapper.vm.handleUndo()
    expect(ObjectLayerApi.addObject).toHaveBeenCalledWith('L1', 4, 4, 'COIN_GOLD')
    expect(ObjectLayerApi.updateObjectProperty).toHaveBeenCalledWith('L1', 4, 4, 'tip')
  })

  it('does not push any op when neither the canvas op nor a local object is found', async () => {
    // Sub-condition: prevObject ends up null → the if (prevObject) guard is FALSE.
    const wrapper = await mountView({ objects: [] })
    await wrapper.vm.handleObjectRemove({ x: 99, y: 99 })
    expect(wrapper.vm.canUndo).toBe(false)
  })
})
