<script>
// UI for selecting terrain tiles
export default {
  name: "WorldLayerToolbar",

  props: {
    canUndo: { type: Boolean, default: false },
    canRedo: { type: Boolean, default: false }
  },

  emits: ["gid-selected", "undo", "redo"],

  data() {
    return {
      tilesetConfig: {
        image: "/assets/tiles.png",
        tileWidth: 128,
        tileHeight: 128,
        columns: 10 // from tileset in map1.json
      },
      availableTiles: [
        { gid: 0, name: "Erase" },
        { gid: 1, name: "Ground 1" },
        { gid: 2, name: "Ground 2" },
        { gid: 3, name: "Ground 3" },
        { gid: 4, name: "Ground 4" },
        { gid: 5, name: "Ground 5" },
        { gid: 6, name: "Ground 6" },
        { gid: 7, name: "Ground 7" },
        { gid: 11, name: "Ground 8" },
        { gid: 12, name: "Ground 9" },
        { gid: 13, name: "Ground 10" },
        { gid: 14, name: "Ground 11" },
        { gid: 15, name: "Ground 12" },
        { gid: 16, name: "Ground 13" },
        { gid: 33, name: "Ground 14" },
        { gid: 51, name: "Ground 15" },
        { gid: 52, name: "Ground 16" },
        { gid: 53, name: "Ground 17" },
        { gid: 10, name: "Semisolid" },
        { gid: 61, name: "Damage" }
      ]
    }
  },

  methods: {
    selectTile(gid) {
      this.$emit("gid-selected", gid);
    },
    getTileBackgroundStyle(gid) {
      if (gid === 0) return {}; // erase

      const tileIndex = gid - 1; // gid is 1-indexed
      const col = tileIndex % this.tilesetConfig.columns;
      const row = Math.floor(tileIndex / this.tilesetConfig.columns);

      const offsetX = col * this.tilesetConfig.tileWidth;
      const offsetY = row * this.tilesetConfig.tileHeight;

      return {
        backgroundImage: `url('${this.tilesetConfig.image}')`,
        backgroundPosition: `-${offsetX}px -${offsetY}px`,
        backgroundSize: '1280px 2560px', // Full tileset size from map1.json
        backgroundRepeat: 'no-repeat'
      };
    }
  }
}
</script>

<template>
  <div class="world-layer-toolbar rounded-lg">
    <h3 class="font-semibold"> World Layer Toolbar </h3>
    <div class="tiles-buttons">
      <div v-for="tile in availableTiles" :key="tile.gid"
        class="tile-btn justify-center rounded-lg hover:bg-gray-200 ease-in duration-200" @click="selectTile(tile.gid)">
        <div v-if="tile.gid !== 0" class="tile-image" :style="getTileBackgroundStyle(tile.gid)"></div>
        <span class="tile-name">{{ tile.name }}</span>
      </div>  
    </div>
    
    <div class="history-buttons">
      <button :disabled="!canUndo" class="undo-btn justify-center rounded-lg hover:bg-gray-200 ease-in duration-200" @click="$emit('undo')"> Undo </button>
      <button :disabled ="!canRedo" class="redo-btn justify-center rounded-lg hover:bg-gray-200 ease-in duration-200" @click="$emit('redo')"> Redo </button>
    </div>
  </div>

</template>

<style scoped>
.world-layer-toolbar {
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

.tiles-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.history-buttons {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
}

.tile-btn, .undo-btn, .redo-btn {
  background: #fff;
  border: 1px solid #aaa;
  padding: 0.5rem;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 5rem;
}

.tile-btn:hover, .undo-btn:hover:not(:disabled), .redo-btn:hover:not(:disabled) {
  background: #e0e0e0;
}

.undo-btn:disabled, .redo-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.tile-image {
  width: 32px;
  height: 32px;
}

.tile-name {
  font-size: 0.8rem;
  text-align: center;
}
</style>