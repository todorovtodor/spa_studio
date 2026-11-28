// Every call to /api carries the JWT. When the server says the session is gone (expired or invalid token),
// the user is sent back to the login page. Imported once from index.js, so pages keep using plain fetch().
const originalFetch = window.fetch.bind(window);

window.fetch = async (input, init = {}) => {
    const url = typeof input === 'string' ? input : input.url;
    if (!url.startsWith('/api')) {
        return originalFetch(input, init);
    }

    const token = localStorage.getItem('jwtToken');
    const headers = new Headers(init.headers || {});
    if (token && !headers.has('Authorization')) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    const response = await originalFetch(input, { ...init, headers });

    if (response.status === 401 && token && !url.startsWith('/api/login')) {
        localStorage.clear();
        window.location.href = '/login';
    }
    return response;
};
