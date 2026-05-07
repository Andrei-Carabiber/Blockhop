const API_URL = import.meta.env.VITE_BACKEND_URL ?? "http://localhost:8080";

async function getFetch(url, options = {}) {
    const res = await fetch(url, {
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    });

    if (res.status === 401) {
        return res;
    }

    if (!res.ok) {
        throw new Error(`error in request ${res.status}`);
    }

    return res;
}


export async function getFavorites() {
    const res = await getFetch(`${API_URL}/me/favorites`);

    if (res.status === 401) {
        return null;
    }

    return await res.json();
}


export async function addFavorite(levelId) {
    const res = await getFetch(`${API_URL}/me/favorites/${levelId}`, {
        method: 'POST'
    });

    if (res.status === 401) {
        return null;
    }
}


export async function removeFavorite(levelId) {
    const res = await getFetch(`${API_URL}/me/favorites/${levelId}`, {
        method: 'DELETE'
    });

    if (res.status === 401) {
        return null;
    }
}