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
  <aside v-if="visible" class="glass-div p-4 rounded-lg">
    <header class="header">
      <h2 class="heading">{{ $t("objectPropertyPanel.title") }}</h2>
      <button type="button" class="btn-text" @click="onClose">{{ $t("common.close") }}</button>
    </header>

    <p class="coords">
      {{ $t("objectPropertyPanel.tile") }} ({{ tileX }}, {{ tileY }}) - {{ $t("objectPropertyPanel.type") }}: {{ objectType || $t("objectPropertyPanel.unknown") }}
    </p>

    <p v-if="errorMessage" class="error" role="alert">{{ errorMessage }}</p>

    <template v-if="objectType === 'BOX'">
      <label class="field">
        <span class="label">{{ $t("objectPropertyPanel.boxContent") }}</span>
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
        class="btn-text"
        :disabled="saving"
        @click="onSave"
      >
        {{ saving ? $t("objectPropertyPanel.saving") : $t("objectPropertyPanel.save") }}
      </button>
    </template>

    <p v-else class="hint">
      {{ $t("objectPropertyPanel.noEditableProperties") }}
    </p>
  </aside>
</template>

<style scoped>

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