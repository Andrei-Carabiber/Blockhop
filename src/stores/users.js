import { defineStore } from 'pinia'
import * as authApi from '@/services/authApi'

export const useUserStore = defineStore('user', {
    state: () => ({
        user: null,
        isAuthenticated: false,
        loading: false
    }),

    actions: {
         async fetchUser() {
            this.loading = true;

            try {
                const user = await authApi.getAuthenticatedUser();

                if (user) {
                    this.user = user;
                    this.isAuthenticated = true;
                } else {
                    this.resetAuthState();
                }

            } catch (e) {
                console.error("fetchUser error:", e);
                this.resetAuthState();
            } finally {
                this.loading = false;
            }
        },


         async fetchProfile() {
            if (!this.isAuthenticated) return;

            try {
                const profile = await authApi.getMyProfile();
                this.profile = profile;
            } catch (e) {
                console.error("fetchProfile error:", e);
            }
        },


         resetAuthState() {
            this.user = null;
            this.profile = null;
            this.isAuthenticated = false;
        }

       
    }
})