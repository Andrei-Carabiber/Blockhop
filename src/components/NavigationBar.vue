<template>
  <header v-if="isAuthenticated">
    <nav class="mx-auto flex max-w-7xl items-center justify-between p-6 lg:px-8" aria-label="Navigation Bar">
      <RouterLink class="text-sm/6 nav-title font-semibold text-gray-900" to="/">
        <div class="flex items-center gap-3">
          <img class="h-8 w-auto" src="../assets/icon.png" alt="Blockhop Logo" />
          <span class="self-center text-xl font-semibold whitespace-nowrap hidden sm:flex">Blockhop</span>
        </div>
      </RouterLink>

      <div class="flex items-center gap-3">
        <button
            type="button"
            class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1 cursor-pointer"
            @click="isSearchOpen = true"
        >
          {{ $t('nav.search') }}
        </button>

        <RouterLink class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1" :to="{ name: 'studio' }">
          {{ $t('nav.studio') }}
        </RouterLink>

        <RouterLink class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1" :to="{ name: 'lists' }">
          {{ $t('nav.lists') }}
        </RouterLink>
      </div>

      <div class="relative">
        <button
            class="cursor-pointer text-title rounded px-5 py-2 flex items-center gap-2 ease-in duration-200
                 hover:bg-green-100 dark:hover:bg-green-900/30"
            @mousedown="showDropdown = !showDropdown"
        >
          <UserCircleIcon class="size-6 text-green-700 dark:text-green-400" />
          <span class="hidden md:flex">{{ username }}</span>
        </button>

        <div v-show="showDropdown" class="absolute right-0 mt-2 w-30 md:w-48 bg-white dark:bg-black/30 rounded-lg">
          <button
              class="w-full cursor-pointer text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-green-900/30 rounded-lg ease-in duration-200"
              @mouseleave="showDropdown = showDropdown ? false : true"
              @click="logout"
          >
            {{ $t('common.logout') }}
          </button>
        </div>
      </div>
    </nav>

    <Transition name="overlay">
      <div v-if="isSearchOpen" class="dialog-overlay" @click.self="isSearchOpen = false">
        <div
            class="!bg-gray-100/50 glass-div rounded-xl dialog"
            role="dialog"
            aria-modal="true"
            aria-labelledby="search-dialog-title"
        >
          <div class="dialog-header">
            <h2 id="search-dialog-title" class="dialog-title">{{ $t('nav.search') }}</h2>
            <button
                type="button"
                class="btn-text !rounded-2xl"
                @click="isSearchOpen = false"
            >
              {{ $t('common.close') }}
            </button>
          </div>

          <p v-if="hasInvalidRanges" class="form-error">
            {{ $t('home.invalidRanges') }}
          </p>
          <p v-else-if="randomError" class="form-error">
            {{ randomError }}
          </p>

          <LevelSearchForm
              v-model:criteria="criteria"
              :invalid-ranges="hasInvalidRanges"
              @search="search"
              @search-random="playRandom"
              @reset="resetSearch"
          />
        </div>
      </div>
    </Transition>
  </header>

  <RouterView />
</template>

<script>
import { RouterLink, RouterView } from 'vue-router'
import { UserCircleIcon } from '@heroicons/vue/24/solid'
import { useUsersStore } from '@/stores/users'
import { useSearchStore } from '@/stores/searchStore.js'
import LevelSearchForm from '@/components/search/LevelSearchForm.vue'

export default {
  name: 'NavigationBar',

  components: {
    RouterLink,
    RouterView,
    UserCircleIcon,
    LevelSearchForm,
  },

  data() {
    return {
      showDropdown: false,
      isSearchOpen: false,
      randomError: '',
    }
  },

  computed: {
    store() {
      return useUsersStore()
    },

    searchStore() {
      return useSearchStore()
    },

    isAuthenticated() {
      return this.store.isAuthenticated
    },

    username() {
      return this.store.user?.username
    },

    criteria: {
      get() {
        return this.searchStore.criteria
      },
      set(criteria) {
        this.searchStore.setCriteria(criteria)
      },
    },

    hasInvalidRanges() {
      return (
          this.isInvertedRange(this.criteria.minClearRate, this.criteria.maxClearRate) ||
          this.isInvertedRange(this.criteria.minAttempts, this.criteria.maxAttempts)
      )
    },
  },

  methods: {
    isInvertedRange(min, max) {
      return min !== undefined && max !== undefined && Number(min) > Number(max)
    },

    cleanCriteria(criteria) {
      return Object.fromEntries(
          Object.entries(criteria).filter(([, value]) => (
              value !== undefined &&
              value !== null &&
              value !== ''
          ))
      )
    },

    search() {
      this.randomError = ''

      if (this.hasInvalidRanges) {
        return
      }

      this.isSearchOpen = false
      this.$router.push({
        name: 'search',
        query: this.cleanCriteria(this.criteria),
      })
    },

    async playRandom() {
      this.randomError = ''

      if (this.hasInvalidRanges) {
        return
      }

      const level = await this.searchStore.randomMatch()
      const levelId = level?.id

      if (levelId) {
        this.isSearchOpen = false
        this.$router.push({
          name: 'play',
          params: { id: levelId },
        })
        return
      }

      this.randomError = this.searchStore.error || this.$t('home.noMatchingLevel')
    },

    resetSearch() {
      this.randomError = ''
      this.searchStore.resetCriteria()
    },

    async logout() {
      this.showDropdown = false
      await this.store.logout()
      this.$router.push('/')
      window.location.reload()
    },
  },
}
</script>

<style scoped>
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  padding: 1.5rem;
  max-width: 480px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  animation: dialog-appear 0.25s ease-out forwards;
}

@keyframes dialog-appear {
  from {
    transform: scale(1.15);
    filter: blur(8px);
    opacity: 0;
  }

  to {
    transform: scale(1);
    filter: blur(0px);
    opacity: 1;
  }
}

.overlay-enter-active {
  transition: opacity 0.2s ease;
}

.overlay-enter-from {
  opacity: 0;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.dialog-title {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
}

.form-error {
  color: #a00;
  margin-bottom: 1rem;
  font-size: 0.9rem;
}
</style>