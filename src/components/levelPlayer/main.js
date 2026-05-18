/**
 * main.js — Phaser scene entry point for the level player.
 *
 * Structure
 * ─────────
 *   preload()  load all assets (tilemap, spritesheets, atlases)
 *   create()   build the world: tilemap → physics bodies → objects → player →
 *              background → collision handlers → animations → camera
 *   update()   called every frame: ground detection → enemy/shell movement →
 *              player input (horizontal, jump, fast-fall) → fall-off check
 *
 * Game state
 * ──────────
 * All boolean/numeric flags are kept in the module-level `state` object so
 * they can be passed by reference to the mechanics modules without those
 * modules needing direct access to the Phaser scene.
 *
 * Module-level arrays (`enemies`, `shells`, `doors`) and the `damageBodies`
 * Set are similarly shared; they are passed into each mechanics module that
 * needs to read or mutate them.
 */

import Phaser from "phaser";
import { EventBus } from "./EventBus";
import {
    CATEGORY_DEFAULT,
    CATEGORY_SEMISOLID,
    CATEGORY_ENEMY,
    CATEGORY_COIN,
    CATEGORY_DOOR,
    GRAVITY,
    JUMP_VY,
    JUMP_HOLD_FORCE,
    JUMP_HOLD_MAX_FRAMES,
    FALL_BOOST,
    MAX_FALL_VY,
    WALK_SPEED,
    RUN_SPEED,
    H_DECEL, FALL_BUFFER, BOUNDS_THICKNESS, PLAYER_HITBOX_WIDTH_RATIO, PLAYER_HITBOX_HEIGHT_OFFSET,
    PLAYER_FEET_SENSOR_WIDTH_RATIO, PLAYER_FEET_SENSOR_HEIGHT, FOOT_SENSOR_Y_OFFSET, GROUND_CHECK_OFFSET,
    DEFAULT_SPAWN_LOCATION, DOOR_ENTRY_TOLERANCE_RATIO, TILE_SIZE,  MIN_CHARACTER_SPEED, COYOTE_FRAMES,
} from "./mechanics/constants.js";
import {createBgRow} from "./mechanics/background.js";
import {resetGame} from "./mechanics/playerDamage.js";
import {updateEnemies, updateShells} from "./mechanics/enemyMovement.js";
import {createObjectHandlers} from "./mechanics/objectHandlers.js";
import {setupCollisionHandlers, setupSemisolidCollisionHandler} from "./mechanics/collisionHandlers.js";
import {createCheckpointState} from "./mechanics/checkpoints.js";
import { THEMES, DEFAULT_THEME } from "./mechanics/themes.js";

var config = {
  type: Phaser.AUTO,
  width: 1536,
  height: 768,
  physics: {
    default: "matter",
    matter: {
      // Use the tuned GRAVITY constant instead of the old sluggish 0.9.
      gravity: { y: GRAVITY },
      debug: false,
    },
  },
  scene: {
    key: "main",
    preload: preload,
    create: create,
    update: update,
  },
};

var map;
var player;
var cursors;
var groundLayer;
var footSensor;
var completeLevel = null; // assigned in create() — captures scene context
var enemies = []; // active enemy sprites
var shells = []; // active shell sprites
var doors = []; // door image pairs { bottom, top, x, y, tileSize }
var damageBodies; // Set of body.id values that deal damage to the player
var isThumbnailMode = false;
var checkpointState = createCheckpointState();
var levelCheckpoints = [];
var currentTheme = DEFAULT_THEME;
const BG_ROOT = "assets/background/overworld";
const BG_PATHS = {
  // shared
  bg_sky_solid:          `${BG_ROOT}/background_solid_sky.png`,
  bg_clouds:             `${BG_ROOT}/background_clouds.png`,
  // ground / snow / stone / castle scenery
  bg_ground_fade_trees:  `${BG_ROOT}/themes/ground/background_fade_trees.png`,
  bg_ground_fade_hills:  `${BG_ROOT}/themes/ground/background_fade_hills.png`,
  bg_ground_color_trees: `${BG_ROOT}/themes/ground/background_color_trees.png`,
  // desert (sand theme)
  bg_desert_fade:        `${BG_ROOT}/themes/desert/background_fade_desert.png`,
  // mushroom (dirt theme)
  bg_mushroom_fade:      `${BG_ROOT}/themes/mushroom/background_fade_mushrooms.png`,
};

