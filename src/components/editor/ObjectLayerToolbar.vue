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
  "CHECKPOINT",
];

const MAX_CHECKPOINTS = 3;

export default {
  name: "ObjectLayerToolbar",

  props: {
    selectedType: { type: String, default: "BOX" },
    clearConditionType: { type: String, default: "NONE" },
    checkpointCount: { type: Number, default: 0 },
    hasUnsavedChanges: { type: Boolean, default: false },
  },

  emits: ["update:selectedType", "save", "discard"],

  data() {
    return {
      objectTypes: OBJECT_TYPES,
      tools: ["EDIT", "ERASE"],
      tilesetConfig: {
        image: "/assets/tiles.png",
        tileWidth: 128,
        tileHeight: 128,
        columns: 10 // from tileset in map1.json
      },
      objectGidMap: {
        "SPAWN": 70,
        "COIN_BRONZE": 129,
        "COIN_SILVER": 119,
        "COIN_GOLD": 109,
        "ENEMY_SLIME": 91,
        "ENEMY_SNAIL": 92,
        "DECORATION": 67,
        "DECORATION_2": 77,
        "DECORATION_3": 87,
        "BOX": 41,
        "EXIT": 116,
        "CHECKPOINT": 69,
      }
    };
  },

  computed: {
    isCheckpointDisabled() {
      return this.clearConditionType !== "NONE" || this.checkpointCount >= MAX_CHECKPOINTS;
    }
  },

  methods: {
    select(objectType) {
      if (objectType === "CHECKPOINT" && this.isCheckpointDisabled) return;
      this.$emit("update:selectedType", objectType);
    },
    isObjectDisabled(objectType) {
      return objectType === "CHECKPOINT" && this.isCheckpointDisabled;
    },
    getObjectBackgroundStyle(objectType) {
      const gid = this.objectGidMap[objectType];
      if (!gid) return {};

      const tileIndex = gid - 1; // gid is 1-indexed
      const col = tileIndex % this.tilesetConfig.columns;
      const row = Math.floor(tileIndex / this.tilesetConfig.columns);

      const scale = 0.5;
      const displaySize = 64;
      const fullWidth = 1280 * scale;
      const fullHeight = 2560 * scale;

      const offsetX = col * displaySize;
      const offsetY = row * displaySize;

      return {
        backgroundImage: `url('${this.tilesetConfig.image}')`,
        backgroundPosition: `-${offsetX}px -${offsetY}px`,
        backgroundSize: `${fullWidth}px ${fullHeight}px`,
        backgroundRepeat: 'no-repeat'
      };
    },
    objectName(objectType) {
      var objectType = objectType.replace('_', ' ').toLowerCase().split(' ');
      for (var i = 0; i < objectType.length; i++) {
        objectType[i] = objectType[i].charAt(0).toUpperCase() + objectType[i].substring(1);
      }
      return objectType.join(' ');
    }
  },
};
</script>

<template>
  <div class="object-layer-toolbar rounded-lg">
    <h3 class="font-semibold"> Object Layer Toolbar </h3>
    <div class="save-actions">
      <button type="button" class="btn-save" :disabled="!hasUnsavedChanges" @click="$emit('save')">Save</button>
      <button type="button" class="btn-discard" :disabled="!hasUnsavedChanges" @click="$emit('discard')">Discard</button>
    </div>

    <span class="title"> Tools </span>
    <div class="buttons">
      <button v-for="tool in tools" :key="tool" type="button" class="type-btn rounded-lg ease-in duration-200"
        :class="{ active: selectedType === tool }" @click="select(tool)">
        {{ tool }}
      </button>
    </div>

    <span class="title"> Objects </span>
    <div class="object-buttons">
      <div v-for="objectType in objectTypes" :key="objectType" class="object-btn rounded-lg ease-in duration-200"
        :class="{ active: selectedType === objectType, disabled: isObjectDisabled(objectType) }"
        @click="select(objectType)">
        <div class="object-image" :style="getObjectBackgroundStyle(objectType)"></div>
        <span class="object-name">{{ objectName(objectType) }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.object-layer-toolbar {
  border: 1px solid #ccc;
  flex: 1;
  padding: 1rem;
}

h3 {
  margin: 0 0 1rem 0;
  font-size: 1.2rem;
  font-weight: 600;
}

.title {
  display: block;
  font-weight: 600;
  margin-bottom: 0.5rem;
  margin-top: 1rem;
}

.title:first-of-type {
  margin-top: 0;
}

.buttons {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
}

.type-btn {
  font-size: 0.75rem;
  padding: 0.25rem 0.4rem;
  cursor: pointer;
  border: 1px solid #bbb;
}

.type-btn:hover {
  background: #eee;
}

.type-btn.active {
  background-color: #c5c5c5c5;
}

.dark.type-btn.active {
  background-color: #d1d1d1c5;
}

.object-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.type-btn, .object-btn {
  border: 1px solid #aaa;
  border-radius: 10px;
  padding: 0.5rem;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 5rem;
}

.object-btn:hover {
  background: #e6e6e6fd;
}

.dark .object-btn:hover,
.type-btn:hover {
  background: #e6e6e69e;
}

.object-btn.active, .type-btn.active {
  background-color: #d1d1d1c5;
}

.object-btn.disabled {
  opacity: 0.4;
  cursor: not-allowed;
  pointer-events: none;
}

.object-image {
  width: 32px;
  height: 32px;
}

.object-name {
  font-size: 0.7rem;
  text-align: center;
  word-break: break-word;
  max-width: 70px;
}

.save-actions {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.btn-save,
.btn-discard {
  padding: 0.4rem 0.9rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  border: 1px solid #aaa;
}

.btn-save {
  background: #333;
  color: #fff;
  border-color: #333;
}

.btn-save:disabled,
.btn-discard:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.btn-discard {
  background: transparent;
  color: inherit;
}
</style>
