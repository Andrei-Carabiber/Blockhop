<script setup>
import {ref, onMounted} from 'vue';
import {useRoute} from 'vue-router';
import LevelPlayer from '../components/LevelPlayer.vue';
import {EventBus} from '../components/levelPlayer/EventBus';
import {getLevelPlayable} from '../services/publishedLevelsApi';
import translateLevelToTiledJSON from "@/utils/levelTranslator.js";
import {completeAttempt, startAttempt} from "@/services/playSessionApi.js";

const route = useRoute();
const level = ref(null);
const loading = ref(true);
const error = ref(null);
const clearCondition = ref(null);

let attemptId = null;
let coins;
let snailsKilled;
let slimesKilled;
let boxesBroken;

const onSceneReady = (scene) => {
  console.log('Scene ready:', scene.scene.key);
};

const onCoinCollected = (coinType) => {
  console.log('Coin collected:', coinType);
  coins++;
};

const onEnemyKilled = (enemyType) => {
  console.log('Enemy killed:', enemyType);
  if (enemyType === "Enemy_Slime_Normal") {
    slimesKilled++;
  } else if (enemyType === "Enemy_Snail") {
    snailsKilled++;
  }
};

const onBoxDestroyed = (content) => {
  console.log('Box destroyed:', content);
  boxesBroken++;
};

const onLevelCompleted = async () => {
  console.log('Level completed!');
  if (attemptId) {
    await completeAttempt(route.query.id, attemptId, true, coins, snailsKilled, slimesKilled, boxesBroken);
  }
};

const onDeath = async () => {
  console.log("Player died");
  if (attemptId) {
    await completeAttempt(route.query.id, attemptId, false, coins, snailsKilled, slimesKilled, boxesBroken);
  }
};

const onStart = async () => {
  console.log("Level started");
  coins = 0;
  snailsKilled = 0;
  slimesKilled = 0;
  boxesBroken = 0;
  try {
    const attemptData = await startAttempt(route.query.id);
    attemptId = attemptData.id;
    console.log("Saved Attempt ID:", attemptId);
  } catch (err) {
    console.error("Failed to start attempt tracking:", err);
  }
};

onMounted(async () => {
  EventBus.on('CoinCollected', onCoinCollected);
  EventBus.on('EnemyKilled', onEnemyKilled);
  EventBus.on('BoxDestroyed', onBoxDestroyed);
  EventBus.on('LevelCompleted', onLevelCompleted);
  EventBus.on('Death', onDeath);
  EventBus.on('LevelStarted', onStart);


  const levelId = route.query.id;

  if (!levelId) {
    error.value = 'No level ID provided.';
    loading.value = false;
    return;
  }

  try {
    const rawLevel = await getLevelPlayable(levelId);
    clearCondition.value = rawLevel.clearCondition.type;
    level.value = translateLevelToTiledJSON(rawLevel);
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
        <p>Clear Condition: {{clearCondition}}</p>
        <LevelPlayer
            @current-active-scene="onSceneReady"
            :width="1536"
            :height="768"
            :mapData="level"/>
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
