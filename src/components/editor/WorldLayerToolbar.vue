<script>
// UI for selecting terrain tiles
export default {
  name: "WorldLayerToolbar",

  emits: ["gid-selected"],

  data() {
    return {
      availableTiles: [
        { gid: 0,  name: "erase" },
        { gid: 1,  name: "ground 1" },
        { gid: 2,  name: "ground 2" },
        { gid: 3,  name: "ground 3" },
        { gid: 4,  name: "ground 4" },
        { gid: 5,  name: "ground 5" },
        { gid: 6,  name: "ground 6" },
        { gid: 7,  name: "ground 7" },
        { gid: 11, name: "ground 8" },
        { gid: 12, name: "ground 9" },
        { gid: 13, name: "ground 10" },
        { gid: 14, name: "ground 11" },
        { gid: 15, name: "ground 12" },
        { gid: 16, name: "ground 13" },
        { gid: 33, name: "ground 14" },
        { gid: 51, name: "ground 15" },
        { gid: 52, name: "ground 16" },
        { gid: 53, name: "ground 17" },
        { gid: 10, name: "semisolid" },
        { gid: 61, name: "damage" }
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
    <h3 class="font-semibold"> World Layer </h3>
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