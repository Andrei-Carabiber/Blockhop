<template>
  <form @submit.prevent="$emit('save')">
    <div class="form-group">
      <label for="title">Title</label>
      <input
        id="title"
        type="text"
        :value="title"
        @input="$emit('update:title', $event.target.value)"
        placeholder="Level title"
        required
      />
    </div>
    <div class="form-group">
      <label for="description">Description</label>
      <textarea
        id="description"
        :value="description"
        @input="$emit('update:description', $event.target.value)"
        placeholder="Level description"
        rows="3"
      ></textarea>
    </div>
    <div class="form-group">
      <label for="clearConditionType">Clear Condition</label>
      <select
        id="clearConditionType"
        :value="clearCondition.type"
        :disabled="checkpointCount > 0"
        @change="$emit('update:clearCondition', { ...clearCondition, type: $event.target.value, targetValue: $event.target.value === 'NONE' ? 0 : clearCondition.targetValue })"
      >
        <option value="NONE">None</option>
        <option value="COLLECT_COINS">Collect coins</option>
        <option value="KILL_SLIMES">Kill slimes</option>
        <option value="KILL_SNAILS">Kill snails</option>
        <option value="KILL_ENEMIES">Kill enemies</option>
        <option value="BREAK_BOXES">Break boxes</option>
      </select>
      <p v-if="checkpointCount > 0" class="hint">
        Disabled because the level has {{ checkpointCount }} checkpoint(s). Remove them to set a clear condition.
      </p>
    </div>
    <div class="form-group">
      <label>Checkpoints</label>
      <p>{{ checkpointCount }} / 3</p>
    </div>
    <div v-if="clearCondition.type !== 'NONE'" class="form-group">
      <label for="clearConditionValue">Target value</label>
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
      <label for="theme">Theme</label>
      <select
        id="theme"
        :value="theme"
        @change="$emit('update:theme', $event.target.value)"
      >
        <option value="GROUND">Ground</option>
        <option value="DIRT">Dirt</option>
        <option value="SAND">Sand</option>
        <option value="SNOW">Snow</option>
        <option value="STONE">Stone</option>
        <option value="CASTLE">Castle</option>
      </select>
    </div>
    <div v-if="themeError" class="form-error">{{ themeError }}</div>
    <div class="form-actions">
      <button type="submit">Save</button>
      <button type="button" @click="$emit('cancel')">Cancel</button>
    </div>
  </form>
</template>

<script>
export default {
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
    checkpointCount: {
      type: Number,
      default: 0,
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
.hint {
  font-size: 0.8rem;
  color: #666;
  margin-top: 0.25rem;
}
</style>