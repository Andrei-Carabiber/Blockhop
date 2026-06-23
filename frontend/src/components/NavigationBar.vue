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
        <button type="button" class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1 cursor-pointer"
          @click="isSearchOpen = true">
          {{ $t('nav.search') }}
        </button>

        <RouterLink class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1" :to="{ name: 'studio' }">
          {{ $t('nav.studio') }}
        </RouterLink>

        <RouterLink class="glass-card text-sm/6 font-semibold rounded px-5 py-2 flex gap-1" :to="{ name: 'lists' }">
          {{ $t('nav.lists') }}
        </RouterLink>
      </div>

      <div class="relative" v-click-outside="() => showDropdown = false">
        <button @click="showDropdown = !showDropdown" class="cursor-pointer text-title rounded px-5 py-2 flex items-center gap-2 ease-in duration-200
                 hover:bg-green-100 dark:hover:bg-green-900/30">
          <UserCircleIcon class="size-6 text-green-700 dark:text-green-400" />
          <span class="hidden md:flex">{{ username }}</span>
        </button>

        <div v-show="showDropdown"
          class="absolute right-0 mt-2 w-30 md:w-48 bg-white dark:bg-black/30 rounded-lg shadow-md overflow-hidden z-1">

          <div class="px-3 pt-2 pb-1 text-xs text-gray-400 uppercase tracking-wider">{{ $t('nav.languages')}}</div>
          <div class="flex gap-1 px-2 pb-2 border-b border-gray-200 dark:border-white/10">
            <button @click="setLocale('en')"
              :class="locale === 'en' ? 'bg-green-100 text-green-700 dark:bg-green-900/40 dark:text-green-300' : 'text-gray-500'"
              class="flex-1 rounded-md py-1 text-sm font-medium transition">
              🇬🇧 EN
            </button>
            <button @click="setLocale('it')"
              :class="locale === 'it' ? 'bg-green-100 text-green-700 dark:bg-green-900/40 dark:text-green-300' : 'text-gray-500'"
              class="flex-1 rounded-md py-1 text-sm font-medium transition">
              🇮🇹 IT
            </button>
          </div>

          <div class="p-1">
            <button @click="logout"
              class="w-full text-left px-3 py-2 text-sm text-red-600 dark:text-red-400 hover:bg-gray-100 dark:hover:bg-white/10 rounded-md transition">
              {{ $t('nav.logout')}}
            </button>
          </div>

        </div>
      </div>
    </nav>

    <Transition name="overlay">
      <div v-if="isSearchOpen" class="dialog-overlay" @click.self="isSearchOpen = false">
        <div class="glass-div rounded-xl dialog" role="dialog" aria-modal="true" aria-labelledby="search-dialog-title">
          <div class="dialog-header">
            <h2 id="search-dialog-title" class="dialog-title">{{ $t('nav.search') }}</h2>
            <button type="button" class="btn-text !rounded-xl" @click="isSearchOpen = false">
              <XMarkIcon class="size-4" />
            </button>
          </div>

          <p v-if="hasInvalidRanges" class="form-error">
            {{ $t('home.invalidRanges') }}
          </p>
          <p v-else-if="randomError" class="form-error">
            {{ randomError }}
          </p>

          <LevelSearchForm v-model:criteria="criteria" :invalid-ranges="hasInvalidRanges" @search="search"
            @search-random="playRandom" @reset="resetSearch" />
        </div>
      </div>
    </Transition>
  </header>

  <RouterView />
</template>

<script>
import { RouterLink, RouterView } from 'vue-router'
import { UserCircleIcon, XMarkIcon } from '@heroicons/vue/24/solid'
import { useUsersStore } from '@/stores/users'
import { useSearchStore } from '@/stores/searchStore.js'
import LevelSearchForm from '@/components/search/LevelSearchForm.vue'
import { useI18n } from 'vue-i18n'

export default {
  name: 'NavigationBar',

  setup() {
    const { locale } = useI18n()
    return { locale }
  },

  components: {
    RouterLink,
    RouterView,
    XMarkIcon,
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
    
    setLocale(lang) {
      this.locale = lang
      localStorage.setItem('locale', lang)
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
@import "tailwindcss";

@tailwind base;
@tailwind components;
@tailwind utilities;

.dialog-overlay {
  @apply fixed inset-0 z-[1000] flex items-center justify-center bg-black/50;
}

.dialog {
  @apply w-full max-w-[480px] max-h-[90vh] overflow-y-auto p-6 animate-[dialog-appear_0.25s_ease-out_forwards];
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