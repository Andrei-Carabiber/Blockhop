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

export default {
	/**
	 * Likes an existing level.
	 *
	 * @param {string} levelId - the ID of the level to like
	 * @returns {Promise<Object>} the updated reactions
	 */
	async addLike(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/like`, {
			method: "POST",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to like level");
	},

	/**
	 * Removes like from existing level.
	 *
	 * @param {string} levelId - the ID of the level to like
	 * @returns {Promise<Object>} the updated reactions
	 */
	async removeLike(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/like`, {
			method: "DELETE",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to like level");
	},

	/**
	 * Dislikes an existing level.
	 *
	 * @param {string} levelId - the ID of the level to dislike
	 * @returns {Promise<Object>} the updated reactions
	 */
	async addDislike(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/dislike`, {
			method: "POST",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to dislike level");
	},

	/**
	 * Removes dislike from existing level.
	 *
	 * @param {string} levelId - the ID of the level to dislike
	 * @returns {Promise<Object>} the updated reactions
	 */
	async removeDislike(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/dislike`, {
			method: "DELETE",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to dislike level");
	},

	/**
	 * Favorites an existing level.
	 *
	 * @param {string} levelId - the ID of the level to favorite
	 * @returns {Promise<Object>} the updated reactions
	 */
	async addFavorite(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/favorite`, {
			method: "POST",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to favorite level");
	},

	/**
	 * Removes favorite of existing level.
	 *
	 * @param {string} levelId - the ID of the level to favorite
	 * @returns {Promise<Object>} the updated reactions
	 */
	async removeFavorite(levelId) {
		const response = await fetch(`${BACKEND_URL}/levels/${levelId}/favorite`, {
			method: "DELETE",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to favorite level");
	},

	async getFavorites() {
		const response = await fetch(`${BACKEND_URL}/me/favorites`, {
			method: "GET",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to load favorites level");
	},

	async getLiked() {
		const response = await fetch(`${BACKEND_URL}/me/liked`, {
			method: "GET",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to load liked level");
	},

	async getDisliked() {
		const response = await fetch(`${BACKEND_URL}/me/disliked`, {
			method: "GET",
			...fetchOpts,
		});
		return parseResponse(response, "Failed to load disliked level");
	},
};
