/**
 * playerDamage.js
 *
 * Handles the two-hit damage progression and scene restart:
 *   big player → (hit) → small player → (hit) → death → scene restart
 *
 * Both exported functions receive the Phaser scene as `scene` (replaces
 * `this`) and mutate `state` properties directly so the caller sees changes
 * in the same frame.
 */

import {
  DAMAGE_KNOCKBACK_FRAMES,
  DAMAGE_KNOCKBACK_X,
  DAMAGE_KNOCKBACK_Y, DEATH_LAUNCH_VY,
  PLAYER_SMALL_SCALE, RESTART_DELAY_DEATH_MS, RESTART_DELAY_FALL_MS,
  SHAKE_DAMAGE_DURATION_MS, SHAKE_DAMAGE_INTENSITY, SHAKE_DEATH_DURATION_MS, SHAKE_DEATH_INTENSITY,
  TILE_SIZE,
} from "./constants.js";
import {EventBus} from "../EventBus";

/**
 * React to the player touching a damage body.
 *
 * First hit: shrink to small form, apply knockback, flash invincibility.
 * Second hit: trigger death via resetGame().
 *
 * @param {Phaser.Scene} scene
 * @param {Phaser.Physics.Matter.Sprite} player
 * @param {{x: number}} damageSource  only the `x` coordinate is needed to
 *                                    determine knockback direction
 * @param {object} state  shared game-state flags
 * @param {object} [checkpointState]  checkpoint state for respawn position
 */
export function hitDamage(scene, player, damageSource, state, checkpointState) {
  if (state.isInvincible) return;

  if (!state.isSmall) {
    state.isSmall = true;
    state.isInvincible = true;

    player.setScale(PLAYER_SMALL_SCALE);

    // Strong knockback impulse away from the damage source.
    const knockbackX = player.x < damageSource.x ? -DAMAGE_KNOCKBACK_X : DAMAGE_KNOCKBACK_X;
    player.setVelocity(knockbackX, DAMAGE_KNOCKBACK_Y);
    state.knockbackFrames = DAMAGE_KNOCKBACK_FRAMES; // ~0.4 s of locked input at 60 fps
    scene.cameras.main.shake(SHAKE_DAMAGE_DURATION_MS, SHAKE_DAMAGE_INTENSITY);

    // Flash the player to show invincibility.
    scene.tweens.add({
      targets: player,
      alpha: { from: 0.3, to: 1 },
      duration: 100,
      repeat: 10,
      onComplete: () => {
        player.alpha = 1;
        state.isInvincible = false;
      },
    });
  } else {
    // Second hit: die.
    resetGame(scene, player, state, false, checkpointState);
  }
}

/**
 * Restart the scene when the player falls off the map or dies.
 *
 * @param {Phaser.Scene} scene
 * @param {Phaser.Physics.Matter.Sprite} player
 * @param {object}  state
 * @param {boolean} [fromFall=false]  true → instant restart (no animation);
 *                                    false → play the Mario-style death arc first
 * @param {object} [checkpointState]  checkpoint state for respawn position
 */
export function resetGame(scene, player, state, fromFall = false, checkpointState) {
  if (state.isDying) return; // already in progress
  state.isDying = true;
  state.isInvincible = true;
  state.isSmall = false;

  // Get respawn position from checkpoint system or spawn point
  const spawnPoint = { x: state.spawnX, y: state.spawnY };
  const respawnPos = checkpointState ? checkpointState.getActivePosition(spawnPoint) : spawnPoint;

  // Store the checkpoint index (for switching to correct attempt)
  const respawnCheckpointIndex = checkpointState ? checkpointState.activeIndex : null;

  if (fromFall) {
    // Fell off screen – no animation, respawn promptly.
    scene.time.delayedCall(RESTART_DELAY_FALL_MS, () => {
      respawnPlayer(scene, player, state, respawnPos);
      // Notify Vue that player respawned at checkpoint (for switching to existing attempt)
      EventBus.emit("PlayerRespawned", respawnCheckpointIndex);
    });
    return;
  }

  // Mario-style death: short camera shake, launch up, fall back down.
  scene.cameras.main.shake(SHAKE_DEATH_DURATION_MS, SHAKE_DEATH_INTENSITY);

  // Stop horizontal motion and launch sprite straight up.
  state.knockbackFrames = 0;
  player.setVelocity(0, DEATH_LAUNCH_VY);

  // Wait long enough for the arc to complete, then respawn.
  scene.time.delayedCall(RESTART_DELAY_DEATH_MS, () => {
    respawnPlayer(scene, player, state, respawnPos);
    // Notify Vue that player respawned at checkpoint (for switching to existing attempt)
    EventBus.emit("PlayerRespawned", respawnCheckpointIndex);
  });
}

/**
 * Respawn player at the specified position without restarting the scene.
 *
 * @param {Phaser.Scene} scene
 * @param {Phaser.Physics.Matter.Sprite} player
 * @param {object} state
 * @param {{x: number, y: number}} respawnPos
 */
function respawnPlayer(scene, player, state, respawnPos) {
  // Reset player state
  state.isDying = false;
  state.isInvincible = false;
  state.isSmall = false;
  state.knockbackFrames = 0;
  
  // Reset player position and physics
  player.setPosition(respawnPos.x, respawnPos.y);
  player.setVelocity(0, 0);
  player.setDisplaySize(TILE_SIZE, TILE_SIZE); // Reset to normal size
  player.alpha = 1; // Reset visibility
  
  // Flash player to indicate respawn
  scene.tweens.add({
    targets: player,
    alpha: { from: 0.3, to: 1 },
    duration: 100,
    repeat: 5,
    onComplete: () => {
      player.alpha = 1;
      state.isInvincible = false;
    },
  });
}
