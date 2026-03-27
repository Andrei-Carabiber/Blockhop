<script setup>
import {ref, onMounted, onUnmounted} from 'vue';
import {useRoute} from 'vue-router';
import LevelPlayer from '../components/LevelPlayer.vue';
import {EventBus} from '../components/levelPlayer/EventBus';
import {getLevelPlayable} from '../services/publishedLevelsApi';
import translateLevelToTiledJSON from "@/utils/levelTranslator.js";

const route = useRoute();
const level = ref(null);
const loading = ref(true);
const error = ref(null);

const onSceneReady = (scene) => {
  console.log('Scene ready:', scene.scene.key);
};

const onCoinCollected = (coinType) => {
  console.log('Coin collected:', coinType);
};

const onEnemyKilled = (enemyType) => {
  console.log('Enemy killed:', enemyType);
};

const onBoxDestroyed = (content) => {
  console.log('Box destroyed:', content);
  EventBus.emit('ClearConditionCompleted');
};

const onLevelCompleted = () => {
  console.log('Level completed!');
};

onMounted(async () => {
  EventBus.on('CoinCollected', onCoinCollected);
  EventBus.on('EnemyKilled', onEnemyKilled);
  EventBus.on('BoxDestroyed', onBoxDestroyed);
  EventBus.on('LevelCompleted', onLevelCompleted);

  const levelId = route.query.id;

  if (!levelId) {
    error.value = 'No level ID provided.';
    loading.value = false;
    return;
  }

  try {
    const rawLevel = await getLevelPlayable(levelId);
    // Translate the backend level right after fetching it
    level.value = translateLevelToTiledJSON(rawLevel);
    console.log('Translated Level data:', level.value);
  } catch (err) {
    error.value = 'Could not load level.';
    console.error('Fetch error:', err);
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="centered">
    <div v-if="loading">Loading level...</div>
    <div v-else-if="error">{{ error }}</div>
    <div v-else-if="level">
      <div>
        <LevelPlayer
            @current-active-scene="onSceneReady"
            :width="1536"
            :height="768"
            :mapData="level" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.centered {
  display: flex;
  justify-content: center;
}
</style>
