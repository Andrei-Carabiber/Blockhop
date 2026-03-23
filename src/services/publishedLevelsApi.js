const BACKEND_URL = "http://localhost:8080";

export default {
    /**
     * Fetches all published levels
     */
    async getAllLevels() {
        try {
            const res = await fetch(`${BACKEND_URL}/levels`);
            if (!res.ok) throw new Error("Failed to fetch levels");
            return await res.json();
        } catch (error) {
            console.error("Error in getAllLevels:", error);
            throw error;
        }
    },

    /**
     * Fetches a specific level's details
     */
    async getLevelById(levelId) {
        const res = await fetch(`${BACKEND_URL}/levels/${levelId}`);
        if (!res.ok) throw new Error("Level not found");
        return await res.json();
    }
};