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
let clearConditionTarget = 0;
let clearConditionMet = false;

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;

const width = window.innerWidth * gameScaleWidth;
const height = window.innerHeight * gameScaleHeight;

let attemptId = null;
const coins = ref(0);
let snailsKilled;
let slimesKilled;
let boxesBroken;

const onSceneReady = (scene) => {
  console.log('Scene ready:', scene.scene.key);
};

const COIN_VALUES = { 'Item_Coin_Bronze': 5, 'Item_Coin_Silver': 25, 'Item_Coin_Gold': 100 };

const checkClearCondition = () => {
  if (clearConditionMet) return;
  const type = clearCondition.value;
  let met = false;
  if (type === 'NONE')                met = true;
  else if (type === 'COLLECT_COINS')  met = coins.value >= clearConditionTarget;
  else if (type === 'KILL_SNAILS')    met = snailsKilled >= clearConditionTarget;
  else if (type === 'KILL_SLIMES')    met = slimesKilled >= clearConditionTarget;
  else if (type === 'KILL_ENEMIES')   met = (snailsKilled + slimesKilled) >= clearConditionTarget;
  else if (type === 'BREAK_BOXES')    met = boxesBroken >= clearConditionTarget;
  if (met) {
    clearConditionMet = true;
    EventBus.emit('ClearConditionCompleted');
  }
};

const onCoinCollected = (coinType) => {
  console.log('Coin collected:', coinType);
  coins.value += COIN_VALUES[coinType] ?? 1;
  checkClearCondition();
};

const onEnemyKilled = (enemyType) => {
  console.log('Enemy killed:', enemyType);
  if (enemyType === "Enemy_Slime_Normal") {
    slimesKilled++;
  } else if (enemyType === "Enemy_Snail") {
    snailsKilled++;
  }
  checkClearCondition();
};

const onBoxDestroyed = (content) => {
  console.log('Box destroyed:', content);
  boxesBroken++;
  checkClearCondition();
};

const onLevelCompleted = async () => {
  console.log('Level completed!');
  if (attemptId) {
    await completeAttempt(route.params.id, attemptId, true, coins.value, snailsKilled, slimesKilled, boxesBroken);
  }
};

const onDeath = async () => {
  console.log("Player died");
  if (attemptId) {
    await completeAttempt(route.params.id, attemptId, false, coins.value, snailsKilled, slimesKilled, boxesBroken);
  }
};

const onStart = async () => {
  console.log("Level started");
  coins.value = 0;
  snailsKilled = 0;
  slimesKilled = 0;
  boxesBroken = 0;
  clearConditionMet = false;
  checkClearCondition(); // handles NONE immediately
  try {
    const attemptData = await startAttempt(route.params.id);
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


  const levelId = route.params.id;

  if (!levelId) {
    error.value = 'No level ID provided.';
    loading.value = false;
    return;
  }

  try {
    const rawLevel = await getLevelPlayable(levelId);
    clearCondition.value = rawLevel.clearCondition.type;
    clearConditionTarget = rawLevel.clearCondition.targetValue;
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
        <p class="text-center">Clear Condition: {{clearCondition}} | Coins: {{ coins }}</p>
        <LevelPlayer
            @current-active-scene="onSceneReady"
            :width=width
            :height=height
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
