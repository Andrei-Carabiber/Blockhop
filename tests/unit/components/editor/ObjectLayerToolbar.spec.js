import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'

function mountToolbar(props = {}) {
    return mount(ObjectLayerToolbar, {
        props: { selectedType: 'BOX', clearConditionType: 'NONE', checkpointCount: 0, ...props }
    })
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
