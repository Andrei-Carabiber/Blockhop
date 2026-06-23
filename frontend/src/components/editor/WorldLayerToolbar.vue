<script>
import {
  canonicalGidForTerrainOffset,
  terrainGidForThemeOffset,
} from "../levelPlayer/mechanics/themeTiles.js";

// UI for selecting terrain tiles
// Terrain tile offsets within each 28-tile theme block (0-based offset from theme base frame).
// Each theme's tiles start at a different base frame in spritesheet-tiles-double.png.
// GID = base_frame + offset + 1  (Tiled GIDs are 1-indexed)
const TERRAIN_OFFSETS = [
  { offset: 7,  key: "top"       },
  { offset: 8,  key: "topLeft"  },
  { offset: 9,  key: "topRight" },
  { offset: 5,  key: "left"      },
  { offset: 6,  key: "right"     },
  { offset: 4,  key: "center"    },
  { offset: 1,  key: "bottom"    },
  { offset: 2,  key: "botLeft"  },
  { offset: 3,  key: "botRight" },
  { offset: 0,  key: "block"     },
  { offset: 15, key: "hLeft"    },
  { offset: 16, key: "hMid"     },
  { offset: 19, key: "hRight"   },
];

const FUNCTIONAL_TILES = [
  { gid: 31,  key: "semisolid" },  // bridge
  { gid: 127, key: "damage" },     // spikes
];

const TILESET_IMAGE   = "/assets/tiles.png";
const TILESET_COLUMNS = 18;
const TILE_SIZE       = 128;   
const TILE_STEP       = 129;   
const TILE_MARGIN     = 0;     
const SHEET_W = TILESET_COLUMNS * TILE_STEP - 1;
const SHEET_H = SHEET_W;

export default {
  name: "WorldLayerToolbar",

  props: {
    selectedGid: { type: Number, default: 0},
    hasUnsavedChanges: { type: Boolean, default: false },
    theme: { type: String, default: "GROUND" },
  },

  emits: ["selected-gid", "save", "discard"],

  computed: {
    //build the full tile list for the current theme
    availableTiles() {
      const terrain = TERRAIN_OFFSETS.map(({ offset, key }) => ({
        gid: canonicalGidForTerrainOffset(offset),
        displayGid: terrainGidForThemeOffset(offset, this.theme),
        key,
      }));

      return [
        { gid: 0, displayGid: 0, key: "erase" },
        ...terrain,
        ...FUNCTIONAL_TILES.map(tile => ({ ...tile, displayGid: tile.gid })),
      ];
    },
    themeLabel() {
      return this.$t(`editor.theme${this.theme.charAt(0) + this.theme.slice(1).toLowerCase()}`);
    }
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
        backgroundSize:    `${bgW}px ${bgH}px`,
        backgroundRepeat: 'no-repeat'
      };
    }
  }
}
</script>

<template>
  <div class="glass-div p-4 flex-1 rounded-lg">
    <h3 class="font-semibold">{{ $t('worldLayer.worldLayer') }}</h3>
    <p class="theme-label">{{ $t('worldLayer.theme') }}: {{ themeLabel }}</p>
    <div class="btn-list my-4">
      <button type="button" class="btn-text" :disabled="!hasUnsavedChanges" @click="$emit('save')">{{ $t('editor.save') }}</button>
      <button type="button" class="btn-text" :disabled="!hasUnsavedChanges" @click="$emit('discard')">{{ $t('editor.discard') }}</button>
    </div>
    <div class="tiles-buttons">
      <div v-for="tile in availableTiles" :key="tile.gid"
        class="btn-tile"
        :class="{ active: selectedGid === tile.gid, erase: tile.gid === 0 }" 
        @click="selectTile(tile.gid)">
        <div v-if="tile.gid !== 0" class="tile-image" :style="getTileBackgroundStyle(tile.displayGid)"></div>
        <span class="tile-name">{{ $t(`worldLayer.${tile.key}`) }}</span>
      </div>
    </div>
  </div>

</template>

<style scoped>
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

.tile-image {
  width: 32px;
  height: 32px;
}

.tile-name {
  font-size: 0.8rem;
  text-align: center;
}

</style>
