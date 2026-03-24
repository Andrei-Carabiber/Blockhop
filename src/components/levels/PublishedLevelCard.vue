<template>
  <div @click="$emit('select', level.id)" class="card">
    <img v-if="level.thumbnailURL" :src="level.thumbnailURL" alt="Level thumbnail" />

    <div>
      <h3>{{ level.title }}</h3>
      <p>Creator: {{ level.creatorName }}</p>

      <div>
        <span>Players played: {{ level.playersPlayed }} Clear Rate: {{ level.clearRate }}% </span>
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

<style scoped>

.card {
  outline: #f2f2f2 solid 5px;
}

.card:hover {
  cursor: pointer;
}

</style>