import {beforeEach, describe, expect, it, vi} from 'vitest';
import {render, screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import TaskActions from './TaskActions.jsx';
import {tasksApi} from '../services/tasks.js';

vi.mock('../auth/AuthContext.jsx', () => ({useAuth: () => ({user: {id: 'me', teamId: 'alpha'}})}));
vi.mock('../services/tasks.js', () => ({tasksApi: {claim: vi.fn(), release: vi.fn(), complete: vi.fn()}}));
beforeEach(() => vi.resetAllMocks());
const task = {id: 'task', teamId: 'alpha', assigneeId: null, status: 'TODO'};

describe('Task assignment controls', () => {
    it('takes a free task and refreshes the data after success', async () => {
        tasksApi.claim.mockResolvedValue({});
        const changed = vi.fn();
        render(<TaskActions task={task} onChanged={changed}/>);
        await userEvent.click(screen.getByRole('button', {name: 'Взять задачу'}));
        expect(tasksApi.claim).toHaveBeenCalledWith('task');
        expect(changed).toHaveBeenCalledOnce();
    });
    it('does not offer assignment for another team or an occupied task', () => {
        const {rerender} = render(<TaskActions task={{...task, teamId: 'beta'}}/>);
        expect(screen.queryByRole('button')).not.toBeInTheDocument();
        rerender(<TaskActions task={{...task, assigneeId: 'other'}}/>);
        expect(screen.queryByRole('button')).not.toBeInTheDocument();
    });
    it('lets the assignee release or finish their task', async () => {
        tasksApi.complete.mockResolvedValue({});
        render(<TaskActions task={{...task, assigneeId: 'me', status: 'IN_PROGRESS'}}/>);
        expect(screen.getByRole('button', {name: 'Освободить'})).toBeEnabled();
        await userEvent.click(screen.getByRole('button', {name: 'Завершить'}));
        expect(tasksApi.complete).toHaveBeenCalledWith('task');
    });
    it('shows a concurrent assignment conflict and refreshes stale data', async () => {
        tasksApi.claim.mockRejectedValue({status: 409, message: 'Задача уже занята'});
        const changed = vi.fn();
        render(<TaskActions task={task} onChanged={changed}/>);
        await userEvent.click(screen.getByRole('button', {name: 'Взять задачу'}));
        expect(await screen.findByRole('alert')).toHaveTextContent('Задача уже занята');
        expect(changed).toHaveBeenCalledOnce();
    });
});
