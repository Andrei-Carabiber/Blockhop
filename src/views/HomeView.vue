<template>
  <main>
    <PublishedLevelList />
  </main>
</template>

<script>
import PublishedLevelList from '@/components/levels/PublishedLevelList.vue';

export default {
  components: { PublishedLevelList }
}
</script>

<style scoped>

main {
  text-align: center;
  padding-top: 5vh;
}
</style>