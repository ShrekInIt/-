import {afterEach, describe, expect, it, vi} from 'vitest';
import {entityApi, queryString, request, setAccessToken, setUnauthorizedHandler} from './api.js';

afterEach(() => {
    vi.unstubAllGlobals();
    setAccessToken(null);
    setUnauthorizedHandler(null);
});
describe('HTTP client', () => {
    it('keeps zero-based page and encodes filters, omitting empty values', () => {
        const params = new URLSearchParams(queryString({
            page: 0,
            size: 10,
            search: 'Команда & API',
            status: '',
            other: undefined
        }).slice(1));
        expect(params.get('page')).toBe('0');
        expect(params.get('search')).toBe('Команда & API');
        expect(params.has('status')).toBe(false);
    });
    it('submits DTOs using PUT and the correct entity identifier', async () => {
        const fetch = vi.fn().mockResolvedValue(new Response(JSON.stringify({id: 'test'})));
        vi.stubGlobal('fetch', fetch);
        await entityApi('tasks').update('test', {title: 'Новая задача'});
        expect(fetch).toHaveBeenCalledWith('/api/v1/tasks/test', expect.objectContaining({
            method: 'PUT', body: JSON.stringify({title: 'Новая задача'}),
            headers: {'Content-Type': 'application/json'},
        }));
    });
    it('preserves validation errors returned by the server', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(JSON.stringify({
            message: 'Проверьте поля', fieldErrors: {title: 'Название обязательно'},
        }), {status: 400})));
        await expect(request('/tasks')).rejects.toMatchObject({
            message: 'Проверьте поля', status: 400, fieldErrors: {title: 'Название обязательно'},
        });
    });
    it('reports unavailable backend instead of failing silently', async () => {
        vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
        await expect(request('/projects')).rejects.toThrow('Сервер недоступен');
    });
    it('sends the bearer token and refreshes it once after 401', async () => {
        const fetch = vi.fn()
            .mockResolvedValueOnce(new Response(JSON.stringify({message: 'Токен истёк'}), {status: 401}))
            .mockResolvedValueOnce(new Response(JSON.stringify({accessToken: 'new', expiresIn: 900})))
            .mockResolvedValueOnce(new Response(JSON.stringify([])));
        vi.stubGlobal('fetch', fetch);
        setAccessToken('old');
        await expect(request('/projects')).resolves.toEqual([]);
        expect(fetch.mock.calls[0][1].headers.Authorization).toBe('Bearer old');
        expect(fetch.mock.calls[1][0]).toBe('/auth/refresh');
        expect(fetch.mock.calls[1][1]).toMatchObject({method: 'POST', credentials: 'same-origin'});
        expect(fetch.mock.calls[2][1].headers.Authorization).toBe('Bearer new');
    });
    it('ends the session when the refresh token is rejected', async () => {
        const onUnauthorized = vi.fn();
        setUnauthorizedHandler(onUnauthorized);
        vi.stubGlobal('fetch', vi.fn().mockImplementation(() =>
            Promise.resolve(new Response(JSON.stringify({message: 'Нет доступа'}), {status: 401}))));
        setAccessToken('old');
        await expect(request('/projects')).rejects.toMatchObject({status: 401});
        expect(onUnauthorized).toHaveBeenCalledOnce();
    });
});
