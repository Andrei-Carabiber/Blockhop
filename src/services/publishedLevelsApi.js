import {request} from "@/services/apiClient.js";

/**
 * Fetches all published levels
 */
export async function getAllLevels(sort=popularity) {
    try {
        return await request(`/levels?sort=${sort}`);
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
        return await request(`/levels/${levelId}`);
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
        return await request(`/levels/${levelId}/play`);
    } catch (error) {
        console.error("Error in getLevelPlayable:", error);
        throw error;
    }
}