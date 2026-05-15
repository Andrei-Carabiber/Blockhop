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
import CreatorLevelsApi from '@/services/creatorLevelsApi.js'

// Import the editor history factory (per-session undo/redo stacks).
import { createHistory } from '@/components/editor/editorHistory.js'

// Icons for the editor buttons.
import { PlayIcon, ArrowUturnLeftIcon, ArrowUturnRightIcon } from '@heroicons/vue/24/solid'

const HISTORY_LIMIT = 100;
const MAX_CHECKPOINTS = 3;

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
      checkpoints: [],
      clearConditionType: "NONE",
      currentTitle: "",
      currentDescription: "",
      currentTheme: "",
      //default theme
      theme: "GROUND",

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

      // Dirty buffer (covers world, object AND checkpoint ops).
      dirtyOps: [],
      hasUnsavedChanges: false,
      dialogVisible: false,
      dialogResolve: null,

      // Re-entrancy lock for save() to avoid sending the same dirtyOps batch twice
      // (e.g. when Ctrl+S, a toolbar Save button and the unsaved-changes dialog
      // all trigger save() in rapid succession).
      isSavingBatch: false,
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
    await this.handleLevelMetadataFetch();
    await this.handleLevelThemeFetch();

  },

  beforeUnmount() {
    window.removeEventListener("keydown", this.onKeydown);
    window.removeEventListener("beforeunload", this.onBeforeUnload);
    // Leaving the editor view clears the stacks (per-session requirement).
    this.history.clear();
    this.syncHistoryFlags();
  },

  methods: {

    // ----- LEVEL THEME ----- //

    async handleLevelThemeFetch() {
      try {
        this.errors = []
        
        const response = await CreatorLevelsApi.getLevelById(this.levelId);
        this.theme = (response.theme || "GROUND").toUpperCase();

      } catch (error) {

        console.log("Error fetching level:", error);
        this.errors.push("Error fetching level: " + error.message);
      }
    },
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

    handleUndo() {
      const op = this.history.undo();
      this.syncHistoryFlags();
      if (!op) return;
      this.applyOp(op, /* reverse */ true);
      const reverse = this.reverseOp(op);
      if (reverse) {
        this.dirtyOps.push(reverse);
        this.hasUnsavedChanges = true;
      }
    },

    handleRedo() {
      const op = this.history.redo();
      this.syncHistoryFlags();
      if (!op) return;
      this.applyOp(op, /* reverse */ false);
      this.dirtyOps.push(op);
      this.hasUnsavedChanges = true;
    },

    // Returns the compensating dirty op for an undo.
    reverseOp(op) {
      switch (op.kind) {
        case 'world.set':
          return (!op.prevGid || op.prevGid === 0)
            ? { kind: 'world.clear', x: op.x, y: op.y, prevGid: op.nextGid }
            : { kind: 'world.set', x: op.x, y: op.y, nextGid: op.prevGid, prevGid: op.nextGid };
        case 'world.clear':
          return { kind: 'world.set', x: op.x, y: op.y, nextGid: op.prevGid, prevGid: 0 };
        case 'object.add':
          return { kind: 'object.remove', x: op.x, y: op.y, prevObject: { type: op.nextObject } };
        case 'object.remove':
          return { kind: 'object.add', x: op.x, y: op.y, nextObject: op.prevObject.type };
        case 'object.update':
          return { kind: 'object.update', x: op.x, y: op.y, prevContent: op.nextContent, nextContent: op.prevContent };
        case 'checkpoint.add':
          return { kind: 'checkpoint.remove', x: op.x, y: op.y };
        case 'checkpoint.remove':
          return { kind: 'checkpoint.add', x: op.x, y: op.y };
        default:
          return null;
      }
    },

    // Apply an op to local state only. Does NOT touch history, the dirty buffer, or any API.
    applyOp(op, reverse) {
      try {
        this.errors = [];

        switch (op.kind) {
          case "world.set": {
            const gid = reverse ? (op.prevGid || 0) : op.nextGid;
            this.tiles = this.tiles.map((row, ry) =>
              ry === op.y ? row.map((cell, cx) => cx === op.x ? gid : cell) : row
            );
            break;
          }

          case "world.clear": {
            const gid = reverse ? op.prevGid : 0;
            this.tiles = this.tiles.map((row, ry) =>
              ry === op.y ? row.map((cell, cx) => cx === op.x ? gid : cell) : row
            );
            break;
          }

          case "object.add": {
            if (reverse) {
              this.objects = this.objects.filter(obj => !(obj.x === op.x && obj.y === op.y));
            } else {
              this.objects = this.objects.filter(obj => !(obj.x === op.x && obj.y === op.y));
              this.objects = [...this.objects, { x: op.x, y: op.y, type: op.nextObject, content: null }];
            }
            break;
          }

          case "object.remove": {
            if (reverse) {
              this.objects = [...this.objects, { ...op.prevObject }];
            } else {
              this.objects = this.objects.filter(obj => !(obj.x === op.x && obj.y === op.y));
            }
            break;
          }

          case "object.update": {
            const value = reverse ? op.prevContent : op.nextContent;
            this.objects = this.objects.map(obj =>
              obj.x === op.x && obj.y === op.y ? { ...obj, content: value } : obj
            );
            break;
          }

          case "checkpoint.add": {
            if (reverse) {
              this.checkpoints = this.checkpoints.filter(c => !(c.x === op.x && c.y === op.y));
            } else if (!this.checkpoints.some(c => c.x === op.x && c.y === op.y)) {
              this.checkpoints = [...this.checkpoints, { x: op.x, y: op.y }];
            }
            break;
          }

          case "checkpoint.remove": {
            if (reverse) {
              if (!this.checkpoints.some(c => c.x === op.x && c.y === op.y)) {
                this.checkpoints = [...this.checkpoints, { x: op.x, y: op.y }];
              }
            } else {
              this.checkpoints = this.checkpoints.filter(c => !(c.x === op.x && c.y === op.y));
            }
            break;
          }

          default:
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

    collapseWorldBatchOps(ops) {
      const byPosition = new Map();

      for (const op of ops) {
        if (!op.kind || !op.kind.startsWith('world')) continue;

        const key = `${op.x}:${op.y}`;
        const entry = byPosition.get(key) ?? {
          x: op.x,
          y: op.y,
          originalGid: op.prevGid || 0,
          nextGid: op.prevGid || 0,
        };

        entry.nextGid = op.kind === 'world.set' ? op.nextGid : 0;
        byPosition.set(key, entry);
      }

      return Array.from(byPosition.values())
        .filter(entry => (entry.nextGid || 0) !== (entry.originalGid || 0))
        .map(entry => entry.nextGid
          ? { type: 'update', x: entry.x, y: entry.y, gid: entry.nextGid }
          : { type: 'remove', x: entry.x, y: entry.y });
    },

    async save() {
      // Prevent re-entrant calls: if a save is already in flight, ignore
      // any extra trigger (button click, Ctrl+S, dialog choice) until it
      // finishes. Otherwise the same dirtyOps batch would be sent twice,
      // causing 409 (add of already-existing object) and 404 (remove of
      // already-removed object) on the second pass.
      if (this.isSavingBatch) return;
      this.isSavingBatch = true;
      const pendingOps = this.dirtyOps;
      this.dirtyOps = [];
      try {
        const worldBatchOps = this.collapseWorldBatchOps(pendingOps);

        const objectBatchOps = pendingOps
          .filter(op => op.kind && op.kind.startsWith('object'))
          .map(op => {
            if (op.kind === 'object.add') return { type: 'add', x: op.x, y: op.y, objectType: op.nextObject };
            if (op.kind === 'object.remove') return { type: 'remove', x: op.x, y: op.y, objectType: op.prevObject?.type };
            if (op.kind === 'object.update') return { type: 'updateProperty', x: op.x, y: op.y, newContent: op.nextContent };
            return null;
          })
          .filter(Boolean);

        const hasCheckpointChanges = pendingOps.some(
          op => op.kind && op.kind.startsWith('checkpoint')
        );

        if (worldBatchOps.length > 0) {
          await WorldLayerApi.saveBatch(this.levelId, worldBatchOps);
        }
        if (objectBatchOps.length > 0) {
          await ObjectLayerApi.saveBatch(this.levelId, objectBatchOps);
        }
        if (hasCheckpointChanges) {
          // Checkpoints don't have a batch endpoint; send the final local state.
          await this.persistCheckpoints(this.checkpoints);
        }
        this.hasUnsavedChanges = this.dirtyOps.length > 0;
      } catch (error) {
        this.dirtyOps = pendingOps.concat(this.dirtyOps);
        this.hasUnsavedChanges = true;
        this.errors.push("Failed to save: " + error.message);
        throw error;
      } finally {
        this.isSavingBatch = false;
      }
    },

    async discard() {
      await this.handleWorldLayerFetch();
      await this.handleObjectLayerFetch();
      await this.handleLevelMetadataFetch();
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

    handleTileUpdate({x, y, gid}, op) {
      this.errors = [];
      this.tiles = this.tiles.map((row, ry) =>
        ry === y ? row.map((cell, cx) => cx === x ? gid : cell) : row
      );
      this.pushOp(op);
    },

    handleTileRemove({x, y}, op) {
      this.errors = [];
      this.tiles = this.tiles.map((row, ry) =>
        ry === y ? row.map((cell, cx) => cx === x ? 0 : cell) : row
      );
      this.pushOp(op);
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

    handleObjectAdd({x, y, object}, op) {
      this.errors = [];
      this.objects = this.objects.filter(obj => !(obj.x === x && obj.y === y));
      this.objects = [...this.objects, { x, y, type: object, content: null }];
      this.pushOp(op);
    },

    handleObjectRemove({x, y}, op) {
      this.errors = [];
      const objToRemove = this.objects.find(obj => obj.x === x && obj.y === y);
      this.objects = this.objects.filter(obj => !(obj.x === x && obj.y === y));
      const prevObject = (op && op.prevObject) ? op.prevObject : objToRemove;
      if (prevObject) {
        this.pushOp({
          kind: "object.remove",
          x, y,
          prevObject: { ...prevObject }
        });
      }
    },

    handleObjectEdit(object) {
      this.editingObject = { ...object };
      this.propertyPanelVisible = true;
      this.propertyError = "";
    },

    // ----- LEVEL METADATA / CHECKPOINTS ----- //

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

    handleCheckpointAdd({ x, y }, op) {
      this.errors = [];
      if (this.clearConditionType !== "NONE") return;
      if (this.checkpoints.length >= MAX_CHECKPOINTS) return;
      if (this.checkpoints.some(c => c.x === x && c.y === y)) return;
      this.checkpoints = [...this.checkpoints, { x, y }];
      this.pushOp(op || { kind: "checkpoint.add", x, y });
    },

    handleCheckpointRemove({ x, y }, op) {
      this.errors = [];
      if (!this.checkpoints.some(c => c.x === x && c.y === y)) return;
      this.checkpoints = this.checkpoints.filter(c => !(c.x === x && c.y === y));
      this.pushOp(op || { kind: "checkpoint.remove", x, y });
    },

    handlePropertySave() {
      if (!this.editingObject) return;

      this.isSavingProperties = true;
      this.propertyError = "";
      try {
        const before = this.objects.find(
          o => o.x === this.editingObject.x && o.y === this.editingObject.y
        );
        const prevContent = before ? before.content : null;
        const nextContent = this.editingObject.content;

        this.objects = this.objects.map(obj =>
          obj.x === this.editingObject.x && obj.y === this.editingObject.y
            ? { ...obj, content: nextContent }
            : obj
        );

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
  <div class="flex flex-col gap-4 w-full">
    <header>
      <h1 class="font-bold">Level Editor</h1>
      <p> Current Mode: {{ mode }} | GID: {{ selectedWorldGid }} </p>
      <div class="btn-list wrap align-center">
        <button class="btn-icon" :disabled="!canUndo" @click="handleUndo">
          <ArrowUturnLeftIcon class="size-4"></ArrowUturnLeftIcon></button>
        <button class="btn-icon" :disabled="!canRedo" @click="handleRedo">
          <ArrowUturnRightIcon class="size-4"></ArrowUturnRightIcon>
        </button>
        <button class="btn-icon" @click="$router.push({ name: 'play', params: { id: levelId }, query: { fromEditor: levelId } })">
          <PlayIcon class="size-4"></PlayIcon>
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
      :theme="theme"
      @add-object="handleObjectAdd"
      @delete-object="handleObjectRemove"
      @edit-object="handleObjectEdit"
      @add-checkpoint="handleCheckpointAdd"
      @delete-checkpoint="handleCheckpointRemove"
      @update:tiles="handleTileUpdate"
      @remove-tile="handleTileRemove"
    />

    <div class="toolbars">
      <WorldLayerToolbar v-if="theme" :theme="theme"
        :selectedGid="selectedWorldGid"
        :hasUnsavedChanges="hasUnsavedChanges"
        @selected-gid="handleGidSelection"
        @save="save"
        @discard="tryLeave"
      />
      <ObjectLayerToolbar v-if="theme"
        :selectedType="selectedObject"
        :clearConditionType="clearConditionType"
        :checkpointCount="checkpoints.length"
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
  flex-wrap: wrap;
}
</style>
