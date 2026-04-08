<template>
  <div class="w-full p-4 bg-gray-200 flex flex-col gap-4 rounded-lg shadow-md">
    <div class="flex justify-between">
      <h1 class="text-4xl">{{ level.title }}</h1>
      <p>Created by: {{level.creatorId}}</p>
    </div>
    <img class="" v-if="level.thumbnailURL" :src="level.thumbnailURL" alt="Level thumbnail" />
    <p class="text-lg">{{ level.description }}</p>


    <div>
      <p>Level Type: {{ level.clearCondition.type }} </p>
    </div>

    <div class="flex justify-between items-center">
      <div>
        <span>Players Played: {{ level.playersPlayed || 0 }}</span> |
        <span>Clear Rate: {{ (level.clearRate * 100).toFixed(1)}}%</span>
      </div>

      <RouterLink :to="{ name: 'play', params: { id: level.id } }" class="text-3xl p-1 rounded-lg shadow-md bg-gray-400">Play Level</RouterLink>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LevelDetailsPanel',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
}
</script>

<style scoped>

</style>