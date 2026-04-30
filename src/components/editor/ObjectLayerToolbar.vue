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
    canUndo: { type: Boolean, default: false },
    canRedo: { type: Boolean, default: false }
  },

  emits: ["update:selectedType", "undo", "redo"],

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
        "SPAWN": 69,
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
      }
    };
  },

  methods: {
    select(objectType) {
      this.$emit("update:selectedType", objectType);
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

    <span class="title"> Tools </span>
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

    <span class="title"> Objects </span>
    <div class="object-buttons">
      <div
        v-for="objectType in objectTypes"
        :key="objectType"
        class="object-btn rounded-lg"
        :class="{ active: selectedType === objectType }"
        @click="select(objectType)"
      >
        <div class="object-image" :style="getObjectBackgroundStyle(objectType)"></div>
        <span class="object-name">{{ objectName(objectType) }}</span>
      </div>
    </div>

    <div class="history-buttons">
      <button :disabled="!canUndo" class="undo-btn justify-center rounded-lg hover:bg-gray-200 ease-in duration-200" @click="$emit('undo')"> Undo </button>
      <button :disabled ="!canRedo" class="redo-btn justify-center rounded-lg hover:bg-gray-200 ease-in duration-200" @click="$emit('redo')"> Redo </button>
    </div>
  </div>
</template>

<style scoped>
.object-layer-toolbar {
  border: 1px solid #ccc;
  padding: 1rem;
  background: #fafafa;
  flex: 1;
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

.buttons, .history-buttons {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
}

.type-btn:hover, .undo-btn:hover:not(:disabled), .redo-btn:hover:not(:disabled) {
  background: #eee;
}

.undo-btn:disabled, .redo-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.object-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.type-btn, .object-btn, .undo-btn, .redo-btn {
  background: #fff;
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
  background: #eee;
}

.object-btn.active, .type-btn.active {
  border: 3px solid #333;
  background-color: #dcdcdc;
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
</style>