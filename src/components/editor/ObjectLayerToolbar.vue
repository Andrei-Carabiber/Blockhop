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
  margin-top: 0.5rem;
}
.title:first-of-type {
  margin-top: 0;
}
.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
  margin-bottom: 0.5rem;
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
.object-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
}
.object-btn {
  background: #fff;
  border: 1px solid #aaa;
  padding: 0.25rem;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  transition: all 0.2s ease;
}
.object-btn:hover {
  background: #eee;
}
.object-btn.active {
  border-color: #333;
  outline: 2px solid #333;
  outline-offset: 1px;
}
.object-image {
  width: 64px;
  height: 64px;
}
.object-name {
  font-size: 0.6rem;
  text-align: center;
  word-break: break-word;
  max-width: 70px;
}
</style>