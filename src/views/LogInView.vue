<template>
  <div class="login-container">
    <h1>Login
    </h1>
    <h2 v-if="usersStore.error"> {{ usersStore.error }}</h2>
    <button v-else class="login-button" @click="login">Login</button>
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
      window.location.href =
        "http://localhost:8080/oauth2/authorization/switch-edu-id";
    },

  },

  async mounted() {
    console.log("LoginView mounted");
  }


}
</script>
<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

}

.login-button {
  background-color: #c05d2c;
}
</style>
