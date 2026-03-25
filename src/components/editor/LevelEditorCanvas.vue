<script>

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? "http://localhost:8080";

const WIDTH = 256;
const HEIGHT = 14;
const CELL = 6;

async function parseJsonResponse(response, fallbackMessage) {
  if(!response.ok) {
    const text = await response.text();
    const error = new Error(text || fallbackMessage);
    error.status = response.status;
    throw error;
  }
  return response.json();
}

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
    levelId: { type: String, required: true },
    /** int[14][256] tiles[y][x]. If absent or invalid shape, GET world-layer on mount. */
    tiles: { type: Array },
    selectedWorldGid: { type: Number, default: 1 },
    mode: { type: String, default: "world" },
  },

  emits: ["update:tiles", "world-error"],

  data() {
    return {
      canvasWidth: WIDTH * CELL,
      canvasHeight: HEIGHT * CELL,
      worldError: "",
      loadingWorld: false,
    };
  },

  watch: {
    tiles: {
      deep: true,
      handler() {
        this.$nextTick(this.drawWorldLayer);
      },
    },
    levelId() {
      this.ensureTilesLoaded();
    },
  },

  mounted() {
    this.ensureTilesLoaded();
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

    drawWorldLayer() {
      const el = this.$refs.canvasRef;
      if (!el) {
        return;
      }
      const ctx = el.getContext("2d");
      if (!ctx) {
        return;
      }

      ctx.clearRect(0, 0, el.width, el.height);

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

      ctx.strokeStyle = "#333";
      ctx.lineWidth = 1;
      ctx.strokeRect(0, 0, WIDTH * CELL, HEIGHT * CELL);
    },

    async ensureTilesLoaded() {
      if (isValidTiles(this.tiles)) {
        this.$nextTick(this.drawWorldLayer);
        return;
      }

      this.loadingWorld = true;
      this.worldError = "";
      try {
        const res = await fetch(
          `${BACKEND_URL}/levels/${this.levelId}/world-layer`,
          { credentials: "include" },
        );
        const dto = await parseJsonResponse(res, "Failed to load world layer");
        this.$emit("update:tiles", dto.tiles);
        this.$nextTick(this.drawWorldLayer);
      } catch (e) {
        this.worldError =
          e instanceof Error ? e.message : "Failed to load world layer";
        this.$emit("world-error", e);
      } finally {
        this.loadingWorld = false;
      }
    },

    async onCanvasPointerDown(event) {
      if (this.mode !== "world") {
        return;
      }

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

      this.worldError = "";
      const authJsonFetch = {
        credentials: "include",
        headers: { "Content-Type": "application/json" },
      };

      try {
        let dto;
        if (this.selectedWorldGid === 0) {
          const res = await fetch(
            `${BACKEND_URL}/levels/${this.levelId}/world-layer/tile`,
            {
              method: "DELETE",
              ...authJsonFetch,
              body: JSON.stringify({ x: tx, y: ty }),
            },
          );
          dto = await parseJsonResponse(res, "Failed to clear tile");
        } else {
          const res = await fetch(
            `${BACKEND_URL}/levels/${this.levelId}/world-layer/tile`,
            {
              method: "PATCH",
              ...authJsonFetch,
              body: JSON.stringify({
                gid: this.selectedWorldGid,
                pos: { x: tx, y: ty },
              }),
            },
          );
          dto = await parseJsonResponse(res, "Failed to update tile");
        }
        this.$emit("update:tiles", dto.tiles);
      } catch (e) {
        this.worldError =
          e instanceof Error ? e.message : "World layer request failed";
        this.$emit("world-error", e);
      }
    },
  },
};
</script>

<template>
  <div class="world-layer-editor">
    <p v-if="loadingWorld" class="muted">Loading world layer…</p>
    <p v-if="worldError !== ''" class="error" role="alert">
      {{ worldError }}
    </p>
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
.error {
  margin: 0;
  font-size: 0.85rem;
  color: #a00;
}
.muted {
  margin: 0;
  font-size: 0.85rem;
  color: #666;
}
</style>