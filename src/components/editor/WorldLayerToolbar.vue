<script>
import { DEFAULT_THEME, THEMES } from '../levelPlayer/mechanics/themes';

// UI for selecting terrain tiles
// Terrain tile offsets within each 28-tile theme block (0-based offset from theme base frame).
// Each theme's tiles start at a different base frame in spritesheet-tiles-double.png.
// GID = base_frame + offset + 1  (Tiled GIDs are 1-indexed)
const TERRAIN_OFFSETS = [
  { offset: 7,  name: "Top"       },
  { offset: 8,  name: "Top Left"  },
  { offset: 9,  name: "Top Right" },
  { offset: 5,  name: "Left"      },
  { offset: 6,  name: "Right"     },
  { offset: 4,  name: "Center"    },
  { offset: 1,  name: "Bottom"    },
  { offset: 2,  name: "Bot Left"  },
  { offset: 3,  name: "Bot Right" },
  { offset: 0,  name: "Block"     },
  { offset: 15, name: "H Left"    },
  { offset: 16, name: "H Mid"     },
  { offset: 19, name: "H Right"   },
];

const FUNCTIONAL_TILES = [
  { gid: 31,  name: "Semisolid" },  // bridge
  { gid: 127, name: "Damage" },     // spikes
];


const TILESET_IMAGE   = "/assets/tiles.png";
const TILESET_COLUMNS = 18;
const TILE_SIZE       = 128;   
const TILE_STEP       = 129;   
const TILE_MARGIN     = 0;     
// Full rendered size of the spritesheet (used for background-size).
const SHEET_W = TILESET_COLUMNS * TILE_STEP - 1; // 2322
const SHEET_H = SHEET_W;

export default {
  name: "WorldLayerToolbar",

  props: {
    selectedGid: { type: Number, default: 0},
    hasUnsavedChanges: { type: Boolean, default: false },
    theme: { type: String, default: "GROUND" },
  },

  emits: ["update:selected-gid", "save", "discard"],

  computed: {
    //build the full tile list for the current theme
    availableTiles() {
      const base = (THEMES[this.theme] ?? DEFAULT_THEME).tileset_index;
      const terrain = TERRAIN_OFFSETS.map(({ offset, name }) => ({
        gid:  base + offset + 1,   // 1-indexed GID
        name,
      }));

      return [
        { gid: 0, name: "Erase" },
        ...terrain,
        ...FUNCTIONAL_TILES,
      ];
    },
  },

  methods: {
    selectTile(gid) {
      this.$emit("selected-gid", gid);
    },
    getTileBackgroundStyle(gid) {
      if (!gid ||gid === 0) return {}; // erase

      const tileIndex = gid - 1; // gid is 1-indexed
      const col = tileIndex % TILESET_COLUMNS;
      const row = Math.floor(tileIndex / TILESET_COLUMNS);


      const displaySize = 32;
      const scale   = displaySize / TILE_SIZE;

      const srcX   = TILE_MARGIN + col * TILE_STEP;
      const srcY   = TILE_MARGIN + row * TILE_STEP;

      const bgX    = -Math.round(srcX * scale);
      const bgY    = -Math.round(srcY * scale);
      const bgW    = Math.round(SHEET_W * scale);
      const bgH    = Math.round(SHEET_H * scale);
      

      return {
        backgroundImage: `url('${TILESET_IMAGE}')`,
        backgroundPosition: `${bgX}px ${bgY}px`,
        backgroundSize:    `${bgW}px ${bgH}px`, // Full tileset size from map1.json
        backgroundRepeat: 'no-repeat'
      };
    }
  }
}
</script>

<template>
  <div class="world-layer-toolbar rounded-lg">
    <h3 class="font-semibold"> World Layer Toolbar </h3>
     <p class="theme-label">Theme: {{ theme }}</p>
    <div class="save-actions">
      <button type="button" class="btn-save" :disabled="!hasUnsavedChanges" @click="$emit('save')">Save</button>
      <button type="button" class="btn-discard" :disabled="!hasUnsavedChanges" @click="$emit('discard')">Discard</button>
    </div>
    <div class="tiles-buttons">
      <div v-for="tile in availableTiles" :key="tile.gid"
        class="tile-btn justify-center rounded-lg ease-in duration-200"
        :class="{ active: selectedGid === tile.gid, erase: tile.gid === 0 }" 
        @click="selectTile(tile.gid)">
        <div v-if="tile.gid !== 0" class="tile-image" :style="getTileBackgroundStyle(tile.gid)"></div>
        <span class="tile-name">{{ tile.name }}</span>
      </div>
    </div>
  </div>

</template>

<style scoped>
.world-layer-toolbar {
  border: 1px solid #ccc;
  padding: 1rem;
  flex: 1;
}

h3 {
  margin: 0 0 0.25rem 0;
  font-size: 1.2rem;
  font-weight: 600;
}

.theme-label {
  font-size: 0.75rem;
  color: #888;
  margin: 0 0 1rem 0;
}

.tiles-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.tile-btn {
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

.tile-btn:hover {
  background: #e0e0e0;
}

.dark .tile-btn:hover {
  background: #e6e6e69e;
}
.tile-btn.active:not(.erase) {
  background-color: #c5c5c5c5;
}
.dark .tile-btn.active:not(.erase) {
  background-color: #d1d1d1c5;
}


.tile-image {
  width: 32px;
  height: 32px;
}

.tile-name {
  font-size: 0.8rem;
  text-align: center;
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