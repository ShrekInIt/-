import {queryString, request} from './api.js';

const path = (login) => `/users/${encodeURIComponent(login)}`;

export const usersApi = {
    page: (params, signal) => request(`/users${queryString(params)}`, {signal}),
    get: (login, signal) => request(path(login), {signal}),
    setTeam: (login, teamId) => request(`${path(login)}/team`, {method: 'PUT', body: JSON.stringify({teamId})}),
    setBlocked: (login, blocked) => request(`${path(login)}/block`, {
        method: 'PUT',
        body: JSON.stringify({blocked}),
    }),
    changePassword: (login, data) => request(path(login), {method: 'PUT', body: JSON.stringify(data)}),
    remove: (login) => request(path(login), {method: 'DELETE'}),
};
