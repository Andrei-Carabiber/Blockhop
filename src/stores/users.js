import { defineStore } from 'pinia'
import * as authApi from '@/services/authApi'

export const useUsersStore = defineStore('users', {
    state: () => ({
        user: null,
        isAuthenticated: false,
        error: null
    }),

    actions: {
         async fetchUser() {
            this.error = null;
            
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
                this.error = "Failed to fetch user.";
                this.resetState();
            } 
        },


         async fetchProfile() {
            this.error = null;
            if (!this.isAuthenticated) return;

            try {
                const profile = await authApi.getMyProfile();
                this.profile = profile;
            } catch (e) {
                console.error("fetchProfile error:", e);
                this.error = "Failed to fetch the profile.";
            }
        },

          async logout() {
            this.error = null;
            try {
                this.resetState();
                await authApi.logout();
            } catch (e) {
                console.error("logout error:", e);
                this.error = "Failed to logout.";
                console.log(this.error);
            }
            
        },


        async initAuth() {
            this.error = null;
            await this.fetchUser();

            //to add when profile is implemented
            // if (this.isAuthenticated) {
            //     await this.fetchProfile();
            // }
        },


         resetState() {
            this.user = null;
            this.isAuthenticated = false;
        }

       
    }
})