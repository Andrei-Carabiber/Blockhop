<template>
  <div>
    <h1>My Profile</h1>

    <div v-if="loading">
      <p>Loading...</p>
    </div>

    <div v-else>
      
      <div v-if="isAuthenticated">
        <p><strong>Username:</strong> {{ user?.username }}</p>

        <button @click="logout">Logout</button>
      </div>

      <div v-else>
        <p>You are not logged in.</p>
        <button @click="login">Login</button>
      </div>
    </div>
  </div>
</template>

<script>

import { useUserStore } from "@/stores/users";
const store = useUserStore();

export default{
   name: "UserLoginView",

  data() {
   return {
      loading: true,
    };
  },

  computed: {
    user() {
      return store.user;
    },
    isAuthenticated() {
      return store.isAuthenticated;
    }
  },

   methods: {
    login() {
      window.location.href =
        "http://localhost:8080/oauth2/authorization/switch-edu-id";
    },

    async logout() {
      await store.logout()
    },

    async mounted() {
      await store.mountView();
      this.loading = false;
    }
  },


}
</script>
<style scoped></style>
