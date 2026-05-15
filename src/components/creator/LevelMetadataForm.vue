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
        {{ themeOption.key}}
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
  emits: ['update:title', 'update:description', 'update:clearCondition', 'update:theme', 'save', 'cancel'],
}
</script>

<style scoped>
.form-group {
  margin-bottom: 1rem;
}
.form-group label {
  display: block;
  margin-bottom: 0.25rem;
  font-weight: bold;
}
.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 0.5rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  background: var(--color-background);
  color: var(--color-text);
}
.form-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}
.form-actions button {
  padding: 0.5rem 1rem;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  cursor: pointer;
  background: var(--color-background);
  color: var(--color-text);
}
.form-actions button[type="submit"] {
  background: var(--color-text);
  color: var(--color-background);
}
.form-error {
  color: #a00;
  font-size: 0.85rem;
  margin-top: -0.5rem;
  margin-bottom: 0.5rem;
}
</style>