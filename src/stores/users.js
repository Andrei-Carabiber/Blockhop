import { defineStore } from 'pinia'
import * as authApi from '@/services/authApi'

export const useUserStore = defineStore('user', {
    state: () => ({
        user: null,
        isAuthenticated: false
    }),

    actions: {

       
    }
})