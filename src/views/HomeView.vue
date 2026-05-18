<template>
  <main>
    <div class="home-content">
      <PublishedLevelList />
    </div>
  </main>
</template>

<script>
import PublishedLevelList from '@/components/levels/PublishedLevelList.vue';

export default {
  name: 'HomeView',

  components: {
    PublishedLevelList,
  },
};
</script>

<style scoped>
main {
  text-align: center;
  padding-top: 5vh;
}

.home-content {
  max-width: 1200px;
  margin: 0 auto;
}
</style>