import {entityApi, queryString, request} from './api.js';

export const teamsApi = {
    ...entityApi('teams'),
    members: (id, params, signal) => request(`/teams/${id}/members${queryString(params)}`, {signal}),
    projects: (name, signal) => request(`/teams/${encodeURIComponent(name)}/projects`, {signal}),
};
