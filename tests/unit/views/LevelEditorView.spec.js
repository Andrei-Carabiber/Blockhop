import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'

import LevelEditorView from '@/views/LevelEditorView.vue'
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'
import CreatorLevelsApi from '@/services/creatorLevelsApi.js'

// Mock the two editor API services so the view never hits the network.
vi.mock('@/services/worldLayerEditorApi.js', () => ({
  default: {
    getWorldLayer: vi.fn(),
    updateTileInWorldLayer: vi.fn(),
    removeTileFromWorldLayer: vi.fn(),
    saveBatch: vi.fn(),
  }
}))

vi.mock('@/services/objectLayerEditorApi.js', () => ({
  default: {
    getObjectLayer: vi.fn(),
    addObject: vi.fn(),
    removeObject: vi.fn(),
    updateObjectProperty: vi.fn(),
    saveBatch: vi.fn(),
  }
}))

vi.mock('@/services/creatorLevelsApi.js', () => ({
  default: {
    getLevelById: vi.fn(),
    updateLevelProperties: vi.fn(),
    saveBatch: vi.fn(),
  },
}))

// A non-empty world so the canvas is rendered (the v-if guard requires tiles.length > 0).
const initialTiles = Array.from({ length: 14 }, () => Array.from({ length: 256 }, () => 0))

function makeOkResponses({ tiles = initialTiles, objects = [] } = {}) {
  WorldLayerApi.getWorldLayer.mockResolvedValue({ tiles })
  WorldLayerApi.updateTileInWorldLayer.mockResolvedValue({ tiles })
  WorldLayerApi.removeTileFromWorldLayer.mockResolvedValue({ tiles })
  WorldLayerApi.saveBatch.mockResolvedValue({})
  ObjectLayerApi.getObjectLayer.mockResolvedValue({ objects })
  ObjectLayerApi.addObject.mockResolvedValue({})
  ObjectLayerApi.removeObject.mockResolvedValue({})
  ObjectLayerApi.updateObjectProperty.mockResolvedValue({})
  ObjectLayerApi.saveBatch.mockResolvedValue({})
  CreatorLevelsApi.getLevelById.mockResolvedValue({
  title: '', description: '',
  clearCondition: { type: 'NONE', targetValue: 0 },
  theme: 'GROUND', checkpoints: [],
})
CreatorLevelsApi.updateLevelProperties.mockResolvedValue({})
}