const PLAYER_PATHS = {
  player_green:  { png: "assets/player/green/alienGreen.png",  json: "assets/player/green/alienGreen.json"  },
  player_beige:  { png: "assets/player/beige/alienBeige.png",  json: "assets/player/beige/alienBeige.json"  },
  player_blue:   { png: "assets/player/blue/alienBlue.png",   json: "assets/player/blue/alienBlue.json"   },
  player_pink:   { png: "assets/player/pink/alienPink.png",   json: "assets/player/pink/alienPink.json"   },
  player_yellow: { png: "assets/player/yellow/alienYellow.png", json: "assets/player/yellow/alienYellow.json" },
};

// All mutable boolean / numeric game-state flags live here so they can be
// passed by reference to extracted mechanics functions.
const state = {
    isSmall: false,
    isInvincible: false,
    isOnGround: false,
    knockbackFrames: 0,
    isDying: false,
    isLevelComplete: false,
    doorOpen: false,
    // Jump-state tracking needed for variable jump height.
    // jumpHoldFrames counts how many consecutive frames the jump key has been
    // held while the player is rising; resets to 0 on each new jump.
    // jumpKeyWasDown lets us detect a *fresh* press (edge, not level).
    jumpHoldFrames: 0,
    jumpKeyWasDown: false,
    deathEventFired: false,
    // Spawn coordinates for checkpoint respawning
    spawnX: 0,
    spawnY: 0,
};

var mapDataObj = null;

function preload() {

  this.load.setBaseURL('/');
  

  if (mapDataObj) {
    
    // remap gids to right theme
    const targetBase = currentTheme.tileset_index ?? DEFAULT_THEME.tileset_index;
    const offset = targetBase - DEFAULT_THEME.tileset_index;
    if (offset != 0){
      //clone map
      const remapped = JSON.parse(JSON.stringify(mapDataObj));

      for (const layer of remapped.layers) {
        if (layer.type === "tilelayer" && layer.data) {
          layer.data = layer.data.map(gid => {
            if (gid === 0) return 0;
            const frame = gid - 1; // 0-based
            if (frame >= DEFAULT_THEME.tileset_index && frame <= DEFAULT_THEME.tileset_index + 27) {
              return gid + offset; // shift to equivalent tile in target theme
            }
            return gid; // leave non-terrain GIDs (boxes, enemies, doors) untouched
          });
        }
      }

      this.cache.tilemap.add("map", {
        format: Phaser.Tilemaps.Formats.TILED_JSON,
        data: remapped
      });
    }else{
      //already ground just use map
      this.cache.tilemap.add("map", {
        format: Phaser.Tilemaps.Formats.TILED_JSON,
        data: mapDataObj
      });
    }

  }
  else {
    this.load.tilemapTiledJSON("map", "assets/map1.json");
  }


  // background layers (4 vertically stacked images)

  const bgKeys = [...new Set(currentTheme.backgrounds)];
  for (const key of bgKeys) {
    const path = BG_PATHS[key];
    if (path) {
      this.load.image(key, path);
    } else {
      console.warn(`[preload] No path found for background key "${key}"`);
    }
  }
  


  // tiles in spritesheet
  this.load.spritesheet("tiles", "assets/tiles.png", {
    frameWidth: 128,
    frameHeight: 128,
    margin: 0,
    spacing: 1
  });

  // coin images for spinning animation
  this.load.image("coin_gold", "assets/coin/coin_gold.png");
  this.load.image("coin_gold_side", "assets/coin/coin_gold_side.png");
  // saw enemy images
  this.load.image("saw_a", "assets/enemies/saw/saw_a.png");
  this.load.image("saw_b", "assets/enemies/saw/saw_b.png");
  // slime enemy animations
  this.load.atlas(
    "slime_normal",
    "assets/enemies/slime_normal.png",
    "assets/enemies/slime_normal.json",
  );
  // snail enemy animations
  this.load.atlas(
    "snail",
    "assets/enemies/snail.png",
    "assets/enemies/snail.json",
  );

  // player animations
  const playerKey = currentTheme.player;
  const playerPaths = PLAYER_PATHS[playerKey];
  if (playerPaths) {
    this.load.atlas(playerKey, playerPaths.png, playerPaths.json);
  } else {
    console.warn(`[preload] No paths found for player key "${playerKey}"`);
  }

  
}

