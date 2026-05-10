<script>

// Import components.
import LevelEditorCanvas from '@/components/editor/LevelEditorCanvas.vue'
import WorldLayerToolbar from '@/components/editor/WorldLayerToolbar.vue'
import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'
import ObjectPropertyPanel from '@/components/editor/ObjectPropertyPanel.vue'

// Import APIs.
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'
import CreatorLevelsApi from '@/services/creatorLevelsApi.js'

// Import the editor history factory (per-session undo/redo stacks).
import { createHistory } from '@/components/editor/editorHistory.js'

// Icons for the editor buttons.
import { PlayIcon, ArrowUturnLeftIcon, ArrowUturnRightIcon } from '@heroicons/vue/24/solid'

const HISTORY_LIMIT = 100;

export default {
  name: "LevelEditorView",

  components: {
    LevelEditorCanvas,
    WorldLayerToolbar,
    ObjectLayerToolbar,
    ObjectPropertyPanel,
    PlayIcon,
    ArrowUturnLeftIcon,
    ArrowUturnRightIcon
  },

  data() {
    return {
      levelId: this.$route.params.levelId,

      // Level data.
      tiles: [],
      objects: [],
      checkpoints: [],
      clearConditionType: "NONE",
      currentTitle: "",
      currentDescription: "",
      currentTheme: "",

      // Current selected tile.
      selectedWorldGid: 0,

      // Current selected object.
      selectedObject: "",

      // Current selected layer.
      mode: "WorldLayer", // "WorldLayer" or "ObjectLayer

      propertyPanelVisible: false,
      editingObject: null,
      isSavingProperties: false,
      propertyError: "",

      errors: [],

      // Reactive mirrors of the (non-reactive) history state, bound to the toolbars.
      canUndo: false,
      canRedo: false
    }
  },

  created() {
    // Per-editor-session history. Kept off `data` so Vue does not proxy the closures.
    this.history = createHistory({ limit: HISTORY_LIMIT });
  },

  async mounted() {
    window.addEventListener("keydown", this.onKeydown);
    await this.handleWorldLayerFetch();
    await this.handleObjectLayerFetch();
    await this.handleLevelMetadataFetch();
  },

  beforeUnmount() {
    window.removeEventListener("keydown", this.onKeydown);
    // Leaving the editor view clears the stacks (per-session requirement).
    this.history.clear();
    this.syncHistoryFlags();
  },

  methods: {

    // ----- HISTORY ----- //

    syncHistoryFlags() {
      this.canUndo = this.history.canUndo();
      this.canRedo = this.history.canRedo();
    },

    pushOp(op) {
      if (!op) return;
      this.history.push(op);
      this.syncHistoryFlags();
    },

    onKeydown(event) {
      // Do not hijack keystrokes when the user is typing in a form field
      // (e.g. the object property panel input).
      const target = event.target;
      if (target && (target.tagName === "INPUT" || target.tagName === "TEXTAREA" || target.isContentEditable)) {
        return;
      }

      // Ctrl on Win/Linux, Cmd on Mac.
      const isMeta = event.ctrlKey || event.metaKey;
      if (!isMeta) return;
      if (event.key.toLowerCase() !== "z") return;

      event.preventDefault();
      if (event.shiftKey) {
        this.handleRedo();
      } else {
        this.handleUndo();
      }
    },

    async handleUndo() {
      const op = this.history.undo();
      this.syncHistoryFlags();
      if (!op) return; // no-op on empty stack
      await this.applyOp(op, /* reverse */ true);
    },

    async handleRedo() {
      const op = this.history.redo();
      this.syncHistoryFlags();
      if (!op) return; // no-op when redo stack is empty
      await this.applyOp(op, /* reverse */ false);
    },

    // Apply an op against the existing editor APIs. Does NOT touch the history.
    async applyOp(op, reverse) {
      try {
        this.errors = [];

        switch (op.kind) {
          case "world.set": {
            // forward: set nextGid. reverse: restore prevGid (or clear if 0).
            if (reverse) {
              if (op.prevGid && op.prevGid !== 0) {
                const r = await WorldLayerApi.updateTileInWorldLayer(this.levelId, op.x, op.y, op.prevGid);
                this.tiles = r.tiles;
              } else {
                const r = await WorldLayerApi.removeTileFromWorldLayer(this.levelId, op.x, op.y);
                this.tiles = r.tiles;
              }
            } else {
              const r = await WorldLayerApi.updateTileInWorldLayer(this.levelId, op.x, op.y, op.nextGid);
              this.tiles = r.tiles;
            }
            break;
          }

          case "world.clear": {
            // forward: remove tile. reverse: restore prevGid.
            if (reverse) {
              const r = await WorldLayerApi.updateTileInWorldLayer(this.levelId, op.x, op.y, op.prevGid);
              this.tiles = r.tiles;
            } else {
              const r = await WorldLayerApi.removeTileFromWorldLayer(this.levelId, op.x, op.y);
              this.tiles = r.tiles;
            }
            break;
          }

          case "object.add": {
            // forward: add nextObject. reverse: remove it.
            if (reverse) {
              await ObjectLayerApi.removeObject(this.levelId, op.x, op.y, op.nextObject);
            } else {
              await ObjectLayerApi.addObject(this.levelId, op.x, op.y, op.nextObject);
            }
            await this.handleObjectLayerFetch();
            break;
          }

          case "object.remove": {
            // forward: remove prevObject. reverse: re-add it (and restore content if any).
            if (reverse) {
              await ObjectLayerApi.addObject(this.levelId, op.x, op.y, op.prevObject.type);
              const prevContent = op.prevObject.content;
              if (prevContent !== undefined && prevContent !== null && prevContent !== "") {
                await ObjectLayerApi.updateObjectProperty(this.levelId, op.x, op.y, prevContent);
              }
            } else {
              await ObjectLayerApi.removeObject(this.levelId, op.x, op.y, op.prevObject.type);
            }
            await this.handleObjectLayerFetch();
            break;
          }

          case "object.update": {
            // forward: write nextContent. reverse: write prevContent.
            const value = reverse ? op.prevContent : op.nextContent;
            await ObjectLayerApi.updateObjectProperty(this.levelId, op.x, op.y, value);
            await this.handleObjectLayerFetch();
            break;
          }

          case "checkpoint.add": {
            if (reverse) {
              await this.persistCheckpoints(this.checkpoints.filter(c => !(c.x === op.x && c.y === op.y)));
            } else {
              await this.persistCheckpoints([...this.checkpoints, { x: op.x, y: op.y }]);
            }
            break;
          }

          case "checkpoint.remove": {
            if (reverse) {
              await this.persistCheckpoints([...this.checkpoints, { x: op.x, y: op.y }]);
            } else {
              await this.persistCheckpoints(this.checkpoints.filter(c => !(c.x === op.x && c.y === op.y)));
            }
            break;
          }

          default:
            // Unknown op kind: ignore so undo/redo cannot throw.
            break;
        }
      } catch (error) {
        console.log("Error applying history op:", error);
        this.errors.push("Error applying history op: " + error.message);
      }
    },

    // ----- WORLD LAYER ----- //

    async handleWorldLayerFetch() {
      try {
        // Clean error messages.
        this.errors = []
        // Fetch the world layer.
        const response = await WorldLayerApi.getWorldLayer(this.levelId);
        this.tiles = response.tiles;
      } catch (error) {
        console.log("Error fetching world layer:", error);
        this.errors.push("Error fetching world layer: " + error.message);
      }
    },

    // Select a tile to place.
    handleGidSelection(gid) {
      this.selectedWorldGid = gid
      this.selectedObject = null
      this.mode = "WorldLayer"
    },

    async handleTileUpdate({x, y, gid}, op) {
      try {
        // Clean error messages.
        this.errors = []
        // Update the tile in the world layer.
        const response = await WorldLayerApi.updateTileInWorldLayer(this.levelId, x, y, gid)
        this.tiles = response.tiles;
        this.pushOp(op);
      } catch (error) {
        console.log("Error updating world layer:", error);
        this.errors.push("Error updating world layer: " + error.message);
      }
    },

    async handleTileRemove({x, y}, op) {
      try {
        // Clean error messages.
        this.errors = []
        // Remove the tile from the world layer.
        const response = await WorldLayerApi.removeTileFromWorldLayer(this.levelId, x, y)
        this.tiles = response.tiles;
        this.pushOp(op);
      } catch (error) {
        console.log("Error removing tile from world layer:", error);
        this.errors.push("Error removing tile from world layer: " + error.message);
      }
    },

    // ----- OBJECT LAYER ----- //

    async handleObjectLayerFetch() {
      try {
        // Clean error messages.
        this.errors = []
        // Fetch the world layer.
        const response = await ObjectLayerApi.getObjectLayer(this.levelId);
        this.objects = response.objects;
      } catch (error) {
        console.log("Error fetching object layer:", error);
        this.errors.push("Error fetching object layer: " + error.message);
      }
    },

     // Select an object to place.
    handleObjectSelection(type) {
      this.selectedObject = type
      this.mode = "ObjectLayer"
      this.selectedWorldGid = 0
    },

    async handleObjectAdd({x, y, object}, op) {
      try {
        // Clean error messages.
        this.errors = []
        // Add the object to the object layer.
        await ObjectLayerApi.addObject(this.levelId, x, y, object)
        await this.handleObjectLayerFetch();
        this.pushOp(op);
      } catch (error) {
        console.log("Error adding object to object layer:", error);
        this.errors.push("Error adding object to object layer: " + error.message);
      }
    },

    async handleObjectRemove({x, y}, op) {
      try {
        // Clean error messages.
        this.errors = []

        const objToRemove = this.objects.find(obj => obj.x === x && obj.y === y)
        const objType = objToRemove ? objToRemove.type : null;
        // Remove the object from the object layer.
        await ObjectLayerApi.removeObject(this.levelId, x, y, objType)
        await this.handleObjectLayerFetch();

        // Prefer the snapshot the canvas captured pre-remove; fall back to the local copy
        // so the inverse op can restore both type and content.
        const prevObject = (op && op.prevObject) ? op.prevObject : objToRemove;
        if (prevObject) {
          this.pushOp({
            kind: "object.remove",
            x, y,
            prevObject: { ...prevObject }
          });
        }
      } catch (error) {
        console.log("Error removing object from object layer:", error);
        this.errors.push("Error removing object from object layer: " + error.message);
      }
    },

    handleObjectEdit(object) {
      this.editingObject = { ...object };
      this.propertyPanelVisible = true;
      this.propertyError = "";
    },

    async handleLevelMetadataFetch() {
      try {
        const level = await CreatorLevelsApi.getLevelById(this.levelId);
        this.checkpoints = Array.isArray(level.checkpoints) ? level.checkpoints : [];
        this.clearConditionType = level.clearCondition?.type ?? "NONE";
        this.currentTitle = level.title;
        this.currentDescription = level.description;
        this.currentTheme = level.theme;
      } catch (error) {
        console.log("Error fetching level metadata:", error);
        this.errors.push("Error fetching level metadata: " + error.message);
      }
    },

    async persistCheckpoints(nextCheckpoints) {
      await CreatorLevelsApi.updateLevelProperties(
        this.levelId,
        this.currentTitle,
        this.currentDescription,
        { type: this.clearConditionType, targetValue: 0 },
        this.currentTheme,
        nextCheckpoints,
      );
      this.checkpoints = nextCheckpoints;
    },

    async handleCheckpointAdd({ x, y }, op) {
      try {
        console.log("handleCheckpointAdd called:", { x, y, clearConditionType: this.clearConditionType, checkpoints: this.checkpoints });
        this.errors = [];
        if (this.clearConditionType !== "NONE") {
          console.log("CHECKPOINT blocked: clearConditionType is not NONE:", this.clearConditionType);
          return;
        }
        if (this.checkpoints.length >= 3) {
          console.log("CHECKPOINT blocked: too many checkpoints:", this.checkpoints.length);
          return;
        }
        if (this.checkpoints.some(c => c.x === x && c.y === y)) {
          console.log("CHECKPOINT blocked: checkpoint already exists at position");
          return;
        }
        console.log("CHECKPOINT proceeding to persist");
        await this.persistCheckpoints([...this.checkpoints, { x, y }]);
        this.pushOp(op);
      } catch (error) {
        console.log("Error adding checkpoint:", error);
        this.errors.push("Error adding checkpoint: " + error.message);
      }
    },

    async handleCheckpointRemove({ x, y }, op) {
      try {
        this.errors = [];
        if (!this.checkpoints.some(c => c.x === x && c.y === y)) return;
        await this.persistCheckpoints(this.checkpoints.filter(c => !(c.x === x && c.y === y)));
        this.pushOp(op);
      } catch (error) {
        console.log("Error removing checkpoint:", error);
        this.errors.push("Error removing checkpoint: " + error.message);
      }
    },

    async handlePropertySave() {
      if (!this.editingObject) return;

      this.isSavingProperties = true;
      this.propertyError = "";
      try {
        // Capture the previous content BEFORE the PATCH so we can build the inverse op.
        const before = this.objects.find(
          o => o.x === this.editingObject.x && o.y === this.editingObject.y
        );
        const prevContent = before ? before.content : null;
        const nextContent = this.editingObject.content;

        await ObjectLayerApi.updateObjectProperty(
          this.levelId,
          this.editingObject.x,
          this.editingObject.y,
          nextContent
        );

        await this.handleObjectLayerFetch();

        if (prevContent !== nextContent) {
          this.pushOp({
            kind: "object.update",
            x: this.editingObject.x,
            y: this.editingObject.y,
            prevContent,
            nextContent
          });
        }

        this.propertyPanelVisible = false;
      } catch (error) {
        console.error("Error saving object properties:", error);
        this.propertyError = error.message;
      } finally {
        this.isSavingProperties = false;
      }
    }
  }
};

