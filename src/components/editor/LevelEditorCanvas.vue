<script>
import { DEFAULT_THEME, THEMES } from "../levelPlayer/mechanics/themes.js";

const WIDTH  = 256;
const HEIGHT = 14;
const CELL   = 75;
// spritesheet-tiles-double.png: 18 columns, margin=1, spacing=1, tile=128×128
const TILESET_IMAGE   = "/assets/tiles.png";
const TILESET_COLUMNS = 18;
const TILE_SIZE       = 128;   
const TILE_STEP       = 129;   //1px spacing between tiles
const TILE_MARGIN     = 0;     

const SNAIL_TILESET_IMAGE = '/assets/enemies/snail.png';
const SLIME_TILESET_IMAGE = '/assets/enemies/slime_normal.png';
const ENEMY_TILESET_COLUMNS = 2;
const ENEMY_SHEET_W = ENEMY_TILESET_COLUMNS * TILE_STEP;
const ENEMY_SHEET_H = ENEMY_SHEET_W;

const OBJECT_FRAME_MAP = {
  SPAWN: 50,
  COIN_BRONZE: 34,
  COIN_SILVER: 38,
  COIN_GOLD: 36,
  ENEMY_SLIME: 1,
  ENEMY_SNAIL: 3,
  DECORATION: 31,
  DECORATION_2: 45,
  DECORATION_3: 32,
  BOX: 8,
  EXIT: 43,
};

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
    checkpoints: { type: Array, default: () => [] },
  },

  emits: [
    "update:tiles",
    "remove-tile",
    "add-object",
    "delete-object",
    "edit-object",
    "add-checkpoint",
    "delete-checkpoint"],

  data() {
    return {
      canvasWidth: WIDTH * CELL,
      canvasHeight: HEIGHT * CELL,
      tilesetImage: null,
      tilesetLoaded: false,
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
    checkpoints: {
      deep: true,
      handler() {
        this.drawCanvas();
      },
    },
    theme() {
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
      if (this.tilesetImage) {
        return;
      }

      const img = new Image();
      const snailImg = new Image();
      const slimeImg = new Image();
      this.tilesetImage = img;
      this.snailTilesetImage = snailImg;
      this.slimeTilesetImage = slimeImg;

      img.onload = () => {
        this.tilesetLoaded = true;
        this.drawCanvas();        
      };
      img.onerror = () => {
        console.error("[LevelEditorCanvas] Failed to load tileset:", TILESET_IMAGE);
      };
      snailImg.onload = () => {
        this.tilesetLoaded = true;
        this.drawCanvas();        
      };
      snailImg.onerror = () => {
        console.error("[LevelEditorCanvas] Failed to load tileset:", TILESET_IMAGE);
      };
      slimeImg.onload = () => {
        this.tilesetLoaded = true;
        this.drawCanvas();        
      };
      slimeImg.onerror = () => {
        console.error("[LevelEditorCanvas] Failed to load tileset:", TILESET_IMAGE);
      };

      img.src = TILESET_IMAGE;
      snailImg.src = SNAIL_TILESET_IMAGE;
      slimeImg.src = SLIME_TILESET_IMAGE;
    },

    drawTilesetFrame(ctx, frame, x, y) {
      if (!this.tilesetImage || !this.tilesetLoaded) return;

      const isEnemy = frame == 1 || frame == 3;
      const columns = isEnemy ? ENEMY_TILESET_COLUMNS : TILESET_COLUMNS;

      const col = frame % columns;
      const row = Math.floor(frame / columns);
      const srcX = TILE_MARGIN + col * TILE_STEP;
      const srcY = TILE_MARGIN + row * TILE_STEP;

      const tileset_image = frame == 1 ? this.slimeTilesetImage : frame == 3 ? this.snailTilesetImage : this.tilesetImage;
      
      ctx.drawImage(
        tileset_image,
        srcX,
        srcY,
        TILE_SIZE,
        TILE_SIZE,
        x * CELL,
        y * CELL,
        CELL,
        CELL
      );
    },

    // Draw a single tile from the new spritesheet onto the canvas.
    // Source origin for frame N:
    //   srcX = TILE_MARGIN + (N % COLUMNS) * TILE_STEP
    //   srcY = TILE_MARGIN + floor(N / COLUMNS) * TILE_STEP
    drawTile(ctx, gid, x, y) {
      if (gid === 0) return;

      const theme = THEMES[this.theme] ?? DEFAULT_THEME;
      const base = DEFAULT_THEME.tileset_index;
      const frame = gid - 1;
      const themedFrame = frame >= base && frame <= base + 27
        ? frame + theme.tileset_index - base
        : frame;

      this.drawTilesetFrame(ctx, themedFrame, x, y);
    },

    drawObject(ctx, obj) {
      const frame = OBJECT_FRAME_MAP[obj.type];
      if (frame !== undefined) {
        this.drawTilesetFrame(ctx, frame, obj.x, obj.y);
        return;
      }

      this.drawObjectPlaceholder(ctx, obj);
    },

    drawObjectPlaceholder(ctx, obj) {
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
       if (!this.tilesetLoaded) {
        this.loadTilesetImage();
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
          this.drawObject(ctx, obj);
        }
      }

      // Draw checkpoints (little green flags).
      if (this.checkpoints && this.checkpoints.length > 0) {
        for (const cp of this.checkpoints) {
          const cx = cp.x * CELL + CELL / 2;
          const cy = cp.y * CELL + CELL / 2;
          ctx.fillStyle = "#55ff55";
          ctx.strokeStyle = "#0a4d0a";
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.moveTo(cx - CELL / 4, cy - CELL / 3);
          ctx.lineTo(cx + CELL / 3, cy - CELL / 6);
          ctx.lineTo(cx - CELL / 4, cy);
          ctx.closePath();
          ctx.fill();
          ctx.stroke();
          ctx.beginPath();
          ctx.moveTo(cx - CELL / 4, cy - CELL / 3);
          ctx.lineTo(cx - CELL / 4, cy + CELL / 3);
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
        const existingCheckpoint = this.checkpoints.find(c => c.x === tx && c.y === ty);

        if (this.selectedObject === "Erase") {
          if (existingObject) {
            const op = { kind: "object.remove", x: tx, y: ty, prevObject: { ...existingObject } };
            this.$emit("delete-object", { x: tx, y: ty}, op);
          } else if (existingCheckpoint) {
            const op = { kind: "checkpoint.remove", x: tx, y: ty };
            this.$emit("delete-checkpoint", { x: tx, y: ty }, op);
          }
        }
        else if (this.selectedObject === "Edit") {
          if (existingObject) this.$emit("edit-object", existingObject);
        }
        else if (this.selectedObject === "CHECKPOINT") {
          if (existingObject || existingCheckpoint) return;
          if (this.gidAt(tx, ty) !== 0) return;
          const op = { kind: "checkpoint.add", x: tx, y: ty };
          this.$emit("add-checkpoint", { x: tx, y: ty }, op);
        }
        else {
          if (existingObject || existingCheckpoint) return;
          if (this.gidAt(tx, ty) !== 0) return;
          const op = { kind: "object.add", x: tx, y: ty, nextObject: this.selectedObject };
          this.$emit("add-object", { x: tx, y: ty, object: this.selectedObject }, op);
        }
      }
      else if (this.mode === "WorldLayer") {
        const prevGid = this.gidAt(tx, ty);

        if (this.selectedWorldGid === 0) {
          if (prevGid != 0) {
            const op = { kind: "world.clear", x: tx, y: ty, prevGid: prevGid };
            this.$emit("remove-tile", { x: tx, y: ty }, op);
          }
        } else {
          if (this.objects.find(o => o.x === tx && o.y === ty)) return;
          if (this.checkpoints.find(c => c.x === tx && c.y === ty)) return;

          if (prevGid !== this.selectedWorldGid) {
            const op = { kind: "world.set", x: tx, y: ty, prevGid: prevGid, nextGid: this.selectedWorldGid };
            this.$emit("update:tiles", { x: tx, y: ty, gid: this.selectedWorldGid }, op);
          }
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
  height: 15rem;
}
</style>
