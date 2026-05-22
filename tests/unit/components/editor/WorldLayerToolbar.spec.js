import { describe, expect, it } from "vitest";
import { mount } from "@vue/test-utils";

import WorldLayerToolbar from "@/components/editor/WorldLayerToolbar.vue";

function mountToolbar(props = {}) {
  return mount(WorldLayerToolbar, {
    props: { selectedGid: 0, hasUnsavedChanges: false, theme: "GROUND", ...props },
    global: {
      mocks: {
        $t: key => key,
      },
    },
  });
}

describe("WorldLayerToolbar", () => {
  it("shows themed terrain tiles but emits canonical ground gids", () => {
    const wrapper = mountToolbar({ theme: "SAND" });
    const topTile = wrapper.vm.availableTiles.find(tile => tile.key === "top");

    expect(topTile.gid).toBe(174);
    expect(topTile.displayGid).toBe(230);

    wrapper.vm.selectTile(topTile.gid);

    expect(wrapper.emitted("selected-gid")).toEqual([[174]]);
  });

  it("keeps functional tiles unchanged", () => {
    const wrapper = mountToolbar({ theme: "DIRT" });

    expect(wrapper.vm.availableTiles).toContainEqual({
      gid: 31,
      displayGid: 31,
      key: "semisolid",
    });
    expect(wrapper.vm.availableTiles).toContainEqual({
      gid: 127,
      displayGid: 127,
      key: "damage",
    });
  });
});