</script>

<template>
  <div class="level-editor-container">
    <header>
      <div class="header-left">
        <h1>Level Editor</h1>
        <p> Current Mode: {{ mode }} | GID: {{ selectedWorldGid }} </p>
      </div>
      <div class="header-actions">
        <button :disabled="!canUndo" @click="handleUndo">
          <ArrowUturnLeftIcon class="size-4"></ArrowUturnLeftIcon>
          Undo</button>
        <button :disabled="!canRedo" @click="handleRedo">
          <ArrowUturnRightIcon class="size-4"></ArrowUturnRightIcon>
          Redo
        </button>
        <button @click="$router.push({ name: 'play', params: { id: levelId }, query: { fromEditor: levelId } })">
          <PlayIcon class="size-4"></PlayIcon>
          Play
        </button>
      </div>
    </header>
    
    <div class="error-box" v-for="error in errors" :key="error">
      {{ error }}
    </div>

    <LevelEditorCanvas 
      v-if="tiles.length > 0"
      :tiles="tiles"
      :objects="objects"
      :checkpoints="checkpoints"
      :selectedWorldGid="selectedWorldGid"
      :selectedObject="selectedObject"
      :mode="mode"
      @add-object="handleObjectAdd"
      @delete-object="handleObjectRemove"
      @edit-object="handleObjectEdit" 
      @add-checkpoint="handleCheckpointAdd"
      @delete-checkpoint="handleCheckpointRemove"
      @update:tiles="handleTileUpdate"
      @remove-tile="handleTileRemove"
    />

    <div class="toolbars">
      <WorldLayerToolbar :selectedGid="selectedWorldGid" @selected-gid="handleGidSelection"/>
      <ObjectLayerToolbar 
         :selectedType="selectedObject"
         :clearConditionType="clearConditionType"
         :checkpointCount="checkpoints.length"
         @update:selected-type="handleObjectSelection"
      />
      
      <ObjectPropertyPanel 
        :visible="propertyPanelVisible"
        :tileX="editingObject?.x"
        :tileY="editingObject?.y"
        :objectType="editingObject?.type"
        :content="editingObject?.content"
        :saving="isSavingProperties"
        :errorMessage="propertyError"
        @update:content="val => { if (editingObject) editingObject.content = val; }"
        @save="handlePropertySave"
        @close="propertyPanelVisible = false"
      />
    </div>
  </div>
</template>

<style scoped>
.level-editor-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.header-actions {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
  align-items: center;
}

.header-actions button {
  padding: 0.5rem 0.9rem;
  border: 1px solid #aaa;
  background: #fff;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.header-actions button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.error-box {
  color: red;
  border: 1px solid red;
  padding: 10px;
}

.toolbars {
  display: flex;
  gap: 20px;
  align-items: flex-start;
  flex-wrap: wrap;
}
</style>