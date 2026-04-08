<template>
  <div @click="$emit('select', level.id)" class="cursor-pointer bg-gray-200 p-5 rounded-xl shadow-md">
    <img class="h-50" v-if="level.thumbnailUrl" :src="level.thumbnailUrl" alt="Level thumbnail" />

    <div>
      <div class="flex justify-between pb-4">
        <h3 class="text-2xl font-medium">{{ level.title }}</h3>
        <p>Creator: {{ level.creatorName }}</p>
      </div>

      <div class="flex flex-col text-left">
        <span>Players played: {{ level.playersPlayed }}</span>
        <span>Clear Rate: {{ (level.clearRate * 100).toFixed(1) }}%</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PublishedLevelCard',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
}
</script>

<style scoped></style>