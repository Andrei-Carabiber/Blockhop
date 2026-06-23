<script>
import LevelPlayer from '../components/LevelPlayer.vue';
import LevelCompletedOverlay from '../components/levelPlayer/LevelCompletedOverlay.vue';
import {EventBus} from '../components/levelPlayer/EventBus';
import {getLevelPlayable} from '../services/publishedLevelsApi';
import translateLevelToTiledJSON from "@/utils/levelTranslator.js";
import {completeAttempt, startAttempt} from "@/services/playSessionApi.js";
import creatorLevelsApi from "@/services/creatorLevelsApi.js";
import {generateThumbnail} from "@/components/levelPlayer/thumbnail.js";

// Delay before showing the completed-level overlay so that the player has
// time to disappear into the door (see completeLevel() tweens in main.js).
const COMPLETED_OVERLAY_DELAY_MS = 1100;

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;

const width = window.innerWidth * gameScaleWidth;
const height = window.innerHeight * gameScaleHeight;

const COIN_VALUES = { 'Item_Coin_Bronze': 5, 'Item_Coin_Silver': 25, 'Item_Coin_Gold': 100 };

export default {
  components: {
    LevelPlayer,
    LevelCompletedOverlay,
  },

  data() {
    return {
      level: null,
      loading: true,
      error: null,
      clearCondition: null,
      clearConditionTarget: 0,
      clearConditionMet: null,

      attemptId: null,  // Current active attempt
      attempts: new Map(), // All attempts: key=checkpointIndex, value=attemptId
      coins: 0,
      snailsKilled: 0,
      slimesKilled: 0,
      boxesBroken: 0,
      startedFromCheckpoint: null,

      width: window.innerWidth * gameScaleWidth,
      height: window.innerHeight * gameScaleHeight,

      theme: null,

      // Level-completed overlay state.
      showCompletedOverlay: false,
      canPublishCompletedLevel: false,
      publishingFromOverlay: false,
      completedOverlayError: '',
      playerInstanceKey: 0, // bump to remount LevelPlayer for "Play again"
    };
  },

  computed: {
    fromEditorLevelId() {
      return this.$route.query.fromEditor || null;
    },
    completedOverlayMode() {
      return this.fromEditorLevelId ? 'draft' : 'published';
    },
  },

  methods: {
    attachEventBusListeners() {
      EventBus.on('CoinCollected', this.onCoinCollected);
      EventBus.on('EnemyKilled', this.onEnemyKilled);
      EventBus.on('BoxDestroyed', this.onBoxDestroyed);
      EventBus.on('LevelCompleted', this.onLevelCompleted);
      EventBus.on('Death', this.onDeath);
      EventBus.on('LevelStarted', this.onStart);
      EventBus.on('CheckpointReached', this.onCheckpointReached);
    },

    detachEventBusListeners() {
      EventBus.off('CoinCollected', this.onCoinCollected);
      EventBus.off('EnemyKilled', this.onEnemyKilled);
      EventBus.off('BoxDestroyed', this.onBoxDestroyed);
      EventBus.off('LevelCompleted', this.onLevelCompleted);
      EventBus.off('Death', this.onDeath);
      EventBus.off('LevelStarted', this.onStart);
      EventBus.off('CheckpointReached', this.onCheckpointReached);
    },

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
      // Complete ALL attempts (spawn + each checkpoint touched)
      const completePromises = [];
      for (const [checkpointIndex, attemptId] of this.attempts.entries()) {
        completePromises.push(
          completeAttempt(
            this.$route.params.id,
            attemptId,
            true,
            this.coins,
            this.snailsKilled,
            this.slimesKilled,
            this.boxesBroken,
          ).catch(err => {
            console.error('[LevelComplete] Failed to complete attempt:', attemptId, err);
          })
        );
      }
      await Promise.all(completePromises);

      // If the user came from the editor, check whether publish requirements
      // are now met so we know whether to show the Publish button.
      if (this.fromEditorLevelId) {
        try {
          const myLevels = await creatorLevelsApi.getLevelsCreatedByUser();
          const me = myLevels.find(l => l.id === this.$route.params.id);
          this.canPublishCompletedLevel = !!(me && !me.published && me.completedByCreator);
        } catch (err) {
          console.error('[LevelComplete] Failed to refresh publish readiness:', err);
          this.canPublishCompletedLevel = false;
        }
      } else {
        this.canPublishCompletedLevel = false;
      }

      // Wait for the door animation to finish before covering the canvas.
      window.setTimeout(() => {
        this.showCompletedOverlay = true;
      }, COMPLETED_OVERLAY_DELAY_MS);
    },

    handlePlayAgain() {
      // Reset overlay + transient run state, then force the LevelPlayer to
      // remount so Phaser builds a fresh scene from scratch.
      this.showCompletedOverlay = false;
      this.completedOverlayError = '';
      this.publishingFromOverlay = false;
      this.canPublishCompletedLevel = false;
      this.clearConditionMet = false;
      this.attempts = new Map();
      this.attemptId = null;
      this.playerInstanceKey += 1;

      // LevelPlayer.unmounted() calls EventBus.removeAllListeners(), which
      // also drops our handlers. Re-attach them on the next tick after the
      // remount so the fresh Phaser scene can still talk to us.
      this.$nextTick(() => {
        this.detachEventBusListeners();
        this.attachEventBusListeners();
      });
    },

    handleBackToEditor() {
      this.$router.push({
        name: 'editor',
        params: { levelId: this.fromEditorLevelId },
      });
    },

    handleBackToHome() {
      this.$router.push({ name: 'home' });
    },

    async handlePublishFromOverlay() {
      if (this.publishingFromOverlay) return;

      this.publishingFromOverlay = true;
      this.completedOverlayError = '';

      const levelId = this.$route.params.id;

      try {
        // Mirror StudioView.handlePublish: build a thumbnail from the level
        // data we already have, upload it, then publish.
        const blob = await generateThumbnail({
          width: 1536,
          height: 768,
          mapData: this.level,
        });

        await creatorLevelsApi.uploadLevelThumbnail(levelId, blob);
        await creatorLevelsApi.publishLevel(levelId);

        this.$router.push({ name: 'studio' });
      } catch (err) {
        console.error('[LevelComplete] Publish failed:', err);
        this.completedOverlayError = this.$t('levelComplete.publishError');
        this.publishingFromOverlay = false;
      }
    },

    async onDeath() {
      const failedAttemptId = this.attemptId;
      const coinsAtDeath = this.coins;
      const snailsKilledAtDeath = this.snailsKilled;
      const slimesKilledAtDeath = this.slimesKilled;
      const boxesBrokenAtDeath = this.boxesBroken;

      // Clear the old run before the scene restart emits LevelStarted.
      const attemptCount = this.attempts.size;
      this.attempts = new Map();
      this.attemptId = null;
      console.log("[Death] Cleared", attemptCount, "attempts from this run");

      // Mark current attempt as failed
      if (failedAttemptId) {
        try {
          await completeAttempt(
              this.$route.params.id,
              failedAttemptId,
              false,
              coinsAtDeath,
              snailsKilledAtDeath,
              slimesKilledAtDeath,
              boxesBrokenAtDeath,
          );
        } catch (err) {
          console.error("[Death] Failed to mark attempt as failed:", err);
        }
      }
    },

    async onStart(payload) {
      this.coins = 0;
      this.snailsKilled = 0;
      this.slimesKilled = 0;
      this.boxesBroken = 0;
      this.clearConditionMet = false;
      this.attempts = new Map(); // Reset all attempts for fresh run
      this.startedFromCheckpoint = payload?.startedFromCheckpoint ?? null;

      try {
        const attemptData = await startAttempt(this.$route.params.id, this.startedFromCheckpoint);
        this.attemptId = attemptData.id;
        this.attempts.set(this.startedFromCheckpoint, attemptData.id);
      } catch (err) {
        console.error("[Start] Failed to start attempt tracking:", err);
      }

      this.checkClearCondition();
    },

    async onCheckpointReached(checkpointIndex) {
      this.startedFromCheckpoint = checkpointIndex;

      // Create a new attempt for this checkpoint
      if (!this.attempts.has(checkpointIndex)) {
        try {
          const attemptData = await startAttempt(this.$route.params.id, checkpointIndex);
          this.attempts.set(checkpointIndex, attemptData.id);
          this.attemptId = attemptData.id; // This becomes the active attempt
        } catch (err) {
          console.error("[Checkpoint] Failed to start attempt from checkpoint:", err);
        }
      } else {
        // Switch to existing attempt for this checkpoint
        this.attemptId = this.attempts.get(checkpointIndex);
      }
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

      if (type === 'NONE') return this.$t('levelPlayer.noClearCondition');
      else if (type === 'COLLECT_COINS') return this.$t('levelPlayer.collectCoins', { current: this.coins, target: this.clearConditionTarget });
      else if (type === 'KILL_SNAILS') return this.$t('levelPlayer.killSnails', { current: this.snailsKilled, target: this.clearConditionTarget });
      else if (type === 'KILL_SLIMES') return this.$t('levelPlayer.killSlimes', { current: this.slimesKilled, target: this.clearConditionTarget });
      else if (type === 'KILL_ENEMIES') return this.$t('levelPlayer.killEnemies', { current: this.snailsKilled + this.slimesKilled, target: this.clearConditionTarget });
      else if (type === 'BREAK_BOXES') return this.$t('levelPlayer.breakBoxes', { current: this.boxesBroken, target: this.clearConditionTarget });
    }
  },

  async mounted() {
    this.attachEventBusListeners();

    const levelId = this.$route.params.id;

    if (!levelId) {
      this.error = this.$t('levelPlayer.error');
      this.loading = false;
      return;
    }

    try {
      const rawLevel = await getLevelPlayable(levelId);
      this.clearCondition = rawLevel.clearCondition.type;
      this.clearConditionTarget = rawLevel.clearCondition.targetValue;
      this.level = translateLevelToTiledJSON(rawLevel);
      this.theme = rawLevel.theme || 'GROUND';

    } catch (err) {
      this.error = this.$t('levelPlayer.error');
      console.error('Fetch error:', err);
    } finally {
      this.loading = false;
    }
  },

  unmounted() {
    this.detachEventBusListeners();
  }
};
</script>

