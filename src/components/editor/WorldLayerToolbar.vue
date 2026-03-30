<script>
// UI for selecting terrain tiles
export default {
  name: "WorldLayerToolbar",

  emits: ["gid-selected"],

  data() {
    return {
      availableTiles: [
        { gid: 0, name: "erase" },
        { gid: 1, name: "ground" }
      ]
    }
  },

  methods: {
    selectTile(gid) {
      this.$emit("gid-selected", gid);
    }
  }
}
</script>

<template>
 <div class="world-layer-toolbar">
    <h3> World Layer </h3>
    <div class="tiles-buttons">
      <button
        v-for="tile in availableTiles"
        :key="tile.gid"
        type="button"
        class="tile-btn"
        @click="selectTile(tile.gid)"
      >
        {{ tile.name }}
      </button>
    </div>
  </div>

</template>

<style scoped>
.world-layer-toolbar {
  border: 1px solid #ccc;
  padding: 0.5rem;
  background: #fafafa;
  min-width: 200px;
}

.tiles-buttons {
  display: flex;
  flex-wrap: wrap;
}

.tile-btn {
  background: #fff;
  border: 1px solid #aaa;
  padding: 0.25rem 0.5rem;
  margin: 0.25rem;
  cursor: pointer;
}
</style>