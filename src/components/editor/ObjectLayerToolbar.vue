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
const TILESET_IMAGE   = "/assets/tiles.png";
const TILESET_COLUMNS = 18;
const TILE_SIZE       = 128;
const TILE_STEP       = 129;  
const TILE_MARGIN     = 0;
const SHEET_W         = TILESET_COLUMNS * TILE_STEP; //2322
const SHEET_H         = SHEET_W;

//Maps each object type string to its 0-based frame index in the new spritesheet.
//Enemy frames are placeholders (no sprite in the sheet)
const OBJECT_GID_MAP = {
  SPAWN:        50,   
  COIN_BRONZE:  34,   
  COIN_SILVER:  38,   
  COIN_GOLD:    36,   
  ENEMY_SLIME:  63,
  ENEMY_SNAIL:  64,
  DECORATION:   31,   // bush
  DECORATION_2: 45,  // grass purple
  DECORATION_3: 32,   // cactus
  BOX:          8,    // block_coin
  EXIT:         43,   // door_open
};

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
    // checks for existence of sprite for given object in sheet
    hasSprite(objectType) {
      return OBJECT_GID_MAP[objectType] !== null &&
             OBJECT_GID_MAP[objectType] !== undefined;
    },
    getObjectBackgroundStyle(objectType) {
      const gid = OBJECT_GID_MAP[objectType];
      if (!gid) return {};

    
      const col = gid % TILESET_COLUMNS;
      const row = Math.floor(gid / TILESET_COLUMNS);

    
      const displaySize = 32;
       const scale   = displaySize / TILE_SIZE;
      const fullWidth = Math.round(SHEET_W * scale) ;
      const fullHeight = Math.round(SHEET_H * scale);

      const offsetX = Math.round((TILE_MARGIN + col * TILE_STEP) * scale);
      const offsetY = Math.round((TILE_MARGIN + row * TILE_STEP) * scale);

      return {
        backgroundImage: `url('${TILESET_IMAGE}')`,
        backgroundPosition: `-${offsetX}px -${offsetY}px`,
        backgroundSize: `${fullWidth}px ${fullHeight}px`,
        backgroundRepeat: 'no-repeat'
      };
    },
    placeholderColor(objectType) {
      const colors = {
        ENEMY_SLIME: "#4caf50",
        ENEMY_SNAIL: "#ff9800",
      };
      return colors[objectType] ?? "#888";
    },
    objectName(objectType) {
      return objectType
        .replace(/_/g, " ")
        .toLowerCase()
        .replace(/\b\w/g, c => c.toUpperCase());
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
      <button 
        v-for="tool in tools" 
        :key="tool" 
        type="button" 
        class="type-btn rounded-lg ease-in duration-200"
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
      class="object-btn rounded-lg ease-in duration-200"
      :class="{ active: selectedType === objectType, disabled: isObjectDisabled(objectType) }"
       @click="select(objectType)"
       >
        <div 
        v-if="hasSprite(objectType)"
        class="object-image" 
        :style="getObjectBackgroundStyle(objectType)"></div>
        <div
          v-else
          class="object-image placeholder-icon"
          :style="{ backgroundColor: placeholderColor(objectType) }"
        ></div>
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
.placeholder-icon {
  border-radius: 4px;
  opacity: 0.85;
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