<template>
  <div class="centered">
    <div v-if="loading">{{ $t('levelPlayer.loading') }}</div>
    <div v-else-if="error">{{ error }}</div>
    <div v-else-if="level">
      <div>
        <button v-if="fromEditorLevelId" @click="$router.push({ name: 'editor', params: { levelId: fromEditorLevelId } })" class="btn-text-icon">← {{ $t('editor.backToEditor') }}</button>
        <p class="text-center">{{ $t('editor.clearCondition') }}: {{ $t(`levelPlayer.${clearCondition.toLowerCase()}`) }} | {{ clearConditionCurrentStatus() }}</p>
        <LevelPlayer
            :key="playerInstanceKey"
            @current-active-scene="onSceneReady"
            :theme=theme
            :width=width
            :height=height
            :mapData="level"/>
      </div>
    </div>

    <LevelCompletedOverlay
      v-if="showCompletedOverlay"
      :mode="completedOverlayMode"
      :can-publish="canPublishCompletedLevel"
      :publishing="publishingFromOverlay"
      :error-message="completedOverlayError"
      @play-again="handlePlayAgain"
      @back-to-editor="handleBackToEditor"
      @back-to-home="handleBackToHome"
      @publish="handlePublishFromOverlay"
    />
  </div>
</template>

<style scoped>
.centered {
  display: flex;
  justify-content: center;
}
</style>
