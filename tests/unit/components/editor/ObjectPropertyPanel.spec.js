import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ObjectPropertyPanel from '@/components/editor/ObjectPropertyPanel.vue'

function mountPanel(props = {}) {
    return mount(ObjectPropertyPanel, {
        props: {
            visible: true,
            tileX: 1,
            tileY: 2,
            objectType: 'BOX',
            content: 'NONE',
            saving: false,
            errorMessage: '',
            ...props,
        },
        global: {
            mocks: {
                $t: key => key,
            },
        },
    })
}

describe('ObjectPropertyPanel', () => {
    it('renders nothing when it is not visible', () => {
        const w = mountPanel({ visible: false })

        expect(w.find('aside').exists()).toBe(false)
    })

    it('renders the selected object coordinates and type', () => {
        const w = mountPanel({ tileX: 4, tileY: 7, objectType: 'BOX' })

        expect(w.text()).toContain('objectPropertyPanel.title')
        expect(w.text()).toContain('(4, 7)')
        expect(w.text()).toContain('BOX')
    })

    it('renders an error message when provided', () => {
        const w = mountPanel({ errorMessage: 'Could not save object' })
        const error = w.get('[role="alert"]')

        expect(error.text()).toContain('Could not save object')
    })

    it('renders the BOX content select with all supported options', () => {
        const w = mountPanel({ objectType: 'BOX', content: 'COIN_BRONZE' })
        const options = w.findAll('option')

        expect(w.get('select').element.value).toBe('COIN_BRONZE')
        expect(options.map(option => option.attributes('value'))).toEqual([
            'NONE',
            'COIN_BRONZE',
            'COIN_SILVER',
            'COIN_GOLD',
        ])
    })

    it('emits update:content when the BOX content changes', async () => {
        const w = mountPanel({ objectType: 'BOX', content: 'NONE' })

        await w.get('select').setValue('COIN_GOLD')

        expect(w.emitted('update:content')).toEqual([['COIN_GOLD']])
    })

    it('emits save when Save is clicked', async () => {
        const w = mountPanel()
        const saveButton = w.findAll('button').find(button => button.text() === 'objectPropertyPanel.save')

        expect(saveButton).toBeDefined()

        await saveButton.trigger('click')

        expect(w.emitted('save')).toEqual([[]])
    })

    it('emits close when Close is clicked', async () => {
        const w = mountPanel()
        const closeButton = w.findAll('button').find(button => button.text() === 'common.close')

        expect(closeButton).toBeDefined()

        await closeButton.trigger('click')

        expect(w.emitted('close')).toEqual([[]])
    })

    it('disables editable controls while saving', () => {
        const w = mountPanel({ saving: true })
        const select = w.get('select')
        const saveButton = w.findAll('button').find(button => button.text() === 'objectPropertyPanel.saving')

        expect(select.attributes('disabled')).toBeDefined()
        expect(saveButton).toBeDefined()
        expect(saveButton.attributes('disabled')).toBeDefined()
    })

    it('shows a no editable properties message for non-BOX object types', () => {
        const w = mountPanel({ objectType: 'ENEMY_SNAIL' })

        expect(w.find('select').exists()).toBe(false)
        expect(w.text()).toContain('objectPropertyPanel.noEditableProperties')
    })
})