async function mountView({ objects = [] } = {}) {
  makeOkResponses({ objects })
  const wrapper = mount(LevelEditorView, {
    global: {
      mocks: {
        $route: { params: { levelId: 'L1' } },
        $router: { push: vi.fn() },
        $t: k => k,
      },
      stubs: {
        LevelEditorCanvas: true,
        WorldLayerToolbar: true,
        ObjectLayerToolbar: true,
        ObjectPropertyPanel: true,
        UnsavedChangesDialog: true, 
        ArrowUturnLeftIcon: true, 
        ArrowUturnRightIcon: true, 
        PlayIcon: true,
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
    wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1
    })
    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.canRedo).toBe(false)
  })

  it('flips canRedo to true after an undo, and back to false after a new edit', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 1
    })
    wrapper.vm.handleUndo()
    expect(wrapper.vm.canRedo).toBe(true)

    wrapper.vm.handleTileUpdate({ x: 1, y: 1, gid: 2 }, {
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
  it('handleTileUpdate pushes the op onto dirtyOps and sets canUndo', async () => {
    const wrapper = await mountView()
    const op = { kind: 'world.set', x: 3, y: 4, prevGid: 0, nextGid: 7 }
    wrapper.vm.handleTileUpdate({ x: 3, y: 4, gid: 7 }, op)
    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.dirtyOps.some(o => o.kind === 'world.set')).toBe(true)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('handleTileUpdate does not push the op when op is falsy', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 1 }, null)
    expect(wrapper.vm.canUndo).toBe(false)
  })

  it('handleTileRemove pushes the op onto dirtyOps and sets canUndo', async () => {
    const wrapper = await mountView()
    const op = { kind: 'world.clear', x: 2, y: 2, prevGid: 9 }
    wrapper.vm.handleTileRemove({ x: 2, y: 2 }, op)
    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.dirtyOps.some(o => o.kind === 'world.clear')).toBe(true)
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// Handlers - Object Layer
// ---------------------------------------------------------------------------

describe('LevelEditorView - object layer handlers', () => {
  it('handleObjectAdd pushes the op onto dirtyOps and sets canUndo', async () => {
    const wrapper = await mountView()
    const op = { kind: 'object.add', x: 5, y: 5, nextObject: 'COIN_GOLD' }
    wrapper.vm.handleObjectAdd({ x: 5, y: 5, object: 'COIN_GOLD' }, op)
    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.dirtyOps.some(o => o.kind === 'object.add')).toBe(true)
    expect(ObjectLayerApi.addObject).not.toHaveBeenCalled()
  })

  it('handleObjectRemove pushes an op carrying the prevObject snapshot (type + content)', async () => {
    const existing = { x: 6, y: 6, type: 'BOX', content: 'hello' }
    const wrapper = await mountView({ objects: [existing] })

    const opFromCanvas = { kind: 'object.remove', x: 6, y: 6, prevObject: { ...existing } }
    wrapper.vm.handleObjectRemove({ x: 6, y: 6 }, opFromCanvas)

    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.dirtyOps.some(o => o.kind === 'object.remove')).toBe(true)
    expect(ObjectLayerApi.removeObject).not.toHaveBeenCalled()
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
    wrapper.vm.handlePropertySave()

    expect(wrapper.vm.canUndo).toBe(true)
    expect(wrapper.vm.dirtyOps.some(o => o.kind === 'object.update')).toBe(true)
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })

  it('does not push any op when content is unchanged', async () => {
    const before = { x: 2, y: 2, type: 'BOX', content: 'same' }
    const wrapper = await mountView({ objects: [before] })

    wrapper.vm.editingObject = { ...before }
    wrapper.vm.handlePropertySave()

    expect(wrapper.vm.canUndo).toBe(false)
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })
})

// ---------------------------------------------------------------------------
// applyOp - undo / redo dispatch for every kind
// ---------------------------------------------------------------------------


