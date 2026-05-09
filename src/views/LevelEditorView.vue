<script>

// Import components.
import LevelEditorCanvas from '@/components/editor/LevelEditorCanvas.vue'
import WorldLayerToolbar from '@/components/editor/WorldLayerToolbar.vue'
import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'
import ObjectPropertyPanel from '@/components/editor/ObjectPropertyPanel.vue'
import UnsavedChangesDialog from '@/components/editor/UnsavedChangesDialog.vue'

// Import APIs.
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'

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
    UnsavedChangesDialog,
    PlayIcon,
    ArrowUturnLeftIcon,
    ArrowUturnRightIcon
  },

  async beforeRouteLeave(to, from, next) {
    try {
      const canLeave = await this.tryLeave()
      next(canLeave)
    } catch {
      next(false)
    }
  },

  data() {
    return {
      levelId: this.$route.params.levelId,

      // Level data.
      tiles: [],
      objects: [],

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
      canRedo: false,

      // Dirty buffer.
      dirtyOps: [],
      hasUnsavedChanges: false,
      dialogVisible: false,
      dialogResolve: null,
    }
  },

  created() {
    // Per-editor-session history. Kept off `data` so Vue does not proxy the closures.
    this.history = createHistory({ limit: HISTORY_LIMIT });
  },

  async mounted() {
    window.addEventListener("keydown", this.onKeydown);
    window.addEventListener("beforeunload", this.onBeforeUnload);
    await this.handleWorldLayerFetch();
    await this.handleObjectLayerFetch();
  },

  beforeUnmount() {
    window.removeEventListener("keydown", this.onKeydown);
    window.removeEventListener("beforeunload", this.onBeforeUnload);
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
      this.dirtyOps.push(op);
      this.hasUnsavedChanges = true;
    },

    async onKeydown(event) {
      // Do not hijack keystrokes when the user is typing in a form field
      // (e.g. the object property panel input).
      const target = event.target;
      if (target && (target.tagName === "INPUT" || target.tagName === "TEXTAREA" || target.isContentEditable)) {
        return;
      }

      // Ctrl on Win/Linux, Cmd on Mac.
      const isMeta = event.ctrlKey || event.metaKey;
      if (!isMeta) return;

      if (event.key.toLowerCase() === "s") {
        event.preventDefault();
        await this.save();
        return;
      }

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

          default:
            // Unknown op kind: ignore so undo/redo cannot throw.
            break;
        }
      } catch (error) {
        console.log("Error applying history op:", error);
        this.errors.push("Error applying history op: " + error.message);
      }
    },

    // ----- DIRTY BUFFER ----- //

    onBeforeUnload(event) {
      if (this.hasUnsavedChanges) {
        event.preventDefault();
        event.returnValue = '';
      }
    },

    showDialog() {
      this.dialogVisible = true;
      return new Promise(resolve => { this.dialogResolve = resolve; });
    },

    onDialogSave() {
      this.dialogVisible = false;
      this.dialogResolve?.('save');
    },

    onDialogDiscard() {
      this.dialogVisible = false;
      this.dialogResolve?.('discard');
    },

    onDialogCancel() {
      this.dialogVisible = false;
      this.dialogResolve?.('cancel');
    },

    async save() {
      try {
        const worldOps = this.dirtyOps.filter(op => op.kind.startsWith('world'));
        const objectOps = this.dirtyOps.filter(op => op.kind.startsWith('object'));
        if (worldOps.length > 0) {
          await WorldLayerApi.saveBatch(this.levelId, worldOps);
        }
        if (objectOps.length > 0) {
          await ObjectLayerApi.saveBatch(this.levelId, objectOps);
        }
        this.dirtyOps = [];
        this.hasUnsavedChanges = false;
      } catch (error) {
        this.errors.push("Failed to save: " + error.message);
        throw error;
      }
    },

    async discard() {
      await this.handleWorldLayerFetch();
      await this.handleObjectLayerFetch();
      this.dirtyOps = [];
      this.hasUnsavedChanges = false;
    },

    async tryLeave() {
      if (!this.hasUnsavedChanges) return true;
      const choice = await this.showDialog();
      if (choice === 'save') {
        await this.save();
        return true;
      }
      if (choice === 'discard') {
        await this.discard();
        return true;
      }
      return false;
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
      :selectedWorldGid="selectedWorldGid"
      :selectedObject="selectedObject"
      :mode="mode"
      @add-object="handleObjectAdd"
      @delete-object="handleObjectRemove"
      @edit-object="handleObjectEdit" 
      @update:tiles="handleTileUpdate"
      @remove-tile="handleTileRemove"
    />

    <div class="toolbars">
      <WorldLayerToolbar
        :selectedGid="selectedWorldGid"
        :hasUnsavedChanges="hasUnsavedChanges"
        @selected-gid="handleGidSelection"
        @save="save"
        @discard="tryLeave"
      />
      <ObjectLayerToolbar
        :selectedType="selectedObject"
        :hasUnsavedChanges="hasUnsavedChanges"
        @update:selected-type="handleObjectSelection"
        @save="save"
        @discard="tryLeave"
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

  <UnsavedChangesDialog
    :visible="dialogVisible"
    @save="onDialogSave"
    @discard="onDialogDiscard"
    @cancel="onDialogCancel"
  />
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