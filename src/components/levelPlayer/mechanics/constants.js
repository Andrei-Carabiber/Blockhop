/**
 * constants.js
 *
 * Physics constants and collision-category bitmasks shared across all mechanics
 * modules.  Tune the values in this file to adjust game feel without touching
 * any game logic.
 */

// Collision categories for Matter.js bitmask filtering.
// Two bodies collide only when (A.category & B.mask) && (B.category & A.mask).
export const CATEGORY_DEFAULT = 0x0001; // regular tiles, world bounds, player
export const CATEGORY_SEMISOLID = 0x0002; // one-way platforms (collide from top only)
export const CATEGORY_ENEMY = 0x0004; // enemies – pass through the left world wall
export const CATEGORY_COIN = 0x0008; // coins – only interact with the player
export const CATEGORY_DOOR = 0x0010; // doors – sensor-only, only interact with the player

// ── ENGINE TUNING & SIZING ───────────────────────────────────────────────
//
// Core structural values defining the grid and world boundaries.

// Base dimension in pixels for square tiles and sprites
export const TILE_SIZE = 128;

// Fall distance in pixels before the player is considered dead
export const FALL_BUFFER = 200;

// Thickness in pixels of the invisible physics walls around the level
export const BOUNDS_THICKNESS = 64;

// Default start position if no Start_Flag is found on the map
export const DEFAULT_SPAWN_LOCATION = {x: 200, y: 200};

// How precisely centered the player must be to enter a door (ratio of tile width)
export const DOOR_ENTRY_TOLERANCE_RATIO = 0.5;

// ── MARIO-STYLE PHYSICS CONSTANTS ─────────────────────────────────────────
//
// The original gravity (0.9) and flat jump velocity (-20) produced a sluggish,
// "floaty" feel.  The values below are tuned to match three key traits of
// Super Mario Bros.:
//
//   1. STRONG GRAVITY  – snappy, weighted jumps; the player lands quickly.
//   2. VARIABLE JUMP   – tap for a short hop, hold for a full-height jump.
//   3. FAST FALL       – descents are noticeably steeper than ascents,
//                        giving the iconic "floats up / plummets down" arc.
//   4. HORIZONTAL SKID – brief deceleration instead of an instant stop.
//
// Matter.js gravity is measured in pixels/frame² (added to vy every step).

// Base gravity
export const GRAVITY = 2.5;

// Upward velocity applied the instant the player presses jump.
// Raised from -17 to -22 so a full held jump clears ~2.5 tiles of height.
export const JUMP_VY = -22;

// Extra upward impulse per held frame while still rising.
export const JUMP_HOLD_FORCE = -0.8;

// Maximum frames the jump-hold extension can last.
// Raised from 14 to 18 frames (~0.3 s at 60 fps) so full-height jumps
// feel rewarding to hold without cutting off too soon.
export const JUMP_HOLD_MAX_FRAMES = 18;

// Extra downward velocity added per frame while the player is falling.
// On top of base gravity this makes descents steeper than ascents.
export const FALL_BOOST = 0.8;

// Terminal velocity cap – prevents tunnelling through thin platforms.
export const MAX_FALL_VY = 18;

// Horizontal speeds in Matter velocity units (≈ pixels / frame).
export const WALK_SPEED = 8;
export const RUN_SPEED = 10;

// The minimum speed for a character. If the speed is lower than this, then it should be 0!
export const MIN_CHARACTER_SPEED = 0.25

// Fraction of horizontal speed kept per frame when no direction key is held.
// Values below 1 create a short skid before stopping (like Mario on ice).
// 0.80 gives a snappy but perceptible deceleration.
export const H_DECEL = 0.8;


//Number of frames in which you can jump while in air (not touching any ground)
export const COYOTE_FRAMES = 10;

// ── PLAYER HITBOX & SENSORS ───────────────────────────────────────────────
//
// Tolerances that dictate how forgiving the collision detection feels.

// Shrinks the player hitbox to 55% of the sprite width to prevent snagging
export const PLAYER_HITBOX_WIDTH_RATIO = 0.55;

// Shaves 8px off the height of the hitbox
export const PLAYER_HITBOX_HEIGHT_OFFSET = 8;

// Matches the foot sensor width to the body width (50% ratio)
export const PLAYER_FEET_SENSOR_WIDTH_RATIO = 0.5;

