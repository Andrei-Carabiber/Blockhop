const API_URL = 'http://localhost:8080';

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
        return { unauthorized: true };
    }

    if (!res.ok) {
        throw new Error(`error in request ${res.status}`);
    }

    return res;
}

// /me
export async function getAuthenticatedUser() {
    const res = await getFetch(`${API_URL}/me`);

    if (res.status === 401) {
        return null;
    }

    return await res.json();
}


// /myprofile
export async function getMyProfile() {
    const res = await getFetch(`${API_URL}/myprofile`);

    if (res.status === 401) {
        return null; 
    }

    return await res.json();
}


// /logout
export async function logout() {
    const res = await getFetch(`${API_URL}/logout`, {
        method: 'POST'
    });

    return true;
}