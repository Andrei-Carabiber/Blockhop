<template>
  <div class="w-full glass-div p-4 bg-gray-200 flex flex-col gap-4 rounded-xl">
    <div class="flex justify-between">
      <h1 class="text-4xl font-bold">{{ level.title }}</h1>
      <p>Created by: {{level.creatorId}}</p>
    </div>
    <img class="rounded-lg" v-if="level.thumbnailURL" :src="level.thumbnailURL" alt="Level thumbnail" />
    <p class="text-lg">{{ level.description }}</p>

    <hr class="text-gray-700">
    <div>
      <p><b>Level Type:</b> {{ level.clearCondition.type }} </p>
    </div>

    <div class="flex justify-between items-center">
      <div>
        <span><b>Players Played:</b> {{ level.playersPlayed || 0 }}</span> |
        <span> <b>Clear Rate:</b> {{ (level.clearRate * 100).toFixed(1)}}%</span>
      </div>

      <RouterLink :to="{ name: 'play', params: { id: level.id } }" class="glass-card font-semibold text-2xl text-title bg-gray-300 rounded px-5 py-2 hover:bg-gray-400 ease-in duration-200 flex gap-1">
        <PlayIcon class="size-7"></PlayIcon>
        Play Level
      </RouterLink>
    </div>
  </div>
</template>

<script>
import { PlayIcon } from '@heroicons/vue/24/solid'

export default {
  name: 'LevelDetailsPanel',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
  components: {
    PlayIcon
  }
}
</script>

<style scoped>

</style>