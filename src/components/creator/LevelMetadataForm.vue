<template>
  <form @submit.prevent="$emit('save')">
    <div class="form-group">
      <label for="title">{{ $t('editor.title') }}</label>
      <input
        id="title"
        type="text"
        :value="title"
        @input="$emit('update:title', $event.target.value)"
        :placeholder="$t('editor.levelTitle')"
        required
      />
    </div>
    <div class="form-group">
      <label for="description">{{ $t('editor.description') }}</label>
      <textarea
        id="description"
        :value="description"
        @input="$emit('update:description', $event.target.value)"
        :placeholder="$t('editor.levelDescription')"
        rows="3"
      ></textarea>
    </div>
    <div class="form-group">
      <label for="clearConditionType">{{ $t('editor.clearCondition') }}</label>
      <select
        id="clearConditionType"
        :value="clearCondition.type"
        @change="$emit('update:clearCondition', { ...clearCondition, type: $event.target.value, targetValue: $event.target.value === 'NONE' ? 0 : clearCondition.targetValue })"
      >
        <option value="NONE">{{ $t('editor.none') }}</option>
        <option value="COLLECT_COINS">{{ $t('editor.collectCoins') }}</option>
        <option value="KILL_SLIMES">{{ $t('editor.killSlimes') }}</option>
        <option value="KILL_SNAILS">{{ $t('editor.killSnails') }}</option>
        <option value="KILL_ENEMIES">{{ $t('editor.killEnemies') }}</option>
        <option value="BREAK_BOXES">{{ $t('editor.breakBoxes') }}</option>
      </select>
    </div>
    <div v-if="clearCondition.type !== 'NONE'" class="form-group">
      <label for="clearConditionValue">{{ $t('editor.targetValue') }}</label>
      <input
        id="clearConditionValue"
        type="number"
        min="1"
        :value="clearCondition.targetValue"
        @input="$emit('update:clearCondition', { ...clearCondition, targetValue: parseInt($event.target.value) || 0 })"
        required
      />
    </div>
    <div class="form-group">
      <label for="theme">{{ $t('editor.theme') }}</label>
      <select
        id="theme"
        :value="theme"
        @change="$emit('update:theme', $event.target.value)"
      >

      <option v-for="themeOption in THEMES" :key="themeOption.key" :value="themeOption.key">
        {{ themeLabel(themeOption.key) }}
      </option>

      </select>
    </div>
    <div v-if="themeError" class="form-error">{{ themeError }}</div>
    <div class="form-actions">
      <button type="submit">{{ $t('editor.save') }}</button>
      <button type="button" @click="$emit('cancel')">{{ $t('common.close') }}</button>
    </div>
  </form>
</template>

<script>
import { THEMES } from '../levelPlayer/mechanics/themes';

export default {
  data() {
    return {
      THEMES,
    };
  },
  props: {
    title: {
      type: String,
      default: '',
    },
    description: {
      type: String,
      default: '',
    },
    clearCondition: {
      type: Object,
      default: () => ({ type: 'NONE', targetValue: 0 }),
    },
    theme: {
      type: String,
      default: 'GROUND',
    },
    themeError: {
      type: String,
      default: null,
    },
  },
  methods: {
    themeLabel(theme) {
      return this.$t(`editor.theme${theme.charAt(0) + theme.slice(1).toLowerCase()}`);
    }
  },
  emits: ['update:title', 'update:description', 'update:clearCondition', 'update:theme', 'save', 'cancel'],
}
</script>