const BACKEND_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

async function parseResponse(response, defaultMessage) {
  if (!response.ok) {
    let backendMessage = "";
    try {
      backendMessage = (await response.text()).trim();
    } catch {
      backendMessage = "";
    }
    const error = new Error(backendMessage || defaultMessage);
    error.status = response.status;
    throw error;
  }
  return await response.json();
}

async function ensureOk(response, defaultMessage) {
  if (!response.ok) {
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
}

const fetchOpts = {
  credentials: "include",
  headers: { "Content-Type": "application/json" },
};

export default {
  /**
   * Gets the object layer.
   *
   * @param {string} levelId - the ID of the level
   * @returns {Promise<Object>} the object layer data
   */
  async getObjectLayer(levelId) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objectlayer`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch object layer");
  },

  /**
   * Fetches the object at a specific tile.
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate
   * @param {number} y - the y coordinate
   * @returns {Promise<Object>} the object at the given position
   */
  async getObjectAt(levelId, x, y) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch object");
  },

  /**
   * Adds a new object to the object layer.
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate
   * @param {number} y - the y coordinate
   * @param {string} type - the object type
   * @returns {Promise<Object>} the added object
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
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate
   * @param {number} y - the y coordinate
   * @param {string} objectType - the type of object being removed
   * @returns {Promise<Object>} the removed object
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
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate
   * @param {number} y - the y coordinate
   * @param {string} newContent - the new content value
   * @returns {Promise<Object>} the updated object
   */
  async updateObjectProperty(levelId, x, y, newContent) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`,
      {
        method: "PATCH",
        ...fetchOpts,
        body: JSON.stringify({ newContent }),
      }
    );
    return parseResponse(response, "Failed to update object property");
  },

  /**
   * Saves a batch of object layer operations with one backend request.
   *
   * @param {string} levelId - the ID of the level
   * @param {Array<Object>} ops - array of operations to apply
   *   each op: { type: 'add'|'remove'|'updateProperty', x, y, objectType?, newContent? }
   * @param {Function} [onProgress] - optional callback(completed, total)
   * @returns {Promise<void>}
   */
  async saveBatch(levelId, ops, onProgress) {
    if (ops.length === 0) {
      return;
    }

    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects/batch`, {
      method: "PATCH",
      ...fetchOpts,
      body: JSON.stringify({ operations: ops }),
    });
    await ensureOk(response, "Failed to save object layer changes");

    if (onProgress) {
      onProgress(ops.length, ops.length);
    }
  },
};
