<script>
import LevelPlayer from '../components/LevelPlayer.vue';
import {EventBus} from '../components/levelPlayer/EventBus';
import {getLevelPlayable} from '../services/publishedLevelsApi';
import translateLevelToTiledJSON from "@/utils/levelTranslator.js";
import {completeAttempt, startAttempt} from "@/services/playSessionApi.js";

export default {
  components: {
    LevelPlayer
  },

  data() {
    return {
      level: null,
      loading: true,
      error: null,
      clearCondition: null,

      attemptId: null,
      coins: 0,
      snailsKilled: 0,
      slimesKilled: 0,
      boxesBroken: 0
    };
  },

  methods: {
    onSceneReady(scene) {
      console.log('Scene ready:', scene.scene.key);
    },

    onCoinCollected(coinType) {
      console.log('Coin collected:', coinType);
      this.coins++;
    },

    onEnemyKilled(enemyType) {
      console.log('Enemy killed:', enemyType);
      if (enemyType === "Enemy_Slime_Normal") {
        this.slimesKilled++;
      } else if (enemyType === "Enemy_Snail") {
        this.snailsKilled++;
      }
    },

    onBoxDestroyed(content) {
      console.log('Box destroyed:', content);
      this.boxesBroken++;
    },

    async onLevelCompleted() {
      console.log('Level completed!');
      if (this.attemptId) {
        await completeAttempt(
            this.$route.query.id,
            this.attemptId,
            true,
            this.coins,
            this.snailsKilled,
            this.slimesKilled,
            this.boxesBroken
        );
      }
    },

    async onDeath() {
      console.log("Player died");
      if (this.attemptId) {
        await completeAttempt(
            this.$route.query.id,
            this.attemptId,
            false,
            this.coins,
            this.snailsKilled,
            this.slimesKilled,
            this.boxesBroken
        );
      }
    },

    async onStart() {
      console.log("Level started");
      this.coins = 0;
      this.snailsKilled = 0;
      this.slimesKilled = 0;
      this.boxesBroken = 0;

      try {
        const attemptData = await startAttempt(this.$route.query.id);
        this.attemptId = attemptData.id;
        console.log("Saved Attempt ID:", this.attemptId);
      } catch (err) {
        console.error("Failed to start attempt tracking:", err);
      }
    }
  },

  async mounted() {
    EventBus.on('CoinCollected', this.onCoinCollected);
    EventBus.on('EnemyKilled', this.onEnemyKilled);
    EventBus.on('BoxDestroyed', this.onBoxDestroyed);
    EventBus.on('LevelCompleted', this.onLevelCompleted);
    EventBus.on('Death', this.onDeath);
    EventBus.on('LevelStarted', this.onStart);d

    const levelId = this.$route.query.id;

    if (!levelId) {
      this.error = 'No level ID provided.';
      this.loading = false;
      return;
    }

    try {
      const rawLevel = await getLevelPlayable(levelId);
      this.clearCondition = rawLevel.clearCondition.type;
      this.level = translateLevelToTiledJSON(rawLevel);
    } catch (err) {
      this.error = 'Could not load level.';
      console.error('Fetch error:', err);
    } finally {
      this.loading = false;
    }
  },

  unmounted() {
    EventBus.off('CoinCollected', this.onCoinCollected);
    EventBus.off('EnemyKilled', this.onEnemyKilled);
    EventBus.off('BoxDestroyed', this.onBoxDestroyed);
    EventBus.off('LevelCompleted', this.onLevelCompleted);
    EventBus.off('Death', this.onDeath);
    EventBus.off('LevelStarted', this.onStart);
  }
};
</script>

<template>
  <div class="centered">
    <div v-if="loading">Loading level...</div>
    <div v-else-if="error">{{ error }}</div>
    <div v-else-if="level">
      <div>
        <p>Clear Condition: {{clearCondition}} | Coins: {{ coins }}</p>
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
