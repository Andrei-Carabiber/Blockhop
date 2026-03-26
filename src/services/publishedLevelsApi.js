const BACKEND_URL = "http://localhost:8080";

/**
 * Fetches all published levels
 */
export async function getAllLevels(sort=popularity) {
    try {
        const res = await fetch(`${BACKEND_URL}/levels?sort=${sort}`);
        if (!res.ok) throw new Error("Failed to fetch levels");
        return await res.json();
    } catch (error) {
        console.error("Error in getAllLevels:", error);
        throw error;
    }
}

/**
 * Fetches a specific level's details
 */
export async function getLevelById(levelId) {
    try {
        const res = await fetch(`${BACKEND_URL}/levels/${levelId}`);
        if (!res.ok) throw new Error("Level not found");
        return await res.json();
    } catch (error) {
        console.error("Error in getLevelById:", error);
        throw error;
    }
}

/**
 * Fetches a level in playable format
 */
export async function getLevelPlayable(levelId) {
    try {
        const res = await fetch(`${BACKEND_URL}/levels/${levelId}/play`);
        if (!res.ok) throw new Error("Level not found");
        return await res.json();
    } catch (error) {
        console.error("Error in getLevelPlayable:", error);
        throw error;
    }
}