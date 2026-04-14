<script>
import { EventBus } from './levelPlayer/EventBus';
import StartGame from './levelPlayer/main';

export default {
  name: 'LevelPlayer',

  props: {
    width: { type: Number, default: 1536 },
    height: { type: Number, default: 768 },
    mapData: { type: Object, required: true },
  },

  emits: ['current-active-scene'],

  data() {
    return {
      game: null,
    };
  },

  mounted() {
    this.game = StartGame(
      'game-container',
      this.width,
      this.height,
      this.mapData,
      false
    );

    EventBus.on('current-scene-ready', this.onCurrentSceneReady);
  },

  unmounted() {
    EventBus.removeAllListeners();

    if (this.game) {
      this.game.destroy(true);
      this.game = null;
    }
  },

  methods: {
    onCurrentSceneReady(scene) {
      this.$emit('current-active-scene', scene);
    },
  },
};
</script>

<template>
  <div id="game-container"></div>
</template>
