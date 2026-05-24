import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import UnsavedChangesDialog from '@/components/editor/UnsavedChangesDialog.vue'

function mountDialog(props = {}) {
    return mount(UnsavedChangesDialog, {
        props: {
            visible: false,
            ...props,
        },
        global: {
            mocks: {
                $t: key => key,
            },
        },
    })
}

function findButtonByText(w, text) {
    return w.findAll('button').find(button => button.text() === text)
}

describe('UnsavedChangesDialog', () => {
    it('is hidden by default', () => {
        const w = mountDialog()

        expect(w.find('[role="dialog"]').exists()).toBe(false)
    })

    it('is shown when visible is true', () => {
        const w = mountDialog({ visible: true })

        expect(w.get('[role="dialog"]').exists()).toBe(true)
        expect(w.text()).toContain('editor.unsavedChanges')
        expect(w.text()).toContain('editor.unsavedChangesMessage')
    })

    it('emits save when Save is clicked', async () => {
        const w = mountDialog({ visible: true })
        const saveButton = findButtonByText(w, 'editor.save')

        expect(saveButton).toBeDefined()
        await saveButton.trigger('click')

        expect(w.emitted('save')).toEqual([[]])
    })

    it('emits discard when Discard is clicked', async () => {
        const w = mountDialog({ visible: true })
        const discardButton = findButtonByText(w, 'editor.discard')

        expect(discardButton).toBeDefined()
        await discardButton.trigger('click')

        expect(w.emitted('discard')).toEqual([[]])
    })

    it('emits cancel when Cancel is clicked', async () => {
        const w = mountDialog({ visible: true })
        const cancelButton = findButtonByText(w, 'common.close')

        expect(cancelButton).toBeDefined()
        await cancelButton.trigger('click')

        expect(w.emitted('cancel')).toEqual([[]])
    })

    it('emits cancel when the backdrop is clicked', async () => {
        const w = mountDialog({ visible: true })

        await w.get('.dialog-overlay').trigger('click')

        expect(w.emitted('cancel')).toEqual([[]])
    })

    it('does not emit cancel when the dialog content is clicked', async () => {
        const w = mountDialog({ visible: true })

        await w.get('[role="dialog"]').trigger('click')

        expect(w.emitted('cancel')).toBeUndefined()
    })

    it('does not auto-close after Save is clicked', async () => {
        const w = mountDialog({ visible: true })
        const saveButton = findButtonByText(w, 'editor.save')

        await saveButton.trigger('click')

        expect(w.find('[role="dialog"]').exists()).toBe(true)
    })

    it('does not auto-close after Discard is clicked', async () => {
        const w = mountDialog({ visible: true })
        const discardButton = findButtonByText(w, 'editor.discard')

        await discardButton.trigger('click')

        expect(w.find('[role="dialog"]').exists()).toBe(true)
    })
})