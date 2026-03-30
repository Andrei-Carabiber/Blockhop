const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? "http://localhost:8080";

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

const fetchOpts = {
  credentials: "include",
  headers: { "Content-Type": "application/json" },
};

export default {
  /**
   * Gets the object layer.
   */

  async getObjectLayer(levelId) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objectlayer`, {credentials: "include"});
    return await parseResponse(response, "Failed to fetch object layer");
  },

  /** 
   * Fetches the object at a specific tile.
   */
  async getObjectAt(levelId, x, y) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`, { credentials: "include" },
    );
    return parseResponse(response, "Failed to fetch object");
  },

  /** 
   * Adds a new object to the object layer.
   */
  async addObject(levelId, x, y, type) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
      method: "POST",
      ...fetchOpts,
      body: JSON.stringify({ x, y, type }),
    });
    return parseResponse(response, "Failed to add object");
  },

  /** 
   * Removes an object from the object layer.
   */
  async removeObject(levelId, x, y, objectType) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
      method: "DELETE",
      ...fetchOpts,
      body: JSON.stringify({ x, y, objectType }),
    });
    return parseResponse(response, "Failed to remove object");
  },

  /** 
   * Updates the content/property of an existing object.
   */
  async updateObjectProperty(levelId, x, y, newContent) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`,
      {
        method: "PATCH",
        ...fetchOpts,
        body: JSON.stringify({ newContent }),
      },
    );
    return parseResponse(response, "Failed to update object property");
  },
};
