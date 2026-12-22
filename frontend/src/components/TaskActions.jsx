import {useState} from 'react';
import {useAuth} from '../auth/AuthContext.jsx';
import {tasksApi} from '../services/tasks.js';

export default function TaskActions({task, onChanged}) {
    const {user} = useAuth();
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const own = !!user?.id && task.assigneeId === user.id;
    const available = !!user?.teamId && task.teamId === user.teamId && !task.assigneeId && task.status === 'TODO';

    async function act(action) {
        setBusy(true);
        setError(null);
        try {
            await tasksApi[action](task.id);
            onChanged?.();
        } catch (failure) {
            setError(failure);
            if (failure.status === 409) onChanged?.();
        } finally {
            setBusy(false);
        }
    }

    return <div className="task-actions">
        <div className="row-actions">
            {available && <button className="button primary small" disabled={busy}
                                  onClick={() => act('claim')}>{busy ? 'Сохраняем…' : 'Взять задачу'}</button>}
            {own && task.status === 'IN_PROGRESS' && <button className="button primary small" disabled={busy}
                                                             onClick={() => act('complete')}>Завершить</button>}
            {own && task.status !== 'DONE' && <button className="button secondary small" disabled={busy}
                                                      onClick={() => act('release')}>Освободить</button>}
        </div>
        {error && <div className="field-error" role="alert">{error.message}</div>}
    </div>;
}
