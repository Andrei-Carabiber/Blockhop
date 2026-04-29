<script>

// Import components.
import LevelEditorCanvas from '@/components/editor/LevelEditorCanvas.vue'
import WorldLayerToolbar from '@/components/editor/WorldLayerToolbar.vue'
import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'
import ObjectPropertyPanel from '@/components/editor/ObjectPropertyPanel.vue'

// Import APIs.
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'
import LevelApi from '@/services/creatorLevelsApi.js'

export default {
  name: "LevelEditorView",

  components: {
    LevelEditorCanvas,
    WorldLayerToolbar,
    ObjectLayerToolbar,
    ObjectPropertyPanel
  },

  data() {
    return {
      levelId: this.$route.params.levelId,

      // Level data.
      tiles: [],
      objects: [],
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

      errors: []
    }
  },

  async mounted() {
    await this.handleWorldLayerFetch();
    await this.handleObjectLayerFetch();
    await this.handleLevelThemeFetch();
  },

  methods: {

    // ----- LEVEL THEME ----- //

    async handleLevelThemeFetch() {
      try {
        this.errors = []
        
        const response = await LevelApi.getLevelById(this.levelId);
        this.theme = response.theme;

      } catch (error) {

        console.log("Error fetching level:", error);
        this.errors.push("Error fetching level: " + error.message);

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

    async handleTileUpdate({x, y, gid}) {
      try {
        // Clean error messages.
        this.errors = []
        // Update the tile in the world layer.
        const response = await WorldLayerApi.updateTileInWorldLayer(this.levelId, x, y, gid)
        this.tiles = response.tiles;
      } catch (error) {
        console.log("Error updating world layer:", error);
        this.errors.push("Error updating world layer: " + error.message);
      }
    },

    async handleTileRemove({x, y}) {
      try {
        // Clean error messages.
        this.errors = []
        // Remove the tile from the world layer.
        const response = await WorldLayerApi.removeTileFromWorldLayer(this.levelId, x, y)
        this.tiles = response.tiles;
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

    async handleObjectAdd({x, y, object}) {
      try {
        // Clean error messages.
        this.errors = []
        // Add the object to the object layer.
        const response = await ObjectLayerApi.addObject(this.levelId, x, y, object)
        await this.handleObjectLayerFetch();
      } catch (error) {
        console.log("Error adding object to object layer:", error);
        this.errors.push("Error adding object to object layer: " + error.message);
      }
    },

    async handleObjectRemove({x, y}) {
      try {
        // Clean error messages.
        this.errors = []

        const objToRemove = this.objects.find(obj => obj.x === x && obj.y === y)
        const objType = objToRemove ? objToRemove.type : null;
        // Remove the object from the object layer.
        const response = await ObjectLayerApi.removeObject(this.levelId, x, y, objType)
        await this.handleObjectLayerFetch();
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
        await ObjectLayerApi.updateObjectProperty(
          this.levelId, 
          this.editingObject.x, 
          this.editingObject.y, 
          this.editingObject.content
        );
        
        await this.handleObjectLayerFetch();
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
      <h1>Level Editor</h1>
      <p> Current Mode: {{ mode }} | GID: {{ selectedWorldGid }} </p>
      <button @click="$router.push({ name: 'play', params: { id: levelId }, query: { fromEditor: levelId } })">▶ Play</button>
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
      :theme="theme"
      @add-object="handleObjectAdd"
      @delete-object="handleObjectRemove"
      @edit-object="handleObjectEdit" 
      @update:tiles="handleTileUpdate"
      @remove-tile="handleTileRemove"
    />

    <div class="toolbars">
      <WorldLayerToolbar @gid-selected="handleGidSelection"/> 
      <ObjectLayerToolbar 
         :selectedType="selectedObject" 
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
}
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.error-box {
  color: red;
  border: 1px solid red;
  padding: 10px;
}
.toolbars {
  display: flex;
  gap: 20px;
}
</style>