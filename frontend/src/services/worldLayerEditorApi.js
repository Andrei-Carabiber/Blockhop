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
   * Gets the world layer.
   *
   * @param {string} levelId - the ID of the level
   * @returns {Promise<Object>} the world layer data
   */
  async getWorldLayer(levelId) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/world-layer`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch world layer");
  },

  /**
   * Updates a single tile in the world layer.
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate of the tile
   * @param {number} y - the y coordinate of the tile
   * @param {number} gid - the tile gid to set
   * @returns {Promise<Object>} the updated world layer
   */
  async updateTileInWorldLayer(levelId, x, y, gid) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer/tile`, {
      method: "PATCH",
      ...fetchOpts,
      body: JSON.stringify({ gid, pos: { x, y } }),
    });
    return parseResponse(response, "Failed to update the tile");
  },

  /**
   * Removes a tile from the world layer.
   *
   * @param {string} levelId - the ID of the level
   * @param {number} x - the x coordinate of the tile
   * @param {number} y - the y coordinate of the tile
   * @returns {Promise<Object>} the updated world layer
   */
  async removeTileFromWorldLayer(levelId, x, y) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer/tile`, {
      method: "DELETE",
      ...fetchOpts,
      body: JSON.stringify({ x, y }),
    });
    return parseResponse(response, "Failed to remove the tile");
  },

  /**
   * Saves a batch of world layer operations with one backend request.
   *
   * @param {string} levelId - the ID of the level
   * @param {Array<Object>} ops - array of operations to apply
   *   each op: { type: 'update'|'remove', x, y, gid? }
   * @param {Function} [onProgress] - optional callback(completed, total)
   * @returns {Promise<void>}
   */
  async saveBatch(levelId, ops, onProgress) {
    if (ops.length === 0) {
      return;
    }

    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/world-layer/batch`, {
      method: "PATCH",
      ...fetchOpts,
      body: JSON.stringify({ operations: ops }),
    });
    await ensureOk(response, "Failed to save world layer changes");

    if (onProgress) {
      onProgress(ops.length, ops.length);
    }
  },
};
