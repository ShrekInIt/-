import {beforeEach, expect, it, vi} from 'vitest';
import {render, screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import EntityForm from './EntityForm.jsx';
import {projectsApi} from '../services/projects.js';
import {teamsApi} from '../services/teams.js';
import {tasksApi} from '../services/tasks.js';

vi.mock('../services/projects.js', () => ({projectsApi: {list: vi.fn(), create: vi.fn(), update: vi.fn()}}));
vi.mock('../services/teams.js', () => ({teamsApi: {list: vi.fn(), create: vi.fn()}}));
vi.mock('../services/tasks.js', () => ({tasksApi: {create: vi.fn(), update: vi.fn()}}));
beforeEach(() => vi.resetAllMocks());

it('uses project and team identifiers from dropdowns when creating a task', async () => {
    projectsApi.list.mockResolvedValue([{id: 'project-id', name: 'Проект Alpha'}]);
    teamsApi.list.mockResolvedValue([{id: 'team-id', name: 'Команда Alpha'}]);
    tasksApi.create.mockResolvedValue({id: 'task-id'});
    const onSaved = vi.fn();
    const user = userEvent.setup();
    render(<EntityForm kind="tasks" onClose={vi.fn()} onSaved={onSaved}/>);
    await user.type(await screen.findByLabelText(/^Название/), 'Тестовая задача');
    await user.type(screen.getByLabelText(/^Описание/), 'Описание новой задачи');
    await user.selectOptions(screen.getByLabelText(/^Проект/), 'project-id');
    await user.selectOptions(screen.getByLabelText(/^Команда/), 'team-id');
    await user.click(screen.getByRole('button', {name: 'Сохранить'}));
    await waitFor(() => expect(tasksApi.create).toHaveBeenCalledWith(expect.objectContaining({
        title: 'Тестовая задача', description: 'Описание новой задачи', projectId: 'project-id',
        teamId: 'team-id', status: 'TODO', priority: 'MEDIUM',
    })));
    expect(onSaved).toHaveBeenCalledWith({id: 'task-id'});
});

it('keeps form input and displays backend validation after a failed save', async () => {
    projectsApi.create.mockRejectedValue({message: 'Проверьте поля', fieldErrors: {name: 'Название занято'}});
    const user = userEvent.setup();
    render(<EntityForm kind="projects" onClose={vi.fn()} onSaved={vi.fn()}/>);
    await user.type(await screen.findByLabelText(/^Название/), 'Проект Alpha');
    await user.type(screen.getByLabelText(/^Описание/), 'Описание проекта');
    await user.click(screen.getByRole('button', {name: 'Сохранить'}));
    expect(await screen.findByText('Название занято')).toBeVisible();
    expect(screen.getByLabelText(/^Название/)).toHaveValue('Проект Alpha');
});

it('prevents creating a task until related projects and teams exist', async () => {
    projectsApi.list.mockResolvedValue([]);
    teamsApi.list.mockResolvedValue([]);
    render(<EntityForm kind="tasks" onClose={vi.fn()} onSaved={vi.fn()}/>);
    expect(await screen.findByText(/сначала добавьте хотя бы один проект/)).toBeVisible();
    expect(screen.getByRole('button', {name: 'Сохранить'})).toBeDisabled();
});
