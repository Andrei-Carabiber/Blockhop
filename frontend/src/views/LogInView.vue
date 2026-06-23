<template>
  <div class="home-container flex align-center justify-center justify-center w-screen">
    <div class="glass-div blockhop-container flex items-center gap-3 w-3/5 h-screen px-5">
      <img class="w-10 md:w-30" src="../assets/icon.png" alt="Blockhop Logo">
      <h2 class="text-2xl font-black md:text-4xl">{{ $t('login.title') }}</h2>
    </div>
    <div class="login-container flex justify-center items-center align-items-center w-3/5 h-screen content-center">
      <h2 v-if="usersStore.error"> {{ usersStore.error }}</h2>
      <button v-else
        class="glass-card text-title rounded px-5 py-2 flex gap-1"
        @click="login">
        <h3 class="font-medium">{{ $t('login.loginButton') }}</h3>
      </button>
    </div>
  </div>
</template>

<script>
import { useUsersStore } from '@/stores/users';

export default {
  name: "UserLoginView",

  setup() {
    return {
      usersStore: useUsersStore()
    }
  },

  methods: {
    login() {
      const apiBase = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";
      window.location.href = `${apiBase}/oauth2/authorization/switch-edu-id`;
    },
  },

  async mounted() {
    console.log("LoginView mounted");
  }
}
</script>
<style>
body, #app {
  margin: 0px;
  padding: 0px;
}
</style>