function create() {
    // reset state on scene (re)start
    state.isSmall = false;
    state.isInvincible = false;
    state.isDying = false;
    state.isLevelComplete = false;
    state.doorOpen = false;
    state.knockbackFrames = 0;
    state.jumpHoldFrames = 0;
    state.coyoteFrames = 0;
    state.jumpKeyWasDown = false;
    state.deathEventFired = false;
    completeLevel = null;
    enemies = [];
    shells = [];
    doors = [];


  map = this.make.tilemap({ key: "map" });

  // tiles for the ground layer
  var groundTiles = map.addTilesetImage("tiles");
  // create the ground layer
  groundLayer = map.createLayer("World", groundTiles, 0, 0);

  // Enable collision on every non-empty tile.
  groundLayer.setCollisionByExclusion([-1]);
  // convert tilemap layer collisions to Matter bodies
  this.matter.world.convertTilemapLayer(groundLayer);

  // Label every Matter body with the tile's Tiled type string so collision
  // handlers can identify it (e.g. "Semisolid", "BoxDouble").
  // Semisolid tiles additionally get their own collision category so the
  // player can jump through them from below (see beforeupdate mask logic).
  groundLayer.forEachTile((tile) => {
    if (tile.physics.matterBody) {
      const tileset = tile.tileset;
      const tileData = tileset.tileData[tile.index - tileset.firstgid];
      const label = tileData?.type ?? "tile";
      const body = tile.physics.matterBody.body;
      body.label = label;
      // Tiles with a non-convex `objectgroup` polygon (e.g. the Damage spike)
      // become compound bodies; Matter reports collisions on the child parts,
      // so the label has to be propagated to every part — not just the root —
      // otherwise checks like `otherBody.label === "Damage"` always miss.
      if (body.parts && body.parts.length > 1) {
        for (const part of body.parts) part.label = label;
      }
      if (label === "Semisolid") {
        body.collisionFilter.category = CATEGORY_SEMISOLID;
      }
    }
  });

    // Render tile objects from object layers (objects that have a gid).
    // Tiled tile-objects anchor at bottom-left; Phaser images anchor at center,
    // so subtract half the height to convert.
    //
    // Add a handler to OBJECT_HANDLERS to support a new type.
    // Objects whose type is not listed here are silently skipped.
    const destructibles = new Map(); // body.id → { img, body }
    const coinMap = new Map(); // body.id → coin sprite
    const checkpointSprites = new Map(); // body.id → { sprite, idx }
    damageBodies = new Set(); // body.id for damage-dealing objects (module-level)

  // Spawn position – overridden by the Start_Flag handler if one exists.
  const spawn = { x: 200, y: 200 };

    const groundTileset = map.getTileset("tiles");
    const OBJECT_HANDLERS = createObjectHandlers(this, groundTileset, {
        destructibles,
        coinMap,
        enemies,
        shells,
        doors,
        damageBodies,
        spawn,
        checkpointState,
        checkpointSprites,
    });
    const transformShellToSnail = OBJECT_HANDLERS._transformShellToSnail;
    map.objects.forEach((objLayer) => {
        objLayer.objects.forEach((obj) => {
            if (obj.gid === undefined) return;
            const frame = obj.gid - groundTileset.firstgid;
            const type = obj.type || groundTileset.tileData[frame]?.type;
            const handler = OBJECT_HANDLERS[type];
            if (!handler) return;
            const x = obj.x + obj.width / 2;
            const y = obj.y - obj.height / 2;
            handler(this, obj, frame, x, y);
        });
    });

    const respawn = checkpointState.getActivePosition({x: spawn.x, y: spawn.y});
    spawn.x = respawn.x;
    spawn.y = respawn.y;
    state.spawnX = respawn.x;
    state.spawnY = respawn.y;

  completeLevel = () => {
    if (state.isLevelComplete) return;
    state.isLevelComplete = true;

    // Notify Vue immediately so the attempt is recorded even if the user
    // navigates away before the door animation finishes.
    EventBus.emit("LevelCompleted");

      // Reset checkpoint state so next playthrough starts fresh
    checkpointState.reset();

    // Freeze enemies and shells.
    for (const e of enemies) e.setVelocity(0, 0);
    for (const s of shells) {
      s.setVelocity(0, 0);
      s.isMoving = false;
    }

    // Detach player from physics so tweens can move it freely.
    player.setStatic(true);
    player.setVelocity(0, 0);

    // Find the closest open door to tween towards.
    const door = doors.reduce(
      (best, d) =>
        Math.abs(player.x - d.x) < Math.abs(player.x - best.x) ? d : best,
      doors[0],
    );
    const doorCenterX = door.x;

    // 1. Slide player to the horizontal centre of the door's bottom tile.
    this.tweens.add({
      targets: player,
      x: doorCenterX,
      duration: 400,
      ease: "Quad.easeInOut",
      onComplete: () => {
        // 2. Shrink and fade — player disappears into the door.
        this.tweens.add({
          targets: player,
          alpha: 0,
          scaleX: 0,
          scaleY: 0,
          duration: 300,
          ease: "Quad.easeIn",
          onComplete: () => {
            this.cameras.main.flash(500, 255, 255, 255);
          },
        });
      },
    });
  };

  // Open all doors when the clear condition is met.
  const openDoors = () => {
    state.doorOpen = true; // readable from update()
    const openFrame = parseInt(
      Object.entries(groundTileset.tileData).find(
        ([, d]) => d.type === "Door_Open",
      )?.[0],
    );
    const openTopFrame = parseInt(
      Object.entries(groundTileset.tileData).find(
        ([, d]) => d.type === "Door_Open_Top",
      )?.[0],
    );
    for (const door of doors) {
      if (!isNaN(openFrame)) door.bottom.setFrame(openFrame);
      if (!isNaN(openTopFrame) && door.top) door.top.setFrame(openTopFrame);
    }
  };
  EventBus.on("ClearConditionCompleted", openDoors);
  this.events.once(Phaser.Scenes.Events.SHUTDOWN, () => {
    EventBus.off("ClearConditionCompleted", openDoors);
  });

  var mapWidth = map.widthInPixels;
  var gameHeight = map.heightInPixels;

  if (!isThumbnailMode) {
    // create repeating background layers (4 vertically stacked, each 1/4 height)
    // TileSprite tiles the SOURCE texture, so we use regular images scaled to fit
    var sliceH = gameHeight / 4;

     currentTheme.backgrounds.forEach((key, i) => {
      createBgRow(this, sliceH * i, key, -(4 - i), mapWidth, sliceH);
    });
  }
  else {
    createBgRow(this, 0, currentTheme.backgrounds[0], -4, mapWidth, gameHeight);
  }

  // set the boundaries of our game world
  this.matter.world.setBounds(
    0,
    0,
    map.widthInPixels,
    map.heightInPixels + 200, // extend bottom so player can fall off
    64,
    true, // left
    true, // right
    false, // top  – open so player can jump through
    false, // bottom – open so player can fall off
  );
  // Let enemies walk through the left wall so they disappear off-screen.
  if (this.matter.world.walls.left) {
    this.matter.world.walls.left.collisionFilter.mask &= ~CATEGORY_ENEMY;
  }

  // create the player sprite at the spawn point set by Start_Flag (or default)
  const playerKey = currentTheme.player;
  player = this.matter.add.sprite(spawn.x, spawn.y, playerKey);

  if (isThumbnailMode) player.visible = false;

  player.setDisplaySize(128, 128); // fit a 128x128 tile
  // No bounce – Mario lands cleanly with no rubber-ball rebound.
  player.setBounce(0);
  player.setFixedRotation();
  player.setAngularVelocity(0);
  // hard lock rotation at the Matter body level
  player.body.inertia = Infinity;
  player.body.inverseInertia = 0;
  player.setOrigin(0.5, 0.5);

  // Narrow the collision body to match the foot sensor width (40% of the
  // sprite).  This keeps the hitbox tight so the player doesn't snag on
  // tile edges with the sides of the sprite art.
  player.setRectangle(player.displayWidth * 0.55, player.displayHeight - 8, {
    label: "player",
  });

  // create a sensor at the player's feet to detect ground contact.
  // Taller height (16px) makes it resilient to small positional offsets
  // that can occur after a jump when the sensor lags a frame behind.
  footSensor = this.matter.add.rectangle(
    player.x,
    player.y + player.displayHeight / 2 + 2,
    player.displayWidth * 0.5,
    16,
    { isSensor: true, label: "playerSensor" },
  );

    // update semisolid pass-through mask before each physics step
    this.matter.world.on("beforeupdate", () => {
        if (state.isDying) {
            // During the death arc the player must fly through everything.
            player.body.collisionFilter.mask = 0;
            footSensor.collisionFilter.mask = 0;
            return;
        }
        // The semisolid platform behaves either as normal ground or as a pass-through platform.
        // This gets decided by SemisolidCollisionHandler
        const mask = CATEGORY_DEFAULT | CATEGORY_SEMISOLID;
        // Always collide with enemies (damage + stomp); foot sensor excludes
        // them so enemies don't register as ground.
        player.body.collisionFilter.mask =
            mask | CATEGORY_ENEMY | CATEGORY_COIN | CATEGORY_DOOR;
        footSensor.collisionFilter.mask = mask;
    });

    setupCollisionHandlers(this, {
        player,
        state,
        destructibles,
        coinMap,
        enemies,
        shells,
        damageBodies,
        groundTileset,
        transformShellToSnail,
        checkpointState,
        checkpointSprites,
    });

    //Decides semiplatofrm behavior
    setupSemisolidCollisionHandler(this, player);

  // player walk animation
  this.anims.create({
    key: "walk",
    frames: this.anims.generateFrameNames(playerKey, {
      prefix: "p1_walk",
      start: 1,
      end: 11,
      zeroPad: 2,
    }),
    frameRate: 15,
    repeat: -1,
  });
  // idle with only one frame, so repeat is not needed
  this.anims.create({
    key: "idle",
    frames: [{ key: playerKey, frame: "p1_stand" }],
    frameRate: 10,
  });

  cursors = this.input.keyboard.createCursorKeys();

  // set bounds so the camera won't go outside the game world
  this.cameras.main.setBounds(0, 0, map.widthInPixels, map.heightInPixels);
  // zoom to fit map height exactly (no black bars), which shows 24 blocks wide at 1536px canvas
  this.cameras.main.setZoom(this.cameras.main.height / map.heightInPixels);
  // make the camera follow the player
  this.cameras.main.startFollow(player);

    EventBus.emit("LevelStarted", {
        startedFromCheckpoint: checkpointState.activeIndex,
    });
}

