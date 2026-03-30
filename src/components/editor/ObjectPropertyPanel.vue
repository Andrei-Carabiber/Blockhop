<script>
const BOX_CONTENTS = ["NONE", "COIN_BRONZE", "COIN_SILVER", "COIN_GOLD"];

export default {
  name: "ObjectPropertyPanel",

  props: {
    visible: { type: Boolean, default: false },
    tileX: { type: Number, default: -1 },
    tileY: { type: Number, default: -1 },
    objectType: { type: String, default: "" },
    content: { type: String, default: "NONE" },
    saving: { type: Boolean, default: false },
    errorMessage: { type: String, default: "" },
  },

  emits: ["update:content", "save", "close"],

  data() {
    return {
      boxContents: BOX_CONTENTS,
    };
  },

  methods: {
    onClose() {
      this.$emit("close");
    },
    onContentChange(event) {
      this.$emit("update:content", event.target.value);
    },
    onSave() {
      this.$emit("save");
    },
  },
};
</script>

<template>
  <aside v-if="visible" class="object-property-panel">
    <header class="header">
      <h2 class="heading">Object Properties</h2>
      <button type="button" class="close-btn" @click="onClose">Close</button>
    </header>

    <p class="coords">
      Tile ({{ tileX }}, {{ tileY }}) - type: {{ objectType || "-" }}
    </p>

    <p v-if="errorMessage" class="error" role="alert">{{ errorMessage }}</p>

    <template v-if="objectType === 'BOX'">
      <label class="field">
        <span class="label">Box content</span>
        <select
          class="select"
          :value="content"
          :disabled="saving"
          @change="onContentChange"
        >
          <option v-for="c in boxContents" :key="c" :value="c">{{ c }}</option>
        </select>
      </label>
      <button
        type="button"
        class="save-btn"
        :disabled="saving"
        @click="onSave"
      >
        {{ saving ? "Saving..." : "Save to backend" }}
      </button>
    </template>

    <p v-else class="hint">
      No editable properties for this object type.
    </p>
  </aside>
</template>

<style scoped>
.object-property-panel {
  border: 1px solid #ccc;
  padding: 0.75rem;
  max-width: 22rem;
  background: #fafafa;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.heading {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.close-btn {
  cursor: pointer;
  border: 1px solid #bbb;
  background: #fff;
  padding: 0.2rem 0.5rem;
}

.coords {
  margin: 0 0 0.5rem;
  font-size: 0.85rem;
  color: #444;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  margin: 0.5rem 0;
}

.label {
  font-size: 0.85rem;
  font-weight: 500;
}

.select {
  padding: 0.35rem;
  border: 1px solid #bbb;
  background: #fff;
}

.save-btn {
  margin-top: 0.5rem;
  cursor: pointer;
  padding: 0.4rem 0.6rem;
  border: 1px solid #333;
  background: #fff;
}

.save-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error {
  margin: 0 0 0.5rem;
  font-size: 0.85rem;
  color: #a00;
}

.hint {
  margin: 0.5rem 0 0;
  font-size: 0.85rem;
  color: #555;
}
</style>