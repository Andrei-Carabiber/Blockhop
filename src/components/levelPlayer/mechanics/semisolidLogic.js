// Determines if a platform should be a sensor (pass-through) or solid.
import {
    FAST_FALL_TOLERANCE_MULTIPLIER,
    SEMISOLID_VELOCITY_THRESHOLD,
    SEMISOLID_LANDING_TOLERANCE,
    FAST_FALL_THRESHOLD
} from "@/components/levelPlayer/mechanics/constants.js";

export const semisolidShouldBeSensor = (playerBottom, platformTop, playerSpeed) => {
    //If moving upwards
    const isMovingUp = playerSpeed < SEMISOLID_VELOCITY_THRESHOLD;

    // 1. If moving up, always pass through
    if (isMovingUp) return true;

    //If going really fast, increase tolerance
    // (If you go too fast and FPS is too low, you might go through the platform)
    if (playerSpeed > FAST_FALL_THRESHOLD) {
        return  playerBottom > platformTop + FAST_FALL_TOLERANCE_MULTIPLIER * SEMISOLID_LANDING_TOLERANCE
    }

    // 2. If below the top (within tolerance), stay a sensor
    return playerBottom > platformTop + SEMISOLID_LANDING_TOLERANCE;
};