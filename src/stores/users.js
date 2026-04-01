import { defineStore } from 'pinia'
import * as authApi from '@/services/authApi'

export const useUsersStore = defineStore('users', {
    state: () => ({
        user: null,
        isAuthenticated: false,
       
    }),

    actions: {
         async fetchUser() {
            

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
        },


         resetState() {
            this.user = null;
            this.isAuthenticated = false;
        
        }

       
    }
})