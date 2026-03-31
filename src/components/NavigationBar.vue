<script setup>
import { RouterLink, RouterView } from 'vue-router'
import { UserCircleIcon } from '@heroicons/vue/24/solid'
import { useUsersStore } from "@/stores/users";
import router from '@/router';

const store = useUsersStore();

async function logout() {

  await store.logout(); 
  router.push("/");
  window.location.reload();
}

</script>

<template>
  <header v-if="store.isAuthenticated">
    <nav class="mx-auto flex max-w-7xl items-center justify-between p-6 lg:px-8" aria-label="Navigation Bar">
      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/">
        <div class="flex items-center gap-3">
            <img class="h-8 w-auto" src="../assets/icon.png" alt="Blockhop Logo" />
            <span class="self-center text-xl text-heading font-semibold whitespace-nowrap">Blockhop</span>
        </div>
      </RouterLink>
      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/dashboard">Dashboard</RouterLink>
      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/editor">Editor</RouterLink>

      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/">
         <button class="flex items-center gap-2" @click="logout">
        <UserCircleIcon class="size-6 text-blue-500" />
        <span>Hello, {{ store.user?.username }}</span>
      </button>
      </RouterLink>
     
     
    </nav>
  </header>
  <RouterView />
</template>

<script>
export default {
    name: "NavigationBar",
}
</script>