<script>
import LevelPlayer from '../components/LevelPlayer.vue';
import {EventBus} from '../components/levelPlayer/EventBus';
import {getLevelPlayable} from '../services/publishedLevelsApi';
import translateLevelToTiledJSON from "@/utils/levelTranslator.js";
import {completeAttempt, startAttempt} from "@/services/playSessionApi.js";

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;

const width = window.innerWidth * gameScaleWidth;
const height = window.innerHeight * gameScaleHeight;

const COIN_VALUES = { 'Item_Coin_Bronze': 5, 'Item_Coin_Silver': 25, 'Item_Coin_Gold': 100 };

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
      clearConditionTarget: 0,
      clearConditionMet: null,

      attemptId: null,
      coins: 0,
      snailsKilled: 0,
      slimesKilled: 0,
      boxesBroken: 0,
      startedFromCheckpoint: false,
      
      width: window.innerWidth * gameScaleWidth,
      height: window.innerHeight * gameScaleHeight
    };
  },

  computed: {
    fromEditorLevelId() {
      return this.$route.query.fromEditor || null;
    }
  },

  methods: {
    onSceneReady(scene) {
      console.log('Scene ready:', scene.scene.key);
    },

    onCoinCollected(coinType) {
      console.log('Coin collected:', coinType);
      this.coins += COIN_VALUES[coinType] ?? 1;
      this.checkClearCondition();
    },

    onEnemyKilled(enemyType) {
      console.log('Enemy killed:', enemyType);
      if (enemyType === "Enemy_Slime_Normal") {
        this.slimesKilled++;
      } else if (enemyType === "Enemy_Snail") {
        this.snailsKilled++;
      }
      this.checkClearCondition();
    },

    onBoxDestroyed(content) {
      console.log('Box destroyed:', content);
      this.boxesBroken++;
      this.checkClearCondition();
    },

    async onLevelCompleted() {
      console.log('Level completed!');
      if (this.attemptId) {
        await completeAttempt(
            this.$route.params.id,
            this.attemptId,
            true,
            this.coins,
            this.snailsKilled,
            this.slimesKilled,
            this.boxesBroken,
            this.startedFromCheckpoint,
        );
      }
    },

    async onDeath() {
      console.log("Player died");
      if (this.attemptId) {
        await completeAttempt(
            this.$route.params.id,
            this.attemptId,
            false,
            this.coins,
            this.snailsKilled,
            this.slimesKilled,
            this.boxesBroken,
            this.startedFromCheckpoint,
        );
      }
    },

    async onStart(payload) {
      console.log("Level started", payload);
      this.coins = 0;
      this.snailsKilled = 0;
      this.slimesKilled = 0;
      this.boxesBroken = 0;
      this.clearConditionMet = false;
      this.startedFromCheckpoint = !!payload?.startedFromCheckpoint;

      try {
        const attemptData = await startAttempt(this.$route.params.id, this.startedFromCheckpoint);
        this.attemptId = attemptData.id;
        console.log("Saved Attempt ID:", this.attemptId);
      } catch (err) {
        console.error("Failed to start attempt tracking:", err);
      }

      this.checkClearCondition();
    },

    async checkClearCondition() {
        if (this.clearConditionMet) return;
        
        const type = this.clearCondition;
        let met = false;
        if (type === 'NONE')                met = true;
        else if (type === 'COLLECT_COINS')  met = this.coins >= this.clearConditionTarget;
        else if (type === 'KILL_SNAILS')    met = this.snailsKilled >= this.clearConditionTarget;
        else if (type === 'KILL_SLIMES')    met = this.slimesKilled >= this.clearConditionTarget;
        else if (type === 'KILL_ENEMIES')   met = (this.snailsKilled + this.slimesKilled) >= this.clearConditionTarget;
        else if (type === 'BREAK_BOXES')    met = this.boxesBroken >= this.clearConditionTarget;
        if (met) {
          this.clearConditionMet = true;
          EventBus.emit('ClearConditionCompleted');
        }
      },


    clearConditionCurrentStatus() {
      const type = this.clearCondition;

      if (type === 'NONE') return "No clear condition.";
      else if (type === 'COLLECT_COINS') return `Coins: ${this.coins} / ${this.clearConditionTarget}`;
      else if (type === 'KILL_SNAILS') return `Snails killed: ${this.snailsKilled} / ${this.clearConditionTarget}`;
      else if (type === 'KILL_SLIMES') return `Slimes killed: ${this.slimesKilled} / ${this.clearConditionTarget}`;
      else if (type === 'KILL_ENEMIES') return `Enemies killed: ${this.snailsKilled + this.slimesKilled} / ${this.clearConditionTarget}`;
      else if (type === 'BREAK_BOXES') return `Boxes broken: ${this.boxesBroken} / ${this.clearConditionTarget}`;
    }
  },

  async mounted() {
    EventBus.on('CoinCollected', this.onCoinCollected);
    EventBus.on('EnemyKilled', this.onEnemyKilled);
    EventBus.on('BoxDestroyed', this.onBoxDestroyed);
    EventBus.on('LevelCompleted', this.onLevelCompleted);
    EventBus.on('Death', this.onDeath);
    EventBus.on('LevelStarted', this.onStart);

    const levelId = this.$route.params.id;

    if (!levelId) {
      this.error = 'No level ID provided.';
      this.loading = false;
      return;
    }

    try {
      const rawLevel = await getLevelPlayable(levelId);
      this.clearCondition = rawLevel.clearCondition.type;
      this.clearConditionTarget = rawLevel.clearCondition.targetValue;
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
        <button v-if="fromEditorLevelId" @click="$router.push({ name: 'editor', params: { levelId: fromEditorLevelId } })" class="back-btn">← Back to Editor</button>
        <p class="text-center">Clear Condition: {{clearCondition}} | {{ clearConditionCurrentStatus() }}</p>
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
.back-btn {
  display: block;
  margin-bottom: 0.5rem;
  padding: 0.35rem 0.75rem;
  border: 1px solid #1a5fa8;
  border-radius: 4px;
  color: #1a5fa8;
  background: transparent;
  cursor: pointer;
  font-size: 0.9rem;
}
.back-btn:hover {
  background: #e8f0fb;
}
</style>
