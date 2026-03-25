<template>
  <div>
    <h1>{{ level.title }}</h1>
    <p>{{ level.description }}</p>
    <p>Created by: {{level.creatorId}}</p>

    <div>
      <p>Clear Condition: {{ level.clearCondition.type }} </p>
    </div>

    <div>
      <span>Players Played: {{ level.stats?.playCount || 0 }}</span> |
      <span>Clear Rate: {{ level.clearRate * 100}}%</span>
    </div>

    <RouterLink :to="{ path: '/play', query: { id: level.id } }">Play Level</RouterLink>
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