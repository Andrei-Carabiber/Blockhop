

<script>

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;
export default {
  props: {
    width:  { type: Number, default: () => window.innerWidth * gameScaleWidth },
    height: { type: Number, default: () => window.innerHeight * gameScaleHeight },
    mapData: { type: Object, required: true },
  }
}
</script>

<script setup>
import { onMounted, onUnmounted } from 'vue';
import { EventBus } from './levelPlayer/EventBus';
import StartGame from './levelPlayer/main';

const gameScaleWidth = 0.9;
const gameScaleHeight = 0.8;
const props = defineProps();  // inherited from the Options block above
const emit = defineEmits(['current-active-scene']);

let game = null;

onMounted(() => {
  game = StartGame('game-container', props.width, props.height, props.mapData, false);
  window.addEventListener('resize', handleResize);
  EventBus.on('current-scene-ready', (scene) => emit('current-active-scene', scene));
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  EventBus.removeAllListeners();
  if (game) {
    game.destroy(true);
    game = null;
  }
});

const handleResize = () => {
  if (game) {
    game.scale.resize(window.innerWidth * gameScaleWidth, window.innerHeight * gameScaleHeight);
  }
};
</script>

<template>
  <div id="game-container"></div>
</template>