function update(time, delta) {
    // Query ground contact directly: check whether a point 4 px below the
    // player's feet overlaps any solid body.  This is frame-accurate and
    // immune to the event-ordering / sensor-sleep issues that plagued the
    // old groundContacts counter approach.  Check if either the center or one of the edges touches the ground
    {
        const MatterLib = Phaser.Physics.Matter.Matter;
        const feetY = player.y + player.displayHeight / 2 + GROUND_CHECK_OFFSET;
        const allBodies = MatterLib.Composite.allBodies(
            this.matter.world.localWorld,
        ).filter((b) => b !== player.body && b !== footSensor);
        state.isOnGround =
            MatterLib.Query.point(allBodies, {x: player.x, y: feetY}).length > 0 ||
            MatterLib.Query.point(allBodies, {x: player.body.bounds.min.x, y: feetY}).length > 0 ||
            MatterLib.Query.point(allBodies, {x: player.body.bounds.max.x, y: feetY}).length > 0
    }

  // Pre-compute the set of solid bodies used for enemy/shell wall queries.
  // Enemies, coins, the player body and foot sensor are excluded so they
  // don't count as obstacles for pathfinding purposes.
  const groundBodies = Phaser.Physics.Matter.Matter.Composite.allBodies(
    this.matter.world.localWorld,
  ).filter(
    (b) =>
      b.label !== "enemy" &&
      b.label !== "coin" &&
      b !== player.body &&
      b !== footSensor,
  );

  // Enemies and shells move independently of the player state.
  updateEnemies(this, enemies, damageBodies, map, groundBodies);
  updateShells(this, shells, damageBodies, map, groundBodies);

  // When the level is complete, freeze everything and skip input.
  if (state.isLevelComplete) {
    player.setAngularVelocity(0);
    player.setAngle(0);
    return;
  }

  // Check if player has entered an open door.
  if (state.doorOpen) {
    for (const door of doors) {
      const doorCenterY = door.y - door.tileSize / 2;
      if (
        Math.abs(player.x - door.x) < door.tileSize * 0.5 &&
        Math.abs(player.y - doorCenterY) < door.tileSize
      ) {
        completeLevel();
        break;
      }
    }
  }

  // During the death animation let physics run freely; skip all input logic.
  if (state.isDying) {

    if (!state.deathEventFired) {
      state.deathEventFired = true
      EventBus.emit("Death")
    }

    player.setAngularVelocity(0);
    player.setAngle(0);
    player.anims.play("idle", true);
    return;
  }

  // Sample current velocity once at the top of the frame.
  // By the time update() runs, Matter has already applied gravity for this
  // step, so these values include that contribution.
  var vx = player.body.velocity.x;
  var vy = player.body.velocity.y;

  var speed = cursors.shift.isDown ? RUN_SPEED : WALK_SPEED;

  // Keep the foot sensor glued directly under the player body.
  Phaser.Physics.Matter.Matter.Body.setPosition(footSensor, {
    x: player.x,
    y: player.y + player.displayHeight / 2,
  });

  // Force rotation lock every frame (prevents tilting on wall contacts).
  player.setAngularVelocity(0);
  player.setAngle(0);

    // ── Horizontal movement ───────────────────────────────────────────────
    if (state.knockbackFrames > 0) {
        // During knockback the player cannot steer; velocity decays naturally.
        state.knockbackFrames--;
        player.setVelocityX(vx * H_DECEL);
        player.anims.play("idle", true);
    } else if (cursors.left.isDown) {
        player.setVelocityX(-speed);
        player.anims.play("walk", true);
        player.flipX = true; // mirror sprite to face left
    } else if (cursors.right.isDown) {
        player.setVelocityX(speed);
        player.anims.play("walk", true);
        player.flipX = false;
    } else {
        // Decelerate instead of stopping instantly.
        // Multiplying by H_DECEL each frame bleeds speed off quickly but
        // gives a short, perceptible skid – like Mario on a normal surface.
        let newVx = vx * H_DECEL;

        if (Math.abs(newVx) < MIN_CHARACTER_SPEED) {
            newVx = 0;
        }

        player.setVelocityX(newVx);
        player.anims.play("idle", true);
    }

    // ── Coyote Time ────────────
    if (state.isOnGround) {
        // While touching ground, keep the grace period refreshed
        state.coyoteFrames = COYOTE_FRAMES;
    } else {
        // While in the air, count down to zero
        state.coyoteFrames = Math.max(0, state.coyoteFrames - 1);
    }

  // ── Variable-height jump ──────────────────────────────────────────────
  // Detect a *fresh* key press (edge trigger, not a sustained hold).
  // This prevents the player from holding jump across a landing to bounce.
  var jumpJustPressed = cursors.up.isDown && !state.jumpKeyWasDown;
  state.jumpKeyWasDown = cursors.up.isDown;

    const canJump = state.isOnGround || state.coyoteFrames > 0;

    if (jumpJustPressed && canJump) {  
        // Initial impulse: sets upward velocity immediately on key press.
        player.setVelocityY(JUMP_VY);
        state.jumpHoldFrames = 0; // reset the hold counter for this new jump
    } else if (
        cursors.up.isDown &&
        vy < 0 &&
        state.jumpHoldFrames < JUMP_HOLD_MAX_FRAMES
    ) {
        // Jump key held while still rising: apply a small extra upward push
        // each frame.  This is what creates variable jump height – tap for a
        // short hop, hold for a full arc (up to JUMP_HOLD_MAX_FRAMES frames).
        player.setVelocityY(vy + JUMP_HOLD_FORCE);
        state.jumpHoldFrames++;
    } else if (!cursors.up.isDown) {
        // Key released before reaching the hold limit: exhaust the counter so
        // the hold extension doesn't resume if the player re-presses mid-air.
        state.jumpHoldFrames = JUMP_HOLD_MAX_FRAMES;
    }

  // ── Fast fall (asymmetric gravity arc) ────────────────────────────────
  // Re-read vy so we see any velocity set by the jump block above.
  // When the player is descending (vy > 0), add an extra downward push on
  // top of the base gravity.  This makes the fall arc steeper than the
  // rise arc – the defining "floats up / plummets down" trait of Mario.
  var vyNow = player.body.velocity.y;
  if (vyNow > 0 && !state.isOnGround) {
    player.setVelocityY(Math.min(vyNow + FALL_BOOST, MAX_FALL_VY));
  }

  // ── Fall-off detection ────────────────────────────────────────────────
  if (!state.isDying && player.y > map.heightInPixels) {

    if (!state.deathEventFired) {
      state.deathEventFired = true
      EventBus.emit("Death")
    }

    resetGame(this, player, state, true); // fell off - skip death animation
    }
}

const StartGame = (parent, width, height, mapData, isThumbnail, themeKey) => {
    if (mapData) {
        mapDataObj = mapData ?? null;
        currentTheme = THEMES[themeKey] || DEFAULT_THEME;
        levelCheckpoints = Array.isArray(mapData.checkpoints) ? mapData.checkpoints : [];
    }
    isThumbnailMode = isThumbnail;
    checkpointState = createCheckpointState({checkpoints: levelCheckpoints});
    return new Phaser.Game({...config, parent, width, height});
};

export default StartGame;
