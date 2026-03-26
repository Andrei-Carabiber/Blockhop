const BACKEND_URL = "http://localhost:8080";

async function parseResponse(response, defaultMessage){
    if(!response.ok){
        let backendMessage = "";

        try {
            backendMessage = (await response.text()).trim();
        } catch (error) {
            backendMessage = "";
        }

        const error = new Error(backendMessage || defaultMessage);
        error.status = response.status;
        throw error;
    }

    return await response.json();
}

export default{
    /**
     * Gets the world layer.
     */

    async getWorldLayer(levelId){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer`);
        return await parseResponse(response, "Failed to fetch world layer");
    },


    /**
     * Updates the tile in the world layer.
     */
    async updateTileInWorldLayer(levelId, x, y, gid){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer/tile`, {
            method: "PATCH",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                gid: gid,
                pos: {
                    x,
                    y
                }
            })
        });

        return await parseResponse(response, "Failed to update the tile");
    },

    /**
     * Removes a tile from the world layer.
     */
    async removeTileFromWorldLayer(levelId, x, y){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer/tile`, {
            method: "DELETE",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                x,
                y
            })
        });

        return await parseResponse(response, "Failed to remove the tile");
    }
};