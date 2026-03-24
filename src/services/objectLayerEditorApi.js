const BACKEND_URL = "http://localhost:8080";

async function parseResponse(response, defaultMessage){
    if(!response.ok){
        const error = new Error(defaultMessage);
        error.status = response.status;
        throw error;
    }

    return await response.json();
}

export default{
    /**
     * Fetches the object at a specific tile.
     */
    async getObjectAt(levelId, x, y){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`);
        return await parseResponse(response, "Failed to fetch object");
    },

    /**
     * Adds a new object to the object layer.
     */
    async addObject(levelId, x, y, type, userId){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                x,
                y,
                type,
                userId
            })
        });

        return await parseResponse(response, "Failed to add object");
    },

    /** 
     * Removes an object from the object layer.
     */
    async removeObject(levelId, x, y, objectType, userId){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
            method: "DELETE",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                x,
                y,
                objectType,
                userId
            })
        });

        return await parseResponse(response, "Failed to remove object");
    },

    /** 
     * Updates the content/property of an existing object.
     */
    async updateObjectProperty(levelId, x, y, userId, newContent){
        const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`, {
            method: "PATCH",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                userId,
                newContent
            })
        });

        return await parseResponse(response, "Failed to update object property");
    }
};