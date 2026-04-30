<template>
  <div class="w-full glass-div p-4 bg-gray-200 flex flex-col gap-4 rounded-xl">
    <div class="flex justify-between items-center">
      <h1 class="text-4xl font-bold">{{ level.title }}</h1>
      <p>Created by: {{ level.creatorId }}</p>
      <button class="glass-card justify-center items-center rounded flex p-2" @click="handleDuplicate">
        <DocumentDuplicateIcon class="size-4"></DocumentDuplicateIcon>
      </button>
    </div>
    <img class="rounded-lg" v-if="level.thumbnailURL" :src="level.thumbnailURL" alt="Level thumbnail" />
    <p class="text-lg">{{ level.description }}</p>

    <div class="flex justify-between items-center">
      <div class="glass-div-lite p-2 rounded-lg"><b>Level Type:</b> {{ level.clearCondition.type }}</div>
      <div class="glass-div-lite p-2 rounded-lg"><b>Players Played:</b> {{ level.playersPlayed || 0 }}</div>
      <div class="glass-div-lite p-2 rounded-lg"><b>Clear Rate:</b> {{ (level.clearRate * 100).toFixed(1) }}</div>
    </div>

    <div class="flex-col gap-y-4">
      <RouterLink :to="{ name: 'play', params: { id: level.id } }"
        class="glass-card font-semibold justify-center text-2xl text-title bg-gray-300 rounded px-5 py-2 flex gap-x-1">
        <PlayIcon class="size-7"></PlayIcon>
        Play
      </RouterLink>
    </div>
  </div>
</template>

<script>
import { PlayIcon, DocumentDuplicateIcon } from '@heroicons/vue/24/solid'
import creatorLevelsApi from '@/services/creatorLevelsApi';

export default {
  name: 'LevelDetailsPanel',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
  components: {
    PlayIcon, DocumentDuplicateIcon
  },
  methods: {
    async handleDuplicate() {
      this.actionError = ''
      try {
        await creatorLevelsApi.duplicateLevel(this.level.id)
        this.$router.push({ name: 'dashboard'});
      } catch {
        this.actionError = 'Failed to duplicate level.'
      }
    },
  }
}
</script>