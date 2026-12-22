import {beforeEach, describe, expect, it, vi} from 'vitest';
import {render, screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import {MemoryRouter} from 'react-router-dom';
import EntityPage from './EntityPage.jsx';
import {projectsApi} from '../services/projects.js';
import {tasksApi} from '../services/tasks.js';
import {teamsApi} from '../services/teams.js';

vi.mock('../auth/AuthContext.jsx', () => ({
    useAuth: () => ({
        isAdmin: true,
        user: {id: 'me', teamId: 'alpha', teamName: 'Команда Альфа'}
    })
}));
vi.mock('../services/projects.js', () => ({projectsApi: {page: vi.fn(), list: vi.fn()}}));
vi.mock('../services/tasks.js', () => ({tasksApi: {page: vi.fn()}}));
vi.mock('../services/teams.js', () => ({teamsApi: {page: vi.fn(), list: vi.fn()}}));

beforeEach(() => {
    vi.resetAllMocks();
    projectsApi.list.mockResolvedValue([{id: 'portal', name: 'Портал'}]);
    teamsApi.list.mockResolvedValue([{id: 'alpha', name: 'Команда Альфа'}]);
    for (const api of [projectsApi, tasksApi]) api.page.mockImplementation(async ({page, size}) => ({
        content: [], page, size, totalElements: 0, totalPages: 0,
    }));
});
const open = (kind) => render(<MemoryRouter><EntityPage kind={kind}/></MemoryRouter>);
const lastParams = (api) => api.page.mock.calls.at(-1)?.[0];

describe('Selection and filtering on two pages', () => {
    it('combines project search with status and resets both conditions', async () => {
        const user = userEvent.setup();
        open('projects');
        expect(screen.getByRole('heading', {name: 'Фильтры проектов'})).toBeVisible();
        await user.type(screen.getByRole('textbox', {name: 'Поиск'}), 'Портал');
        await user.selectOptions(screen.getByLabelText('Фильтр по статусу'), 'ACTIVE');
        await waitFor(() => expect(lastParams(projectsApi)).toMatchObject({
            search: 'Портал',
            status: 'ACTIVE',
            page: 0
        }));
        expect(screen.getByText('Активных условий: 2')).toBeVisible();
        await user.click(screen.getByRole('button', {name: 'Сбросить фильтры'}));
        await waitFor(() => expect(lastParams(projectsApi)).toMatchObject({search: '', status: '', page: 0}));
        expect(screen.getByRole('textbox', {name: 'Поиск'})).toHaveValue('');
        expect(screen.getByLabelText('Фильтр по статусу')).toHaveValue('');
    });

    it('combines task status, priority, project, team and current assignee on the server', async () => {
        const user = userEvent.setup();
        open('tasks');
        expect(screen.getByRole('heading', {name: 'Фильтры задач'})).toBeVisible();
        await screen.findByRole('option', {name: 'Портал'});
        await user.selectOptions(screen.getByLabelText('Фильтр по статусу'), 'TODO');
        await user.selectOptions(screen.getByLabelText('Фильтр по приоритету'), 'HIGH');
        await user.selectOptions(screen.getByLabelText('Фильтр по проекту'), 'portal');
        await user.selectOptions(screen.getByLabelText('Фильтр по команде'), 'alpha');
        await user.selectOptions(screen.getByLabelText('Область задач'), 'mine');
        await waitFor(() => expect(lastParams(tasksApi)).toMatchObject({
            status: 'TODO', priority: 'HIGH', projectId: 'portal', teamId: 'alpha', assigneeId: 'me', page: 0,
        }));
        expect(screen.getByText('Активных условий: 5')).toBeVisible();
        await user.click(screen.getByRole('button', {name: 'Сбросить фильтры'}));
        await waitFor(() => expect(lastParams(tasksApi)).toMatchObject({
            status: '', priority: '', projectId: '', teamId: '', assigneeId: '', page: 0,
        }));
        expect(screen.getByRole('button', {name: 'Сбросить фильтры'})).toBeDisabled();
    });

    it('uses the profile team for the team scope and unlocks the selector on reset', async () => {
        const user = userEvent.setup();
        open('tasks');
        await user.selectOptions(screen.getByLabelText('Область задач'), 'team');
        await waitFor(() => expect(lastParams(tasksApi)).toMatchObject({teamId: 'alpha'}));
        expect(screen.getByLabelText('Фильтр по команде')).toBeDisabled();
        await user.click(screen.getByRole('button', {name: 'Сбросить фильтры'}));
        expect(screen.getByLabelText('Фильтр по команде')).toBeEnabled();
        expect(screen.getByLabelText('Область задач')).toHaveValue('all');
    });
});
