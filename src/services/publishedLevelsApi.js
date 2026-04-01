import {request} from "@/services/apiClient.js";

/**
 * Fetches all published levels with sorting and ordering
 * @param {string} sort - Should match LevelSortType ('RATIO', 'ATTEMPTS')
 * @param {boolean} desc - True for DESC, false for ASC
 * @return {Promise<Array<Level>>} - A promise containing a list of levels
 */
export async function getAllLevels(sort = "ATTEMPTS", desc = true) {
    try {
        const order = desc ? "DESC" : "ASC";

        return await request(`/levels?sortBy=${sort}&order=${order}`);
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