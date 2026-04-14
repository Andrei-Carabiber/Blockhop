<template>
  <header v-if="isAuthenticated">
    <nav class="mx-auto flex max-w-7xl items-center justify-between p-6 lg:px-8" aria-label="Navigation Bar">
      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/">
        <div class="flex items-center gap-3">
            <img class="h-8 w-auto" src="../assets/icon.png" alt="Blockhop Logo" />
            <span class="self-center text-xl text-heading font-semibold whitespace-nowrap hidden sm:flex">Blockhop</span>
        </div>
      </RouterLink>
      <RouterLink class="text-sm/6 font-semibold text-gray-900 bg-gray-100 rounded px-5 py-2 flex gap-1 hover:bg-gray-200 ease-in duration-200" to="/dashboard">Dashboard</RouterLink>

      <RouterLink class="text-sm/6 font-semibold text-gray-900" to="/">
         <button class="text-title rounded px-5 py-2 flex gap-1 hover:bg-sky-100 ease-in duration-200 flex items-center gap-2" @click="logout">
        <UserCircleIcon class="size-6 text-blue-500" />
        <span class="hidden md:flex">{{ username }}</span>
      </button>
      </RouterLink>


    </nav>
  </header>
  <RouterView />
</template>

<script>
import { RouterLink, RouterView } from 'vue-router'
import { UserCircleIcon } from '@heroicons/vue/24/solid'
import { useUsersStore } from '@/stores/users'

export default {
  name: 'NavigationBar',
  components: {
    RouterLink,
    RouterView,
    UserCircleIcon,
  },
  computed: {
    store() {
      return useUsersStore()
    },
    isAuthenticated() {
      return this.store.isAuthenticated
    },
    username() {
      return this.store.user?.username
    },
  },
  methods: {
    async logout() {
      await this.store.logout()
      this.$router.push('/')
      window.location.reload()
    },
  },
}
</script>
