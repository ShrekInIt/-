const base = (import.meta.env.VITE_API_BASE || '/api/v1').replace(/\/$/, '');
const authBase = (import.meta.env.VITE_AUTH_BASE || '/auth').replace(/\/$/, '');

export class ApiError extends Error {
    constructor(message, status = 0, fieldErrors = {}) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

// Access-токен хранится только в памяти вкладки. Refresh-токен лежит в httpOnly cookie,
// поэтому после перезагрузки страницы сессия восстанавливается запросом /auth/refresh.
let accessToken = null;
let refreshing = null;
let onUnauthorized = () => {
};

export function setAccessToken(token) {
    accessToken = token || null;
}

export function setUnauthorizedHandler(handler) {
    onUnauthorized = handler || (() => {
    });
}

export function queryString(params = {}) {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([key, value]) => {
        if (value !== '' && value !== null && value !== undefined) query.set(key, String(value));
    });
    return query.size ? `?${query}` : '';
}

async function send(url, {signal, ...options} = {}) {
    let response;
    try {
        response = await fetch(url, {
            ...options,
            credentials: 'same-origin',
            headers: {
                ...(options.body ? {'Content-Type': 'application/json'} : {}),
                ...(accessToken ? {Authorization: `Bearer ${accessToken}`} : {}),
                ...options.headers,
            },
            signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15000)]) : AbortSignal.timeout(15000),
        });
    } catch (error) {
        if (signal?.aborted) throw error;
        throw new ApiError('Сервер недоступен. Проверьте, что backend запущен, и повторите попытку.');
    }
    const text = await response.text();
    let data;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        throw new ApiError('Сервер вернул неожиданный ответ. Проверьте адрес backend.', response.status);
    }
    if (!response.ok) {
        throw new ApiError(data?.message || data?.detail || `Ошибка запроса (${response.status}).`, response.status, data?.fieldErrors);
    }
    return data;
}

// Параллельные запросы с истёкшим токеном ждут одно общее обновление.
export function refreshAccessToken() {
    refreshing ??= send(`${authBase}/refresh`, {method: 'POST'})
        .then((tokens) => {
            setAccessToken(tokens.accessToken);
            return tokens.accessToken;
        })
        .finally(() => {
            refreshing = null;
        });
    return refreshing;
}

// Запрос с токеном: при 401 один раз обновляет access-токен и повторяет запрос.
async function secured(url, options) {
    try {
        return await send(url, options);
    } catch (error) {
        if (error.status !== 401 || !accessToken) throw error;
        try {
            await refreshAccessToken();
        } catch {
            setAccessToken(null);
            onUnauthorized();
            throw new ApiError('Сессия завершена. Войдите снова.', 401);
        }
        return send(url, options);
    }
}

export function request(path, options) {
    return secured(`${base}${path}`, options);
}

export function authRequest(path, options, {withToken = false} = {}) {
    const url = `${authBase}${path}`;
    return withToken ? secured(url, options) : send(url, options);
}

export function entityApi(path) {
    return {
        list: (params, signal) => request(`/${path}${queryString(params)}`, {signal}),
        page: (params, signal) => request(`/${path}/page${queryString(params)}`, {signal}),
        get: (id, signal) => request(`/${path}/${encodeURIComponent(id)}`, {signal}),
        create: (data) => request(`/${path}`, {method: 'POST', body: JSON.stringify(data)}),
        update: (id, data) => request(`/${path}/${encodeURIComponent(id)}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        }),
        remove: (id) => request(`/${path}/${encodeURIComponent(id)}`, {method: 'DELETE'}),
    };
}
