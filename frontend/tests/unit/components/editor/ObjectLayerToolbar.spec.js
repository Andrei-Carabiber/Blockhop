import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'

function mountToolbar(props = {}) {
    return mount(ObjectLayerToolbar, {
        props: { selectedType: 'BOX', clearConditionType: 'NONE', checkpointCount: 0, hasUnsavedChanges: false, ...props, },
            global:{
                mocks: {
                    $t: key => key,
                },
            },
    })
}

function findButtonByText(w, text) {
    return w.findAll('button').find(button => button.text() === text)
}

function findObjectTile(w, objectType) {
    const label = `objectTypes.${w.vm.objectNameKey(objectType)}`
    return w.findAll('.btn-tile').find(tile => tile.text().includes(label))
}

describe('ObjectLayerToolbar - Checkpoint disabled logic', () => {
    it('the Checkpoint button is enabled by default (NONE clearCondition, 0 checkpoints)', () => {
        const w = mountToolbar()
        expect(w.vm.isCheckpointDisabled).toBe(false)
        expect(w.vm.isObjectDisabled('CHECKPOINT')).toBe(false)
        expect(w.vm.isObjectDisabled('BOX')).toBe(false)
    })

    it('disables the Checkpoint button when clearConditionType !== NONE', () => {
        const w = mountToolbar({ clearConditionType: 'COLLECT_COINS' })
        expect(w.vm.isCheckpointDisabled).toBe(true)
        expect(w.vm.isObjectDisabled('CHECKPOINT')).toBe(true)
        expect(w.vm.isObjectDisabled('BOX')).toBe(false)
    })

    it('disables the Checkpoint button when checkpointCount >= 3', () => {
        const w = mountToolbar({ checkpointCount: 3 })
        expect(w.vm.isCheckpointDisabled).toBe(true)
    })
})

describe('ObjectLayerToolbar - select', () => {
    it('emits update:selectedType for a regular object', () => {
        const w = mountToolbar()
        w.vm.select('BOX')
        expect(w.emitted('update:selectedType')).toEqual([['BOX']])
    })

    it('emits update:selectedType for CHECKPOINT when not disabled', () => {
        const w = mountToolbar()
        w.vm.select('CHECKPOINT')
        expect(w.emitted('update:selectedType')).toEqual([['CHECKPOINT']])
    })

    it('does not emit when CHECKPOINT is disabled', () => {
        const w = mountToolbar({ checkpointCount: 3 })
        w.vm.select('CHECKPOINT')
        expect(w.emitted('update:selectedType')).toBeUndefined()
    })
})

describe('ObjectLayerToolbar - save and discard actions', () => {
    it('disables Save and Discard when there are no unsaved changes', () => {
        const w = mountToolbar({ hasUnsavedChanges: false })
        const saveButton = findButtonByText(w, 'editor.save')
        const discardButton = findButtonByText(w, 'editor.discard')

        expect(saveButton).toBeDefined()
        expect(discardButton).toBeDefined()
        expect(saveButton.attributes('disabled')).toBeDefined()
        expect(discardButton.attributes('disabled')).toBeDefined()
    })

    it('enables Save and Discard when there are unsaved changes', () => {
        const w = mountToolbar({ hasUnsavedChanges: true })
        const saveButton = findButtonByText(w, 'editor.save')
        const discardButton = findButtonByText(w, 'editor.discard')

        expect(saveButton).toBeDefined()
        expect(discardButton).toBeDefined()
        expect(saveButton.attributes('disabled')).toBeUndefined()
        expect(discardButton.attributes('disabled')).toBeUndefined()
    })

    it('emits save when Save is clicked', async () => {
        const w = mountToolbar({ hasUnsavedChanges: true })
        const saveButton = findButtonByText(w, 'editor.save')

        expect(saveButton).toBeDefined()
        await saveButton.trigger('click')

        expect(w.emitted('save')).toEqual([[]])
    })

    it('emits discard when Discard is clicked', async () => {
        const w = mountToolbar({ hasUnsavedChanges: true })
        const discardButton = findButtonByText(w, 'editor.discard')

        expect(discardButton).toBeDefined()
        await discardButton.trigger('click')

        expect(w.emitted('discard')).toEqual([[]])
    })
})

describe('ObjectLayerToolbar - tool selection buttons', () => {
    it('emits update:selectedType when Edit is clicked', async () => {
        const w = mountToolbar()
        const editButton = findButtonByText(w, 'editor.edit')

        expect(editButton).toBeDefined()
        await editButton.trigger('click')

        expect(w.emitted('update:selectedType')).toEqual([['Edit']])
    })

    it('emits update:selectedType when Erase is clicked', async () => {
        const w = mountToolbar()
        const eraseButton = findButtonByText(w, 'editor.erase')

        expect(eraseButton).toBeDefined()
        await eraseButton.trigger('click')

        expect(w.emitted('update:selectedType')).toEqual([['Erase']])
    })

    it('marks the selected tool button as active', () => {
        const w = mountToolbar({ selectedType: 'Edit' })
        const editButton = findButtonByText(w, 'editor.edit')

        expect(editButton).toBeDefined()
        expect(editButton.classes()).toContain('active')
    })
})

describe('ObjectLayerToolbar - object tile selection', () => {
    it('emits update:selectedType for each enabled object tile', async () => {
        const w = mountToolbar()

        for (const objectType of w.vm.objectTypes) {
            const tile = findObjectTile(w, objectType)
            expect(tile).toBeDefined()

            await tile.trigger('click')
        }

        expect(w.emitted('update:selectedType')).toEqual(
            w.vm.objectTypes.map(objectType => [objectType])
        )
    })

    it('marks the selected object tile as active', () => {
        const w = mountToolbar({ selectedType: 'BOX' })
        const boxTile = findObjectTile(w, 'BOX')

        expect(boxTile).toBeDefined()
        expect(boxTile.classes()).toContain('active')
    })
})

describe('ObjectLayerToolbar - checkpoint disabled UI state', () => {
    it('adds the disabled class to Checkpoint when clearConditionType is not NONE', () => {
        const w = mountToolbar({ clearConditionType: 'COLLECT_COINS' })
        const checkpointTile = findObjectTile(w, 'CHECKPOINT')

        expect(checkpointTile).toBeDefined()
        expect(checkpointTile.classes()).toContain('disabled')
    })

    it('adds the disabled class to Checkpoint when three checkpoints already exist', () => {
        const w = mountToolbar({ checkpointCount: 3 })
        const checkpointTile = findObjectTile(w, 'CHECKPOINT')

        expect(checkpointTile).toBeDefined()
        expect(checkpointTile.classes()).toContain('disabled')
    })

    it('does not emit when the disabled Checkpoint tile is clicked', async () => {
        const w = mountToolbar({ checkpointCount: 3 })
        const checkpointTile = findObjectTile(w, 'CHECKPOINT')

        expect(checkpointTile).toBeDefined()
        await checkpointTile.trigger('click')

        expect(w.emitted('update:selectedType')).toBeUndefined()
    })
})