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

function findButtonByText(wrapper, text) {
  return wrapper.findAll("button").find(button => button.text() === text);
}

function findTileByKey(wrapper, key) {
  return wrapper.findAll(".btn-tile").find(tile => tile.text().includes(`worldLayer.${key}`));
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

    it("emits gid 0 when the Erase tile is clicked", async () => {
    const wrapper = mountToolbar();
    const eraseTile = findTileByKey(wrapper, "erase");

    expect(eraseTile).toBeDefined();
    await eraseTile.trigger("click");

    expect(wrapper.emitted("selected-gid")).toEqual([[0]]);
  });

  it("emits canonical gids when terrain and functional tiles are clicked", async () => {
    const wrapper = mountToolbar({ theme: "SAND" });

    for (const tile of wrapper.vm.availableTiles) {
      const tileButton = findTileByKey(wrapper, tile.key);
      expect(tileButton).toBeDefined();

      await tileButton.trigger("click");
    }

    expect(wrapper.emitted("selected-gid")).toEqual(
      wrapper.vm.availableTiles.map(tile => [tile.gid])
    );
  });

  it("marks the selected tile as active", () => {
    const wrapper = mountToolbar({ selectedGid: 174 });
    const topTile = findTileByKey(wrapper, "top");

    expect(topTile).toBeDefined();
    expect(topTile.classes()).toContain("active");
  });

  it("disables Save and Discard when there are no unsaved changes", () => {
    const wrapper = mountToolbar({ hasUnsavedChanges: false });
    const saveButton = findButtonByText(wrapper, "editor.save");
    const discardButton = findButtonByText(wrapper, "editor.discard");

    expect(saveButton).toBeDefined();
    expect(discardButton).toBeDefined();
    expect(saveButton.attributes("disabled")).toBeDefined();
    expect(discardButton.attributes("disabled")).toBeDefined();
  });

  it("enables Save and Discard when there are unsaved changes", () => {
    const wrapper = mountToolbar({ hasUnsavedChanges: true });
    const saveButton = findButtonByText(wrapper, "editor.save");
    const discardButton = findButtonByText(wrapper, "editor.discard");

    expect(saveButton).toBeDefined();
    expect(discardButton).toBeDefined();
    expect(saveButton.attributes("disabled")).toBeUndefined();
    expect(discardButton.attributes("disabled")).toBeUndefined();
  });

  it("emits save when Save is clicked", async () => {
    const wrapper = mountToolbar({ hasUnsavedChanges: true });
    const saveButton = findButtonByText(wrapper, "editor.save");

    expect(saveButton).toBeDefined();
    await saveButton.trigger("click");

    expect(wrapper.emitted("save")).toEqual([[]]);
  });

  it("emits discard when Discard is clicked", async () => {
    const wrapper = mountToolbar({ hasUnsavedChanges: true });
    const discardButton = findButtonByText(wrapper, "editor.discard");

    expect(discardButton).toBeDefined();
    await discardButton.trigger("click");

    expect(wrapper.emitted("discard")).toEqual([[]]);
  });

  it("renders the translated theme label", () => {
    const wrapper = mountToolbar({ theme: "SNOW" });

    expect(wrapper.text()).toContain("worldLayer.theme: editor.themeSnow");
  });
});

