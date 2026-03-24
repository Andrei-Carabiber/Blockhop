const BACKEND_URL = "http://localhost:8080";


/**
 * Tells the backend a user started a level
 */
export async function startAttempt(levelId) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/attempts`, {
        method: 'POST'
    });
    return await response.json();
}

/**
 * Tells the backend the level is finished
 */
export async function completeAttempt(levelId, attemptId) {
    const response = await fetch(`${BACKEND_URL}/attempts/${attemptId}/complete`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({
            levelId: levelId,
            endedAt: new Date().toISOString(),
        })
    });
    return await response.json();
}
