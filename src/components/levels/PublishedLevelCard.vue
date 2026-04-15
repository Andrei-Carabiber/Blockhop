<template>
  <div @click="$emit('select', level.id)" class="cursor-pointer bg-gray-100 p-5 rounded-xl hover:shadow-lg ease-in duration-200">
    <div class="flex justify-center">
      <img class="max-h-70 rounded-lg" v-if="level.thumbnailUrl" :src="level.thumbnailUrl" alt="Level thumbnail" />
    </div>
    <div>
      <div class="flex justify-between pb-4">
        <h3 class="text-2xl font-bold">{{ level.title }}</h3>
        <p>Creator: {{ level.creatorName }}</p>
      </div>

      <div class="flex flex-col text-left">
        <span><b>Players played</b>: {{ level.playersPlayed }}</span>
        <span><b>Clear Rate</b>: {{ level.playersPlayed === 0 ? 'N/A' : (level.clearRate * 100).toFixed(1) + '%' }}</span>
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