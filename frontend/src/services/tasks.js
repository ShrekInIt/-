import {entityApi, request} from './api.js';

export const tasksApi = {
    ...entityApi('tasks'),
    claim: (id) => request(`/tasks/${id}/claim`, {method: 'PUT'}),
    release: (id) => request(`/tasks/${id}/release`, {method: 'PUT'}),
    complete: (id) => request(`/tasks/${id}/complete`, {method: 'PUT'}),
    statusStatistics: (signal) => request('/tasks/statistics/status', {signal}),
    projectStatistics: (signal) => request('/tasks/statistics/project', {signal}),
};
