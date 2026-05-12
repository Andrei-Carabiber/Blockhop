import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import LevelMetadataForm from '@/components/creator/LevelMetadataForm.vue'

function mountForm(props = {}) {
    return mount(LevelMetadataForm, {
        props: {
            title: 'T',
            description: 'D',
            clearCondition: { type: 'NONE', targetValue: 0 },
            theme: 'GROUND',
            checkpointCount: 0,
            ...props
        }
    })
}

describe('LevelMetadataForm - checkpoint indicator and clearCondition gate', () => {
    it('renders the N/3 indicator with the current checkpoint count', () => {
        const w = mountForm({ checkpointCount: 2 })
        expect(w.text()).toContain('2 / 3')
    })

    it('does not disable the clearCondition select when checkpointCount === 0', () => {
        const w = mountForm({ checkpointCount: 0 })
        const select = w.get('#clearConditionType')
        expect(select.attributes('disabled')).toBeUndefined()
        expect(w.text()).not.toContain('Disabled because the level has')
    })

    it('disables the clearCondition select and shows the hint when checkpointCount > 0', () => {
        const w = mountForm({ checkpointCount: 1 })
        const select = w.get('#clearConditionType')
        expect(select.attributes('disabled')).toBeDefined()
        expect(w.text()).toContain('Disabled because the level has')
    })
})
