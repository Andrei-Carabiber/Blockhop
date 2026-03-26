<script>

// Import components.
import LevelEditorCanvas from '@/components/editor/LevelEditorCanvas.vue'
import WorldLayerToolbar from '@/components/editor/WorldLayerToolbar.vue'
// import ObjectLayerToolbar from '@/components/editor/ObjectLayerToolbar.vue'
// import ObjectPropertyPanel from '@/components/editor/ObjectPropertyPanel.vue'

// Import APIs.
import WorldLayerApi from '@/services/worldLayerEditorApi.js'
import ObjectLayerApi from '@/services/objectLayerEditorApi.js'

export default {
  name: "LevelEditorView",

  components: {
    LevelEditorCanvas,
    WorldLayerToolbar
    // ObjectLayerToolbar
    // ObjectPropertyPanel
  },

  data() {
    return {
      // Current selected tile.
      selectedTile: null,

      // Current selected object.
      selectedObject: null,

      // Current selected layer.
      selectedLayer: 0, // 0 = WorldLayer, 1 = ObjectLayer

      errors: []
    }
  },

  methods: {
    // Select a tile to place.
    handleTileSelection(tile) {
      this.selectedTile = tile
      this.selectedLayer = 0
      this.selectedObject = null
    },

    // Select an object to place.
    handleObjectSelection(object) {
      this.selectedObject = object
      this.selectedLayer = 1
      this.selectedTile = null
    },

    // Save the level.
    async saveLevel() {
      try {
        // Clean error messages.
        this.errors = []

        // Save the level.
        /*
        if (this.selectedLayer === 0) {
          await WorldLayerApi.saveWorldLayer(this.selectedTile)
        } else {
          await ObjectLayerApi.saveObjectLayer(this.selectedObject)
        }
        */

      } catch (error) {
        console.log("Error saving level:", error);
        this.errors.push("Error saving level: " + error.message);
      }
    }
  }
};

</script>

<template>
  <div class="level-editor-container">
    <header>
      <h1>Level Editor</h1>
      <button @click="saveLevel">Save Level</button>
    </header>
    
    <LevelEditorCanvas 
      :selectedTile="selectedTile"
      :selectedObject="selectedObject"
      :currentLayer="selectedLayer"/>

    <div class="error-box" v-for="error in errors" :key="error">
      {{ error }}
    </div>

    <div class="toolbars">
      <WorldLayerToolbar /> 
      <!-- <ObjectLayerToolbar /> -->
      <!-- <ObjectPropertyPanel /> -->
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