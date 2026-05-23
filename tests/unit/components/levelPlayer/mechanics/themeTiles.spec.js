import { describe, expect, it } from "vitest";

import {
  canonicalGidForTerrainOffset,
  getTerrainTileOffset,
  terrainGidForThemeOffset,
  toCanonicalTerrainGid,
  toThemeTerrainGid,
} from "@/components/levelPlayer/mechanics/themeTiles.js";

describe("themeTiles", () => {
  it("builds themed and canonical terrain gids from offsets", () => {
    expect(canonicalGidForTerrainOffset(0)).toBe(167);
    expect(terrainGidForThemeOffset(0, "CASTLE")).toBe(279);
    expect(terrainGidForThemeOffset(7, "SAND")).toBe(230);
  });

  it("extracts the same terrain offset from every themed copy", () => {
    expect(getTerrainTileOffset(174)).toBe(7);
    expect(getTerrainTileOffset(146)).toBe(7);
    expect(getTerrainTileOffset(230)).toBe(7);
  });

  it("maps old themed terrain gids to the requested level theme", () => {
    expect(toThemeTerrainGid(146, "SAND")).toBe(230);
    expect(toThemeTerrainGid(230, "SNOW")).toBe(258);
    expect(toCanonicalTerrainGid(230)).toBe(174);
  });

  it("leaves erase and functional non-terrain gids untouched", () => {
    expect(toThemeTerrainGid(0, "DIRT")).toBe(0);
    expect(toThemeTerrainGid(31, "DIRT")).toBe(31);
    expect(toThemeTerrainGid(127, "DIRT")).toBe(127);
  });
});
