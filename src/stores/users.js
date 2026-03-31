import { defineStore } from 'pinia'
import * as authApi from '@/services/authApi'

export const useUsersStore = defineStore('users', {
    state: () => ({
        user: null,
        isAuthenticated: false,
        //loading: true
    }),

    actions: {
         async fetchUser() {
            this.loading = true;

            try {
                const user = await authApi.getAuthenticatedUser();
                console.log("user result:", user);

                if (user) {
                    this.user = user;
                    this.isAuthenticated = true;
                } else {
                    this.resetState();
                }

            } catch (e) {
                console.error("fetchUser error:", e);
                this.resetState();
            } finally {
                //this.loading = false;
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

          async logout() {
            try {
                this.resetState();
                await authApi.logout();
            } catch (e) {
                console.error("logout error:", e);
            }
            
        },


        async initAuth() {
            await this.fetchUser();

            //to add when profile is implemented
            // if (this.isAuthenticated) {
            //     await this.fetchProfile();
            // }
        },


         resetState() {
            this.user = null;
            this.isAuthenticated = false;
            //this.loading = false; 
        }

       
    }
})