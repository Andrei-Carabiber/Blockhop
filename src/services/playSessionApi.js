import {request} from "@/services/apiClient.js";

/**
 * Tells the backend a user started a level
 */
export async function startAttempt(levelId) {
    return await request(`/levels/${levelId}/attempts`, {
        method: 'POST'
    });
}

/**
 * Tells the backend the level is finished
 */
export async function completeAttempt(levelId, attemptId) {
    return await request(`/attempts/${attemptId}/complete`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({
            levelId: levelId,
            endedAt: new Date().toISOString(),
        })
    });
}
