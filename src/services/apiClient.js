const BASE_URL = 'http://localhost:8080';

export async function request(endpoint, options = {}) {
    const url = `${BASE_URL}${endpoint}`;
    const defaultOptions = {
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        ...options,
    };

    const response = await fetch(url, defaultOptions);

    if (response.status === 401) {
        window.location.href = 'http://localhost:8080/oauth2/authorization/switch-edu-id';
        return;
    }

    if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        const errorMessage = errorData.message || `Error ${response.status}: ${response.statusText}`;

        throw new Error(errorMessage);
    }


    if (response.status === 204) return null;
    return await response.json();
}