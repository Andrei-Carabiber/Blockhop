<script>

const WIDTH = 256;
const HEIGHT = 14;
const CELL = 6;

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
    mode: { type: String, default: "world" }, // "world" or "object"

    objects: { type: Array, default: () => [] },
    selectedObject: { type: Object, default: () => ({}) },
  },

  emits: [
    "update:tiles", 
    "remove-tile",
    "add-object", 
    "delete-object"],

  data() {
    return {
      canvasWidth: WIDTH * CELL,
      canvasHeight: HEIGHT * CELL
    };
  },

  watch: {
    tiles: {
      deep: true,
      handler() {
        this.$nextTick(this.drawCanvas);
      },
    },
    objects: {
      deep: true,
      handler() {
        this.$nextTick(this.drawCanvas);
      },
    },
  },

  mounted() {
    this.$nextTick(this.drawCanvas);
  },

  methods: {
    gidAt(x, y) {
      const tiles = this.tiles;
      if (!isValidTiles(tiles)) {
        return 0;
      }
      const row = tiles[y];
      const v = row[x];
      return typeof v === "number" ? v : 0;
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

      ctx.clearRect(0, 0, el.width, el.height);

      // Draw the world layer.
      for (let y = 0; y < HEIGHT; y++) {
        for (let x = 0; x < WIDTH; x++) {
          const g = this.gidAt(x, y);
          if (g === 0) {
            ctx.fillStyle = "#1e1e1e";
          } else {
            const t = Math.min(255, 80 + (g % 12) * 12);
            ctx.fillStyle = `rgb(${t}, ${120 + (g % 7) * 10}, ${90})`;
          }
          ctx.fillRect(x * CELL, y * CELL, CELL, CELL);
        }
      }

      // Draw the object layer.
      if (this.objects) {
        for (const obj of Object.values(this.objects)) {
          ctx.beginPath();
          
          ctx.arc(
            obj.x * CELL + CELL / 2, 
            obj.y * CELL + CELL / 2, 
            CELL / 3, 
            0, 
            2 * Math.PI
          );
          ctx.fillStyle = obj.type === "coin" ? "gold" : "cyan";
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

      if (this.mode === "object") {
        if (!this.selectedObject) {
          this.$emit("delete-object", { x: tx, y: ty });
        } else {
          this.$emit("add-object", { x: tx, y: ty, object: this.selectedObject });
        }
      }

      if (this.mode === "world") {
        if (this.selectedWorldGid === 0) {
          this.$emit("remove-tile", { x: tx, y: ty });
        } else {
          this.$emit("update:tiles", {x: tx, y: ty, gid: this.selectedWorldGid});
        }
      }
    },
  },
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
  border: 1px solid #ccc;
}
.map-canvas {
  display: block;
  cursor: crosshair;
  touch-action: none;
}
</style>