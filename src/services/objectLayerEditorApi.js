const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? "http://localhost:8080";

async function parseResponse(response, defaultMessage) {
  if(!response.ok) {
    const text = await response.text();
    const error = new Error(text || defaultMessage);
    error.status = response.status;
    throw error;
  }
  return response.json();
}

const fetchOpts = {
  credentials: "include",
  headers: { "Content-Type": "application/json" },
};

export default {
  async getObjectAt(levelId, x, y) {
    const response = await fetch(
      `${BACKEND_URL}/levels/${levelId}/objects/${x}/${y}`,
      { credentials: "include" },
    );
    return parseResponse(response, "Failed to fetch object");
  },

  async addObject(levelId, x, y, type) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
      method: "POST",
      ...fetchOpts,
      body: JSON.stringify({ x, y, type }),
    });
    return parseResponse(response, "Failed to add object");
  },

  async removeObject(levelId, x, y, objectType) {
    const response = await fetch(`${BACKEND_URL}/levels/${levelId}/objects`, {
      method: "DELETE",
      ...fetchOpts,
      body: JSON.stringify({ x, y, objectType }),
    });
    return parseResponse(response, "Failed to remove object");
  },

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
