<script>
import { EventBus } from './levelPlayer/EventBus';
import StartGame from './levelPlayer/main';

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;


export default {
  name: 'LevelPlayer',

  props: {
    theme: { type: String, default: 'GROUND' },
    width:  { type: Number, default: () => window.innerWidth * gameScaleWidth },
    height: { type: Number, default: () => window.innerHeight * gameScaleHeight },
    mapData: { type: Object, required: true },
  },

  emits: ['current-active-scene'],

  data() {
    return {
      game: null,
    };
  },

  async mounted() {
    this.game = StartGame(
      'game-container',
      this.width,
      this.height,
      this.mapData,
      false,
      this.theme
    );

    window.addEventListener('resize', this.handleResize);
    EventBus.on('current-scene-ready', this.onCurrentSceneReady);
  },

  unmounted() {
    window.removeEventListener('resize', this.handleResize);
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
    handleResize() {
      if (this.game) {
        this.game.scale.resize(window.innerWidth * gameScaleWidth, window.innerHeight * gameScaleHeight);
      }
    }
  },
};
</script>

<template>
  <div id="game-container"></div>
</template>
