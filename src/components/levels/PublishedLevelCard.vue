<template>
  <div @click="$emit('select', level.id)" class="glass-card cursor-pointer p-5 rounded-2xl ease-in duration-200">
    <div class="flex justify-center relative">
      <RouterLink :to="{ name: 'play', params: { id: level.id } }" @click.stop
        class="absolute flex gap-1 left-0 rounded-xl px-2 bottom-0 m-2 items-center bg-gray-600/80 text-white">
        <PlayIcon class="size-4"></PlayIcon>
        <span>{{ $t('common.play') }}</span>
      </RouterLink>
      <div class="absolute flex gap-1 rounded-xl px-2 top-0 right-0 m-2 items-center"
        :class="clearRateTextBackgroundClass">
        <p :class="clearRateTextColorClass">{{ difficultyLabel }}</p>
      </div>
      <img class="max-h-70 rounded-lg" v-if="level.thumbnailUrl" :src="level.thumbnailUrl" alt="Level thumbnail" />
    </div>
    <div>
      <div class="flex-col text-left">
        <h3 class="text-2xl font-bold">{{ level.title }}</h3>
      </div>

      <div class="flex justify-between text-left text-gray-400">
        <span>{{ level.creatorName }}</span>
        <div class="flex gap-1 items-center">
          <HeartIcon class="size-5"></HeartIcon>
          <p> {{ level.favorites }} </p>
          <p> • </p>
          <ChartBarIcon class="size-5"></ChartBarIcon>
          <p>{{ level.playersPlayed === 0 ? 'N/A' : (level.clearRate * 100).toFixed(0) + '%' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ChartBarIcon, HeartIcon, PlayIcon } from '@heroicons/vue/24/solid'

export default {
  name: 'PublishedLevelCard',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
  components: {
    ChartBarIcon, HeartIcon, PlayIcon
  },
  computed: {
    hasAttempts() {
      return Number(this.level.totalAttempts ?? this.level.playersPlayed ?? 0) > 0
    },
    difficultyLabel() {
      if (!this.hasAttempts) return this.$t('common.new')

      const rate = this.level.clearRate
      if (rate >= 0.8) return this.$t('common.easy')
      if (rate >= 0.5) return this.$t('common.medium')
      return this.$t('common.hard')
    },
    clearRateTextColorClass() {
      if (!this.hasAttempts) return 'text-blue-800 dark:text-blue-300'

      const rate = this.level.clearRate
      if (rate >= 0.8) return 'text-green-800 dark:text-green-500'
      if (rate >= 0.5) return 'text-yellow-800 dark:text-yellow-500'
      return 'text-red-800 dark:text-red-500'
    },
    clearRateTextBackgroundClass() {
      if (!this.hasAttempts) return 'bg-blue-200 dark:bg-blue-950'

      const rate = this.level.clearRate
      if (rate >= 0.8) return 'bg-green-300 dark:bg-green-900'
      if (rate >= 0.5) return 'bg-yellow-300 dark:bg-yellow-900'
      return 'bg-red-300 dark:bg-red-900'
    }
  }
}
</script>