// Height of the ground-detecting foot sensor
export const PLAYER_FEET_SENSOR_HEIGHT = 16;

// How far down to offset the foot sensor from the center of the player
export const FOOT_SENSOR_Y_OFFSET = 2;

// How far below the player's feet to cast the ground-check point probe
export const GROUND_CHECK_OFFSET = 4;

// ── ENEMY TUNING ──────────────────────────────────────────────────────────

// Base movement speeds (pixels / frame)
export const SLIME_SPEED = 4;
export const SNAIL_SPEED = 2.5;
export const SHELL_SPEED = 15; // speed of a kicked shell

// Multiplier applied to original shell sprite size
export const SHELL_SCALE = 0.9;

// How long a kicked shell rests before popping back into a snail
export const SNAIL_RESPAWN_DELAY_MS = 5000;

// Speed drop required to trigger a "blocked path" wall collision
export const VELOCITY_BLOCK_THRESHOLD = 0.5;

// Pixels ahead of the sprite to cast the invisible wall-detecting probe
export const WALL_PROBE_OFFSET_X = 4;

// Pixels below the sprite center to cast the invisible cliff-detecting probe
export const CLIFF_PROBE_OFFSET_Y = 8;

// ── COLLISION & IMPACT TOLERANCES ─────────────────────────────────────────

// Any collision normal > 0.5 is considered a horizontal "side hit" rather than a vertical "stomp"
export const HORIZONTAL_CONTACT_THRESHOLD = 0.5;

// How forgiving the X-axis is when checking if an enemy was standing on a broken box
export const CRUSH_TOLERANCE_X = 8;

// How forgiving the Y-axis is when checking if an enemy was standing on a broken box
export const CRUSH_TOLERANCE_Y = 20;

// Rebound velocity multiplier when the player successfully stomps an enemy
export const STOMP_BOUNCE_MULTIPLIER = 0.6;

// Multiplier applied to the base tile size for the coin sprite
export const COIN_DISPLAY_SCALE = 0.6;

// How high a coin pops up when collected out of a box (multiplier of TILE_SIZE)
export const COIN_POP_HEIGHT_MULTIPLIER = 1.5;


// Vertical distance (px) below the top of a semisolid platform
// below which it behaves as a sensor (pass-through).
export const SEMISOLID_LANDING_TOLERANCE = 20;

// The y velocity threshold used to trigger pass-through behavior.
export const SEMISOLID_VELOCITY_THRESHOLD = -0.01;

// The downward velocity (falling speed) at which the engine starts
// applying extra tolerance to prevent "tunneling" (falling through
// a floor due to high speed/low frame rate).
export const FAST_FALL_THRESHOLD = 10;

// Multiplier applied to the landing tolerance during high-speed falls.
// This increases the "catch" area to ensure the physics engine has
// enough frames to resolve the collision before the player passes through.
export const FAST_FALL_TOLERANCE_MULTIPLIER = 2;

// ── PLAYER DAMAGE & KNOCKBACK ─────────────────────────────────────────────

// Visual scale multiplier when the player takes their first hit
export const PLAYER_SMALL_SCALE = 1.15;

// Horizontal force applied when taking damage
export const DAMAGE_KNOCKBACK_X = 14;

// Upward force applied when taking damage
export const DAMAGE_KNOCKBACK_Y = -10;

// Frames (at 60fps) that the player loses input control after taking damage
export const DAMAGE_KNOCKBACK_FRAMES = 25;

// ── DEATH & RESPAWN TIMING ────────────────────────────────────────────────

// Upward force applied during the "Mario death arc"
export const DEATH_LAUNCH_VY = -16;

// Delay before scene restart when the player falls off the bottom of the map
export const RESTART_DELAY_FALL_MS = 300;

// Delay before scene restart after the death animation finishes
export const RESTART_DELAY_DEATH_MS = 1500;


// ── CAMERA SHAKE EFFECTS ──────────────────────────────────────────────────
export const SHAKE_DAMAGE_DURATION_MS = 200;
export const SHAKE_DAMAGE_INTENSITY = 0.007;
export const SHAKE_DEATH_DURATION_MS = 150;
export const SHAKE_DEATH_INTENSITY = 0.012;