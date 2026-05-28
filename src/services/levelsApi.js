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

function encodeQueryParams(criteria = {}) {
  const params = new URLSearchParams();

  Object.entries(criteria).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      params.append(key === "theme" ? "themes" : key, value);
    }
  });

  return params.toString();
}

export default {
  async searchLevels(criteria = {}) {
    const query = encodeQueryParams(criteria);
    const url = query
      ? `${BACKEND_URL}/levels/search?${query}`
      : `${BACKEND_URL}/levels/search`;

    const response = await fetch(url, {
      credentials: "include",
    });

    return parseResponse(response, "Failed to search levels");
  },

  async randomMatch(criteria = {}) {
    const query = encodeQueryParams(criteria);
    const url = query
      ? `${BACKEND_URL}/levels/search/random?${query}`
      : `${BACKEND_URL}/levels/search/random`;

    const response = await fetch(url, {
      credentials: "include",
    });

    return parseResponse(response, "Failed to fetch random level");
  },
};
