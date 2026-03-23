<template>
  <div @click="$emit('select', level.id)">
    <img v-if="level.thumbnailURL" :src="level?.thumbnailURL" />

    <div>
      <h3>{{ level.title }}</h3>
      <p>Creator: {{ level.creatorName }}</p>
      <p>Mode : {{level.clearCondition}}</p>

      <div>
        <span>Players played: {{ level.playersPlayed }}</span>
        <span>Clear Rate: {{ level.clearRate }}%</span>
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
  }
}
</script>

<style scoped>

</style>