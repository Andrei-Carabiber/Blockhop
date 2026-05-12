/**
 * checkpoints.js
 *
 * Pure-JS state for the per-play-session checkpoint logic.
 *
 * One instance is created by `main.js#StartGame` for each fresh play
 * session.  The state survives `scene.restart()` (so the player respawns at
 * the last touched checkpoint after dying) and is rebuilt on every new
 * StartGame call.
 */
export function createCheckpointState({ checkpoints = [] } = {}) {
    const internal = Array.isArray(checkpoints)
        ? checkpoints.map((cp) => ({ x: cp.x, y: cp.y }))
        : [];

    let activeIndex = null;

    return {
        get activeIndex() {
            return activeIndex;
        },

        get count() {
            return internal.length;
        },

        setActive(index) {
            if (typeof index !== "number" || !Number.isInteger(index)) return false;
            if (index < 0 || index >= internal.length) return false;
            if (activeIndex === index) return false;
            activeIndex = index;
            return true;
        },

        reset() {
            activeIndex = null;
        },

        getActivePosition(spawnPoint) {
            if (activeIndex === null) return spawnPoint;
            const cp = internal[activeIndex];
            return { x: cp.x, y: cp.y };
        },
    };
}
