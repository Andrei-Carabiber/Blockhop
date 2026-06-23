const BACKEND_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

async function parseResponse(response, defaultMessage) {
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
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

const fetchOpts = {
  credentials: "include",
  headers: { "Content-Type": "application/json" },
};

function encodeQueryParams(criteria) {
  const params = new URLSearchParams();
  Object.entries(criteria).forEach(([key, value]) => {
    if (value !== undefined && value !== null) {
      params.append(key, value);
    }
  });
  return params;
}

export default {
  /**
   * Fetches all levels created by the authenticated user.
   *
   * @returns {Promise<Array>} list of levels created by the user
   */
  async getLevelsCreatedByUser() {
    const response = await fetch(
      `${BACKEND_URL}/levels/my`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch created levels");
  },

  /**
   * Fetches a single level by its ID.
   *
   * @param {string} levelId - the ID of the level
   * @returns {Promise<Object>} the level object
   */
  async getLevelById(levelId) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch level");
  },

  /**
   * Creates a new level with the given metadata.
   *
   * @param {string} title - the title of the level
   * @param {string} description - the description of the level
   * @param {Object} clearCondition - the clear condition object
   * @param {string} [theme="GROUND"] - the theme of the level
   * @returns {Promise<Object>} the newly created level
   */
  async createLevel(title, description, clearCondition, theme = "GROUND") {
    const response = await fetch(`${BACKEND_URL}/levels`, {
      method: "POST",
      ...fetchOpts,
      body: JSON.stringify({ title, description, clearCondition, theme }),
    });
    return parseResponse(response, "Failed to create level");
  },

  /**
   * Updates the metadata of an existing level.
   *
   * @param {string} levelId - the ID of the level to update
   * @param {string} title - the new title
   * @param {string} description - the new description
   * @param {Object} clearCondition - the new clear condition
   * @param {string} [theme] - the new theme (optional)
   * @param {Array}  [checkpoints] - the new checkpoint list (optional)
   * @returns {Promise<Object>} the updated level
   */
  async updateLevelProperties(levelId, title, description, clearCondition, theme, checkpoints) {
    const body = { newTitle: title, newDescription: description, newCondition: clearCondition };
    if (theme !== undefined) {
      body.theme = theme;
    }
    if (checkpoints !== undefined) {
      body.checkpoints = checkpoints;
    }
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}`, {
      method: "PATCH",
      ...fetchOpts,
      body: JSON.stringify(body),
    });
    return parseResponse(response, "Failed to update level");
  },

  /**
   * Uploads a thumbnail for a level.
   *
   * @param {string} levelId - the ID of the level to update
   * @param {Object} blob - the thumbnail blob
   * @returns {Promise<Object>} the updated level
   */
  async uploadLevelThumbnail(levelId, blob) {
    const formData = new FormData();
    formData.append('thumbnail', blob, 'level-thumbnail.png');

    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/thumbnail`, {
      method: "POST",
      credentials: "include",
      body: formData
    });

    return parseResponse(response, "Failed to upload thumbnail");
  },

  /**
   * Publishes a level, making it visible to all players.
   *
   * @param {string} levelId - the ID of the level to publish
   * @returns {Promise<Object>} the updated level
   */
  async publishLevel(levelId) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/publish`, {
      method: "POST",
      ...fetchOpts,
    });
    return parseResponse(response, "Failed to publish level");
  },

  /**
   * Unpublishes a level, hiding it from players.
   *
   * @param {string} levelId - the ID of the level to unpublish
   * @returns {Promise<Object>} the updated level
   */
  async unpublishLevel(levelId) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/unpublish`, {
      method: "POST",
      ...fetchOpts,
    });
    return parseResponse(response, "Failed to unpublish level");
  },

  /**
   * Duplicates an existing level owned by the authenticated user.
   *
   * @param {string} levelId - the ID of the level to duplicate
   * @returns {Promise<Object>} the newly created duplicate level
   */
  async duplicateLevel(levelId) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/duplicate`, {
      method: "POST",
      ...fetchOpts,
    });
    return parseResponse(response, "Failed to duplicate level");
  },

   /**
   * Deletes an existing level owned by the authenticated user.
   *
   * @param {string} levelId - the ID of the level to delete
   * @returns {Promise<void>}
   */
  async deleteLevel(levelId) {
      const response = await fetch(`${BACKEND_URL}/levels/${levelId}`, {
      method: "DELETE",
      ...fetchOpts,
    });
    await parseResponse(response, "Failed to delete level");  
  },

  /**
   * Fetches basic stats for the authenticated user
   * (number of levels played and completed).
   *
   * @returns {Promise<Object>} stats object with played and completed counts
   */
  async getUserStats() {
    const response = await fetch(
      `${BACKEND_URL}/stats/me`,
      { credentials: "include" }
    );
    return parseResponse(response, "Failed to fetch user stats");
  },



  /**
 * Searches for published levels matching the given criteria.
 * Undefined values are omitted from the query string.
 *
 * @param {Object} criteria - the search criteria
 * @param {number} [criteria.minClearRate]
 * @param {number} [criteria.maxClearRate]
 * @param {number} [criteria.minAttempts]
 * @param {number} [criteria.maxAttempts]
 * @param {string} [criteria.themes] - comma-separated theme names
 * @param {string} [criteria.q] - free-text query
 * @param {number} [criteria.maxResults]
 * @returns {Promise<Array>} list of matching levels
 */
async searchLevels(criteria = {}) {
  
  const params = encodeQueryParams(criteria);
  const response = await fetch(
    `${BACKEND_URL}/levels/search?${params}`,
    { credentials: "include" }
  );
  return parseResponse(response, "Failed to search levels");
},


/**
 * Returns a random published level matching the given criteria.
 * Undefined values are omitted from the query string.
 *
 * @param {Object} criteria - the search criteria (same fields as searchLevels)
 * @returns {Promise<Object>} a random matching level
 */
async randomMatch(criteria = {}) {
  const params = encodeQueryParams(criteria);
  const response = await fetch(
    `${BACKEND_URL}/levels/search/random?${params}`,
    { credentials: "include" }
  );
  return parseResponse(response, "Failed to fetch random level");
},


  


};