<template>
  <div class="w-full glass-div p-4 bg-gray-200 flex flex-col gap-4 rounded-xl">
    <div class="flex justify-between items-center">
      <h1 class="text-4xl font-bold">{{ level.title }}</h1>
      <p>{{ $t('common.createdBy') }}: {{ level.creatorId }}</p>
      <button class="glass-card justify-center items-center rounded flex p-2" @click="handleDuplicate">
        <DocumentDuplicateIcon class="size-4"></DocumentDuplicateIcon>
      </button>
    </div>
    <img class="rounded-lg" v-if="level.thumbnailURL" :src="level.thumbnailURL" alt="Level thumbnail" />
    <p class="text-lg">{{ level.description }}</p>

    <div class="flex justify-between items-center">
      <div class="glass-div-lite p-2 rounded-xl"><b>{{ $t('levels.levelType') }}:</b> {{ level.clearCondition.type }}</div>
      <div class="glass-div-lite p-2 rounded-xl"><b>{{ $t('levels.playersPlayed') }}:</b> {{ level.playersPlayed || 0 }}</div>
      <div class="glass-div-lite p-2 rounded-xl"><b>{{ $t('levels.clearRateLabel') }}:</b> {{ (level.clearRate * 100).toFixed(1) }}</div>
    </div>

    <div class="flex justify-between items-center">
      <button @click="handleLike" class="cursor-pointer flex gap-1 items-center glass-div-lite p-2 rounded-lg">
        <HandThumbUpIcon class="size-5"></HandThumbUpIcon>
        {{ level.likes }}
      </button>
      <button @click="handleDislike" class="cursor-pointer flex gap-1 items-center  glass-div-lite p-2 rounded-lg">
        <HandThumbDownIcon class="size-5"></HandThumbDownIcon>
        {{ level.dislikes }}
      </button>
      <button @click="handleFavorite" class="cursor-pointer flex gap-1 items-center glass-div-lite p-2 rounded-lg">
        <HeartIcon class="size-5"></HeartIcon>
        {{ level.favorites }}
      </button>
    </div>

    <div class="flex-col gap-y-4">
      <RouterLink :to="{ name: 'play', params: { id: level.id } }"
        class="glass-card font-semibold justify-center text-2xl text-title bg-gray-300 rounded px-5 py-2 flex gap-x-1">
        <PlayIcon class="size-7"></PlayIcon>
        {{ $t('common.play') }}
      </RouterLink>
    </div>
  </div>
</template>

<script>
import { DocumentDuplicateIcon, HandThumbUpIcon, HandThumbDownIcon, HeartIcon, PlayIcon } from '@heroicons/vue/24/solid'
import creatorLevelsApi from '@/services/creatorLevelsApi';
import userApi from "@/services/userApi";

export default {
  name: 'LevelDetailsPanel',
  props: {
    level: {
      type: Object,
      required: true
    }
  },
  components: {
    DocumentDuplicateIcon, HandThumbUpIcon, HandThumbDownIcon, HeartIcon, PlayIcon
  },
  data() {
    return {
      actionError: ''
    }
  },
  methods: {
    async handleDuplicate() {
      this.actionError = '';
      try {
        await creatorLevelsApi.duplicateLevel(this.level.id);
        this.$router.push({ name: 'studio' });
      } catch {
        this.actionError = this.$t('levels.failedToDuplicate')
      }
    },

    async handleLike() {
      this.actionError = '';
      try {
        const updated = this.level.myReaction === "LIKE"
          ? await userApi.removeLike(this.level.id)
          : await userApi.addLike(this.level.id);

        this.$emit('reaction-updated', updated);
      } catch {
        this.actionError = this.$t('levels.failedToLike')
      }
    },

    async handleDislike() {
      this.actionError = '';
      try {
        const updated = this.level.myReaction === "DISLIKE"
          ? await userApi.removeDislike(this.level.id)
          : await userApi.addDislike(this.level.id);

        this.$emit('reaction-updated', updated);
      } catch {
        this.actionError = this.$t('levels.failedToDislike')
      }
    },

    async handleFavorite() {
      this.actionError = '';
      try {
        const updated = this.level.isFavorited
          ? await userApi.removeFavorite(this.level.id)
          : await userApi.addFavorite(this.level.id);

        this.$emit('reaction-updated', updated);
      } catch {
        this.actionError = this.$t('levels.failedToFavorite')
      }
    },

  }
}
</script>