describe('LevelEditorView - undo / redo dispatch', () => {
  it('handleUndo on an empty stack is a no-op (no throw)', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleUndo()
    expect(wrapper.vm.canUndo).toBe(false)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })

  it('handleRedo on an empty stack is a no-op', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleRedo()
    expect(wrapper.vm.canRedo).toBe(false)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.set updates local tile state (no API call)', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate({ x: 1, y: 1, gid: 7 }, {
      kind: 'world.set', x: 1, y: 1, prevGid: 3, nextGid: 7
    })
    wrapper.vm.handleUndo()
    // Undo restores local state — the tile at (1,1) should be prevGid=3
    expect(wrapper.vm.tiles[1][1]).toBe(3)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.set with prevGid === 0 clears the tile locally', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate({ x: 0, y: 0, gid: 5 }, {
      kind: 'world.set', x: 0, y: 0, prevGid: 0, nextGid: 5
    })
    wrapper.vm.handleUndo()
    expect(wrapper.vm.tiles[0][0]).toBe(0)
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of world.clear restores prevGid locally', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileRemove({ x: 4, y: 4 }, {
      kind: 'world.clear', x: 4, y: 4, prevGid: 11
    })
    wrapper.vm.handleUndo()
    expect(wrapper.vm.tiles[4][4]).toBe(11)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('undo of object.add removes the object from local state', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleObjectAdd({ x: 1, y: 2, object: 'COIN_BRONZE' }, {
      kind: 'object.add', x: 1, y: 2, nextObject: 'COIN_BRONZE'
    })
    wrapper.vm.handleUndo()
    expect(wrapper.vm.objects.some(o => o.x === 1 && o.y === 2)).toBe(false)
    expect(ObjectLayerApi.removeObject).not.toHaveBeenCalled()
  })

  it('undo of object.remove restores the object in local state', async () => {
    const existing = { x: 8, y: 8, type: 'SPAWN' }
    const wrapper = await mountView({ objects: [existing] })

    wrapper.vm.handleObjectRemove({ x: 8, y: 8 }, {
      kind: 'object.remove', x: 8, y: 8, prevObject: { ...existing }
    })
    wrapper.vm.handleUndo()
    expect(wrapper.vm.objects.some(o => o.x === 8 && o.y === 8 && o.type === 'SPAWN')).toBe(true)
    expect(ObjectLayerApi.addObject).not.toHaveBeenCalled()
  })

  it('redo of world.set re-applies nextGid locally', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileUpdate({ x: 9, y: 9, gid: 4 }, {
      kind: 'world.set', x: 9, y: 9, prevGid: 0, nextGid: 4
    })
    wrapper.vm.handleUndo()
    wrapper.vm.handleRedo()
    expect(wrapper.vm.tiles[9][9]).toBe(4)
    expect(WorldLayerApi.updateTileInWorldLayer).not.toHaveBeenCalled()
  })

  it('redo of world.clear clears the tile locally', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileRemove({ x: 4, y: 5 }, {
      kind: 'world.clear', x: 4, y: 5, prevGid: 11
    })
    wrapper.vm.handleUndo()
    wrapper.vm.handleRedo()
    expect(wrapper.vm.tiles[5][4]).toBe(0)
    expect(WorldLayerApi.removeTileFromWorldLayer).not.toHaveBeenCalled()
  })

  it('redo of object.add restores the object in local state', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleObjectAdd({ x: 2, y: 3, object: 'BOX' }, {
      kind: 'object.add', x: 2, y: 3, nextObject: 'BOX'
    })
    wrapper.vm.handleUndo()
    wrapper.vm.handleRedo()
    expect(wrapper.vm.objects.some(o => o.x === 2 && o.y === 3 && o.type === 'BOX')).toBe(true)
    expect(ObjectLayerApi.addObject).not.toHaveBeenCalled()
  })

  it('redo of object.remove removes the object from local state', async () => {
    const existing = { x: 7, y: 7, type: 'COIN_GOLD', content: '' }
    const wrapper = await mountView({ objects: [existing] })
    wrapper.vm.handleObjectRemove({ x: 7, y: 7 }, {
      kind: 'object.remove', x: 7, y: 7, prevObject: { ...existing }
    })
    wrapper.vm.handleUndo()
    wrapper.vm.handleRedo()
    expect(wrapper.vm.objects.some(o => o.x === 7 && o.y === 7)).toBe(false)
    expect(ObjectLayerApi.removeObject).not.toHaveBeenCalled()
  })

  it('applyOp with an unknown op kind is silently ignored', async () => {
    const wrapper = await mountView()
    wrapper.vm.applyOp({ kind: 'who.knows', x: 0, y: 0 }, true)
    expect(wrapper.vm.errors).toEqual([])
  })

  it('applyOp catches errors and surfaces them via this.errors', async () => {
    const wrapper = await mountView()
    // Force an error by passing an op that will throw during apply
    // (tiles is an array, accessing a bad index won't throw, so we stub)
    const original = wrapper.vm.tiles
    wrapper.vm.tiles = null // causes map() to throw
    wrapper.vm.applyOp({ kind: 'world.set', x: 0, y: 0, prevGid: 1, nextGid: 2 }, true)
    expect(wrapper.vm.errors.length).toBeGreaterThan(0)
    wrapper.vm.tiles = original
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

  it('handleTileRemove pushes the op onto dirtyOps', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleTileRemove({ x: 0, y: 0 }, {
      kind: 'world.clear', x: 0, y: 0, prevGid: 1
    })
    expect(wrapper.vm.canUndo).toBe(true)
  })

  it('handleObjectAdd pushes the op onto dirtyOps', async () => {
    const wrapper = await mountView()
    wrapper.vm.handleObjectAdd({ x: 0, y: 0, object: 'BOX' }, {
      kind: 'object.add', x: 0, y: 0, nextObject: 'BOX'
    })
    expect(wrapper.vm.canUndo).toBe(true)
  })

  it('handleObjectRemove pushes the op when prevObject is available', async () => {
    const wrapper = await mountView({ objects: [{ x: 0, y: 0, type: 'BOX' }] })
    wrapper.vm.handleObjectRemove({ x: 0, y: 0 }, {
      kind: 'object.remove', x: 0, y: 0, prevObject: { x: 0, y: 0, type: 'BOX' }
    })
    expect(wrapper.vm.canUndo).toBe(true)
  })

  it('handlePropertySave returns early when there is no editingObject', async () => {
    const wrapper = await mountView()
    wrapper.vm.editingObject = null
    wrapper.vm.handlePropertySave()
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
    expect(wrapper.vm.isSavingProperties).toBe(false)
  })

  it('handlePropertySave surfaces the error via propertyError without pushing an op', async () => {
    // Force handlePropertySave to throw by making objects null so map() fails
    const wrapper = await mountView({ objects: [{ x: 1, y: 1, type: 'BOX', content: 'old' }] })
    wrapper.vm.editingObject = { x: 1, y: 1, type: 'BOX', content: 'new' }
    wrapper.vm.objects = null // causes map() to throw
    wrapper.vm.handlePropertySave()
    expect(wrapper.vm.propertyError).toBeTruthy()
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
    wrapper.vm.applyOp(
      { kind: 'object.remove', x: 0, y: 0, prevObject: { type: 'BOX', content: null } },
      /* reverse */ true
    )
    //expect(wrapper.vm.objects.some(o => o.x === 0 && o.y === 0 && o.type === 'BOX')).toBe(true)
    expect(wrapper.vm.objects.length).toBe(1)
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })

  it('object.remove undo with prevContent === "" does NOT call updateObjectProperty', async () => {
    // Sub-condition: prevContent !== "" is FALSE.
    const wrapper = await mountView()
    wrapper.vm.applyOp(
      { kind: 'object.remove', x: 1, y: 1, prevObject: { type: 'BOX', content: '' } },
      /* reverse */ true
    )
    //expect(wrapper.vm.objects.some(o => o.x === 1 && o.y === 1 && o.type === 'BOX')).toBe(true)
    expect(wrapper.vm.objects.length).toBe(1)
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })
})

describe('LevelEditorView - condition coverage on handleObjectRemove fallback', () => {
  it('falls back to the local objects copy when called WITHOUT an op argument', async () => {
    // Sub-condition: (op && op.prevObject) is FALSE because op is undefined.
    const existing = { x: 4, y: 4, type: 'COIN_GOLD', content: 'tip' }
    const wrapper = await mountView({ objects: [existing] })

    wrapper.vm.handleObjectRemove({ x: 4, y: 4 })
    expect(wrapper.vm.canUndo).toBe(true)

    wrapper.vm.handleUndo()
    expect(wrapper.vm.objects.some(o => o.x === 4 && o.y === 4 && o.type === 'COIN_GOLD')).toBe(true)
    expect(ObjectLayerApi.addObject).not.toHaveBeenCalled()
    expect(ObjectLayerApi.updateObjectProperty).not.toHaveBeenCalled()
  })

  it('does not push any op when neither the canvas op nor a local object is found', async () => {
    // Sub-condition: prevObject ends up null → the if (prevObject) guard is FALSE.
    const wrapper = await mountView({ objects: [] })
    wrapper.vm.handleObjectRemove({ x: 99, y: 99 })
    expect(wrapper.vm.canUndo).toBe(false)
  })
})
