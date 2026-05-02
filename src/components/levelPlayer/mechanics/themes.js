/**
 * themes.js
 * 
 *
 * Background mapping
 *   desert   = SAND theme
 *   ground   = GROUND, SNOW, STONE, CASTLE themes
 *   mushroom = DIRT theme
 *   background_solid_sky.png  = layer 1 and layer 4 for every theme
 *   background_clouds.png     = layer 2 for every theme
 *
 * Player mapping
 *   beige  = DIRT
 *   green  = GROUND
 *   blue   = SNOW
 *   pink   = CASTLE, STONE
 *   yellow = SAND
 */

const BG = "assets/background/overworld";

const SHARED_LAYER1 = "bg_sky_solid";      
const SHARED_LAYER2 = "bg_clouds";        
const SHARED_LAYER4 = "bg_sky_solid";      

export const THEMES = {
  GROUND: {
    key: "GROUND",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_ground_fade_trees",
      SHARED_LAYER4,
    ],
    player: "player_green",
  },
  DIRT: {
    key: "DIRT",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_mushroom_fade",
      SHARED_LAYER4,
    ],
    player: "player_beige",
  },
  SAND: {
    key: "SAND",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_desert_fade",
      SHARED_LAYER4,
    ],
    player: "player_yellow",
  },
  STONE: {
    key: "STONE",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_ground_fade_hills",
      SHARED_LAYER4,
    ],
    player: "player_pink",
  },
  SNOW: {
    key: "SNOW",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_ground_fade_trees",
      SHARED_LAYER4,
    ],
    player: "player_blue",
  },
  CASTLE: {
    key: "CASTLE",
    backgrounds: [
      SHARED_LAYER1,
      SHARED_LAYER2,
      "bg_ground_color_trees",
      SHARED_LAYER4,
    ],
    player: "player_pink",
  },
};

export const DEFAULT_THEME = THEMES.GROUND;