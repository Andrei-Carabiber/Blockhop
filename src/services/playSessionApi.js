import {request} from "@/services/apiClient.js";

/**
 * Tells the backend a user started a level and returns AttemptDto
 */
export async function startAttempt(levelId, startedFromCheckpoint = false) {
    return await request(`/levels/${levelId}/attempts`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({startedFromCheckpoint}),
    });
}

/**
 * Tells the backend the level is finished
 */
export async function completeAttempt(levelId, attemptId, isSuccessful, coinsCollected, snailsKilled, slimesKilled, boxesBroken, startedFromCheckpoint = false) {
    return await request(`/attempts/${attemptId}/complete`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({
            levelId: levelId,
            endedAt: new Date().toISOString(),
            reachedEndGate: isSuccessful,
            coinsCollected: coinsCollected,
            snailsKilled: snailsKilled,
            slimesKilled: slimesKilled,
            boxesBroken: boxesBroken,
            startedFromCheckpoint: startedFromCheckpoint,
        })
    });
}
