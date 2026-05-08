<template>

</template>


<script>
</script>



<!-- <script setup>
import { ref, onMounted, computed } from 'vue'
import PublishedLevelCard from '@/components/levels/PublishedLevelCard.vue'
import * as userApi from '@/services/userApi'

const favorites = ref([])
const isLoading = ref(true)
const errorMessage = ref(null)

const isEmpty = computed(() => !isLoading.value && favorites.value.length === 0)

async function loadFavorites() {
  isLoading.value = true
  errorMessage.value = null
  try {
    favorites.value = await userApi.getFavorites()
  } catch (e) {
    console.error('loadFavorites error:', e)
    errorMessage.value = 'Failed to load your favorites.'
  } finally {
    isLoading.value = false
  }
}

function handleFavoriteRemoved(levelId) {
  favorites.value = favorites.value.filter(level => level.id !== levelId)
}

onMounted(loadFavorites)
</script>

<template>
  <main class="favorites-view">
    <header class="favorites-header">
      <h1>My favorites</h1>
    </header>

    <p v-if="isLoading" class="state-message">Loading...</p>

    <p v-else-if="errorMessage" class="state-message error">
      {{ errorMessage }}
    </p>

    <p v-else-if="isEmpty" class="state-message">
      You haven't favorited any level yet.
    </p>

    <ul v-else class="level-grid">
      <li v-for="level in favorites" :key="level.id">
        <PublishedLevelCard
            :level="level"
            @favorite-removed="handleFavoriteRemoved"
        />
      </li>
    </ul>
  </main>
</template>

<style scoped>
.favorites-view {
  padding: 1.5rem;
  max-width: 1200px;
  margin: 0 auto;
}

.favorites-header {
  margin-bottom: 1.5rem;
}

.favorites-header h1 {
  font-size: 1.75rem;
  margin: 0;
}

.state-message {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.state-message.error {
  color: #c00;
}

.level-grid {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}
</style> -->