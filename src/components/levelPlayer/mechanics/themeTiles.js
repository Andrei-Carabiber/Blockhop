import { DEFAULT_THEME, THEMES } from "./themes.js";

const THEME_TILE_COUNT = 28;
const THEME_TILE_RANGES = Object.values(THEMES);

function resolveTheme(theme) {
  if (typeof theme === "string") {
    return THEMES[theme] ?? DEFAULT_THEME;
  }

  return theme ?? DEFAULT_THEME;
}

export function terrainGidForThemeOffset(offset, theme) {
  const targetTheme = resolveTheme(theme);
  return targetTheme.tileset_index + offset + 1;
}

export function canonicalGidForTerrainOffset(offset) {
  return terrainGidForThemeOffset(offset, DEFAULT_THEME);
}

export function getTerrainTileOffset(gid) {
  if (!Number.isInteger(gid) || gid <= 0) {
    return null;
  }

  const frame = gid - 1;
  const sourceTheme = THEME_TILE_RANGES.find(theme =>
    frame >= theme.tileset_index && frame < theme.tileset_index + THEME_TILE_COUNT
  );

  return sourceTheme ? frame - sourceTheme.tileset_index : null;
}

export function toThemeTerrainGid(gid, theme) {
  const offset = getTerrainTileOffset(gid);
  if (offset === null) {
    return gid;
  }

  return terrainGidForThemeOffset(offset, theme);
}

export function toCanonicalTerrainGid(gid) {
  return toThemeTerrainGid(gid, DEFAULT_THEME);
}
