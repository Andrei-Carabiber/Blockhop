<script>
import { THEMES, DEFAULT_THEME } from "../levelPlayer/mechanics/themes.js";


const WIDTH = 256;
const HEIGHT = 14;
const CELL = 16;
const TILESET_TILE_SIZE = 128;
const TILESET_COLUMNS = 10;

function isValidTiles(grid) {
  if(!Array.isArray(grid) || grid.length !== HEIGHT) {
    return false;
  }
  for (let y = 0; y < HEIGHT; y++) {
    if(!Array.isArray(grid[y]) || grid[y].length !== WIDTH) {
      return false;
    }
  }
  return true;
}

export default {
  name: "LevelEditorCanvas",

  props: {
    tiles: { type: Array, required: true },
    selectedWorldGid: { type: Number, default: 1 },
    mode: { type: String, default: "WorldLayer" }, // "WorldLayer" or "ObjectLayer"
    theme: {type: String, default: "GROUND"},
    objects: { type: Array, default: () => [] },
    selectedObject: { type: String, default: "" },
  },

  emits: [
    "update:tiles", 
    "remove-tile",
    "add-object", 
    "delete-object",
    "edit-object"],

  data() {
    return {
      canvasWidth: WIDTH * CELL,
      canvasHeight: HEIGHT * CELL,
      tilesetImage: null,
      tilesetKey: ""
    };
  },

  watch: {
    tiles: {
      deep: true,
      handler() {
        this.drawCanvas();
      },
    },
    objects: {
      deep: true,
      handler() {
        this.drawCanvas();
      },
    },
    theme() {
      this.loadTilesetImage();
      this.drawCanvas();
    },
  },

  mounted() {
    this.$nextTick(() => {
      this.loadTilesetImage();
      this.drawCanvas();
    });
  },

  methods: {
    gidAt(x, y) {
      if (!isValidTiles(this.tiles)) return 0;
      return this.tiles[y][x] || 0;
    },

    loadTilesetImage() {
      const assets = THEMES[this.theme] ?? DEFAULT_THEME;

      if (this.tilesetKey === assets.tiles && this.tilesetImage) {
        return;
      }

      const img = new Image();
      this.tilesetKey = assets.tiles;
      this.tilesetImage = img;

      img.onload = () => {
        if (this.tilesetKey === assets.tiles) {
          this.drawCanvas();
        }
      };

      img.src = `/assets/${assets.tiles}.png`;
    },

    drawTile(ctx, gid, x, y) {
      if (gid === 0) return;

      const assets = THEMES[this.theme] ?? DEFAULT_THEME;

      if (this.tilesetKey !== assets.tiles) {
        this.loadTilesetImage();
      }

      if (!this.tilesetImage || !this.tilesetImage.complete) {
        return;
      }

      const tileIndex = gid - 1;
      const sourceX = (tileIndex % TILESET_COLUMNS) * TILESET_TILE_SIZE;
      const sourceY = Math.floor(tileIndex / TILESET_COLUMNS) * TILESET_TILE_SIZE;

      ctx.drawImage(
        this.tilesetImage,
        sourceX,
        sourceY,
        TILESET_TILE_SIZE,
        TILESET_TILE_SIZE,
        x * CELL,
        y * CELL,
        CELL,
        CELL
      );
    },


    drawCanvas() {
      const el = this.$refs.canvasRef;
      if (!el) {
        return;
      }
      const ctx = el.getContext("2d");
      if (!ctx) {
        return;
      }

      // Clear the canvas.
      ctx.clearRect(0, 0, el.width, el.height);

      // Draw the world layer.
      for (let y = 0; y < HEIGHT; y++) {
        for (let x = 0; x < WIDTH; x++) {
          const g = this.gidAt(x, y);
          ctx.fillStyle = "#1e1e1e";
          ctx.fillRect(x * CELL, y * CELL, CELL, CELL);
          this.drawTile(ctx, g, x, y);

          ctx.strokeStyle = "#333";
          ctx.lineWidth = 0.5;
          ctx.strokeRect(x * CELL, y * CELL, CELL, CELL);
        }
      }

      // Draw the object layer.
      if (this.objects && this.objects.length > 0) {
        for (const obj of this.objects) {
          ctx.beginPath();
          
          ctx.arc(
            obj.x * CELL + CELL / 2, 
            obj.y * CELL + CELL / 2, 
            CELL / 3, 
            0, 
            2 * Math.PI
          );


          if (obj.type && obj.type.includes("COIN")) {
            if (obj.type.includes("GOLD")) {
              ctx.fillStyle = "#FFD700";
            }
            else if (obj.type.includes("SILVER")) {
              ctx.fillStyle = "#C0C0C0";
            }
            else {
              ctx.fillStyle = "#CD7F32"; 
            }
          }
          else {
            ctx.fillStyle = "#00FFFF";
          }


          ctx.fill();
          ctx.strokeStyle = "#fff";
          ctx.stroke();
        }
      }

      ctx.strokeStyle = "#333";
      ctx.lineWidth = 1;
      ctx.strokeRect(0, 0, WIDTH * CELL, HEIGHT * CELL);
    },

    onCanvasPointerDown(event) {
      const el = this.$refs.canvasRef;
      if (!el) {
        return;
      }

      const rect = el.getBoundingClientRect();
      const scaleX = el.width / rect.width;
      const scaleY = el.height / rect.height;

      const px = (event.clientX - rect.left) * scaleX;
      const py = (event.clientY - rect.top) * scaleY;

      const tx = Math.floor(px / CELL);
      const ty = Math.floor(py / CELL);

      if (tx < 0 || tx >= WIDTH || ty < 0 || ty >= HEIGHT) {
        return;
      }

      if (this.mode === "ObjectLayer") {
        const existingObject = this.objects.find(o => o.x === tx && o.y === ty);

        if (this.selectedObject === "ERASE") {
          if (existingObject) this.$emit("delete-object", { x: tx, y: ty });
        }
        else if (this.selectedObject === "EDIT") {
          if (existingObject) this.$emit("edit-object", existingObject);
        }
        else {
          if (this.gidAt(tx, ty) !== 0) return;
          this.$emit("add-object", { x: tx, y: ty, object: this.selectedObject });
        }
      }
      else if (this.mode === "WorldLayer") {
        if (this.selectedWorldGid === 0) {
          this.$emit("remove-tile", { x: tx, y: ty });
        } else {
          if (this.objects.find(o => o.x === tx && o.y === ty)) return;
          this.$emit("update:tiles", {x: tx, y: ty, gid: this.selectedWorldGid});
        }
      }
    }
  }
};
</script>

<template>
  <div class="world-layer-editor">
    <div class="scroll">
      <canvas
        ref="canvasRef"
        :width="canvasWidth"
        :height="canvasHeight"
        class="map-canvas"
        @pointerdown="onCanvasPointerDown"
      />
    </div>
  </div>
</template>

<style scoped>
.world-layer-editor {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}
.scroll {
  overflow: auto;
  max-width: 100%;
  border: 2px solid #555;
}
.map-canvas {
  display: block;
  cursor: crosshair;
  touch-action: none;
}
</style>