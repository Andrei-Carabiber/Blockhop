<script>
const OBJECT_TYPES = [
  "SPAWN",
  "COIN_BRONZE",
  "COIN_SILVER",
  "COIN_GOLD",
  "ENEMY_SLIME",
  "ENEMY_SNAIL",
  "DECORATION",
  "DECORATION_2",
  "DECORATION_3",
  "BOX",
  "EXIT",
];

export default {
  name: "ObjectLayerToolbar",

  props: {
    selectedType: { type: String, default: "BOX" },
  },

  emits: ["update:selectedType"],

  data() {
    return {
      objectTypes: OBJECT_TYPES,
      tools: ["EDIT", "ERASE"]
    };
  },

  methods: {
    select(objectType) {
      this.$emit("update:selectedType", objectType);
    },
  },
};
</script>

<template>
  <div class="object-layer-toolbar">
    <span class="title">Tools</span>
    <div class="buttons">
      <button
        v-for="tool in tools"
        :key="tool"
        type="button"
        class="type-btn"
        :class="{ active: selectedType === tool }"
        @click="select(tool)"
      >
        {{ tool }}
      </button>
    </div>

    <span class="title">Objects</span>
    <div class="buttons">
      <button
        v-for="objectType in objectTypes"
        :key="objectType"
        type="button"
        class="type-btn"
        :class="{ active: selectedType === objectType }"
        @click="select(objectType)"
      >
        {{ objectType }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.object-layer-toolbar {
  border: 1px solid #ccc;
  padding: 0.5rem;
  background: #fafafa;
}
.title {
  display: block;
  font-weight: 600;
  margin-bottom: 0.5rem;
}
.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
}
.type-btn {
  font-size: 0.75rem;
  padding: 0.25rem 0.4rem;
  cursor: pointer;
  border: 1px solid #bbb;
  background: #fff;
}
.type-btn:hover {
  background: #eee;
}
.type-btn.active {
  border-color: #333;
  outline: 2px solid #333;
  outline-offset: 1px;
}
</style>