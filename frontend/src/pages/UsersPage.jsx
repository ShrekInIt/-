import {useEffect, useState} from 'react';
import {Ban, LoaderCircle, ShieldCheck, Trash2, UserCheck, X} from 'lucide-react';
import {useAuth} from '../auth/AuthContext.jsx';
import {useRequest} from '../hooks/useRequest.js';
import {usersApi} from '../services/users.js';
import {teamsApi} from '../services/teams.js';
import {roleLabels} from '../lib/permissions.js';
import {EmptyState, ErrorState, Loading, Modal, Pagination} from '../components/UI.jsx';

export default function UsersPage() {
    const {user: current, reload: reloadAuth} = useAuth();
    const [moving, setMoving] = useState(null);
    const [page, setPage] = useState(0);
    const [size, setSize] = useState(10);
    const [busyLogin, setBusyLogin] = useState(null);
    const [deleting, setDeleting] = useState(null);
    const [notice, setNotice] = useState('');
    const [error, setError] = useState(null);
    const result = useRequest((signal) => usersApi.page({page, size}, signal), [page, size]);
    useEffect(() => {
        if (!notice) return;
        const timeout = setTimeout(() => setNotice(''), 5000);
        return () => clearTimeout(timeout);
    }, [notice]);

    async function toggleBlock(user) {
        setBusyLogin(user.login);
        setError(null);
        try {
            await usersApi.setBlocked(user.login, !user.blocked);
            setNotice(user.blocked ? `Пользователь ${user.login} разблокирован` : `Пользователь ${user.login} заблокирован`);
            result.reload();
        } catch (failure) {
            setError(failure);
        } finally {
            setBusyLogin(null);
        }
    }

    return <>
        <div className="page-heading">
            <div>
                <div className="eyebrow">ТОЛЬКО ДЛЯ АДМИНИСТРАТОРА</div>
                <h1>Пользователи<span className="count-pill">{result.data?.totalElements ?? '—'}</span></h1>
                <p>Блокировка закрывает вход и сразу отзывает все токены пользователя.</p>
            </div>
        </div>
        {notice && <div className="toast" role="status">{notice}
            <button className="icon-button" aria-label="Скрыть уведомление" onClick={() => setNotice('')}><X size={16}/>
            </button>
        </div>}
        {error && <div className="inline-error" role="alert">{error.message}</div>}
        <section className="panel">
            {result.loading ? <Loading/> : result.error ?
                <ErrorState error={result.error} retry={result.reload}/> : !result.data?.content.length ?
                    <EmptyState title="Пользователей нет"/> :
                    <div className="table-scroll">
                        <table className="data-table">
                            <thead>
                            <tr>
                                <th>Логин</th>
                                <th>Роль</th>
                                <th>Команда</th>
                                <th>Статус</th>
                                <th>Действия</th>
                            </tr>
                            </thead>
                            <tbody>
                            {result.data.content.map((user) => {
                                const self = user.login === current?.login;
                                const busy = busyLogin === user.login;
                                return <tr key={user.login}>
                                    <td><strong className="entity-title">{user.login}</strong>{self &&
                                        <div className="table-meta">это вы</div>}</td>
                                    <td>{user.roles.map((role) => <span key={role}
                                                                        className={`badge role-${role.toLowerCase()}`}>
                                        {role === 'ADMIN' ? <ShieldCheck size={12}/> : <i/>}{roleLabels[role] || role}</span>)}</td>
                                    <td>{user.teamName}<div><button className="text-link" onClick={() => setMoving(user)}>Сменить команду</button></div></td>
                                    <td><span className={`badge ${user.blocked ? 'badge-blocked' : 'badge-done'}`}>
                                        <i/>{user.blocked ? 'Заблокирован' : 'Активен'}</span></td>
                                    <td>
                                        <div className="row-actions">
                                            <button className={`button small ${user.blocked ? 'secondary' : 'danger-outline'}`}
                                                    disabled={self || busy}
                                                    title={self ? 'Нельзя заблокировать самого себя' : undefined}
                                                    onClick={() => toggleBlock(user)}>
                                                {busy ? <LoaderCircle size={15} className="spin"/> : user.blocked ?
                                                    <UserCheck size={15}/> : <Ban size={15}/>}
                                                {user.blocked ? 'Разблокировать' : 'Заблокировать'}
                                            </button>
                                            <button className="icon-button delete-button" disabled={self}
                                                    aria-label={`Удалить ${user.login}`} title="Удалить"
                                                    onClick={() => setDeleting(user)}><Trash2 size={16}/></button>
                                        </div>
                                    </td>
                                </tr>;
                            })}
                            </tbody>
                        </table>
                    </div>}
            {!result.loading && !result.error &&
                <Pagination data={result.data} page={page} size={size} onPage={setPage} onSize={(value) => {
                    setSize(value);
                    setPage(0);
                }}/>}
        </section>
        {deleting && <DeleteUserDialog user={deleting} onClose={() => setDeleting(null)} onDeleted={() => {
            setDeleting(null);
            setNotice('Пользователь удалён');
            result.reload();
        }}/>}
        {moving && <MoveUserDialog user={moving} onClose={() => setMoving(null)} onSaved={async () => {
            if (moving.login === current.login) await reloadAuth();
            setMoving(null);
            setNotice('Команда участника изменена');
            result.reload();
        }}/>}
    </>;
}

function MoveUserDialog({user, onClose, onSaved}) {
    const [teamId, setTeamId] = useState(user.teamId || '');
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const teams = useRequest((signal) => teamsApi.list({}, signal), []);
    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        setError(null);
        try {
            await usersApi.setTeam(user.login, teamId);
            await onSaved();
        } catch (failure) { setError(failure); }
        finally { setBusy(false); }
    }
    return <Modal title={`Команда участника ${user.login}`} onClose={onClose} busy={busy}>
        <form onSubmit={submit}>
            <div className="modal-body"><p>Перед переводом участник должен завершить или освободить незавершённые задачи.</p>
                {teams.loading ? <Loading/> : teams.error ? <ErrorState error={teams.error} retry={teams.reload}/>
                    : <label className="field">Команда<select value={teamId} onChange={(event) => setTeamId(event.target.value)} required>
                        <option value="">Выберите команду</option>
                        {teams.data.map((team) => <option key={team.id} value={team.id}>{team.name}</option>)}
                    </select></label>}
                {error && <div className="inline-error" role="alert">{error.message}</div>}
            </div>
            <div className="modal-footer"><button className="button secondary" type="button" disabled={busy} onClick={onClose}>Отмена</button>
                <button className="button primary" disabled={busy || teams.loading || !!teams.error || !teamId}>{busy ? 'Сохраняем…' : 'Сохранить'}</button></div>
        </form>
    </Modal>;
}

function DeleteUserDialog({user, onClose, onDeleted}) {
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);

    async function remove() {
        setBusy(true);
        try {
            await usersApi.remove(user.login);
            onDeleted();
        } catch (failure) {
            setError(failure);
            setBusy(false);
        }
    }

    return <Modal title="Удалить пользователя?" onClose={onClose} busy={busy}>
        <div className="modal-body"><p>Пользователь «{user.login}» будет удалён без возможности восстановления.</p>
            {error && <div className="inline-error" role="alert">{error.message}</div>}</div>
        <div className="modal-footer">
            <button className="button secondary" onClick={onClose} disabled={busy}>Отмена</button>
            <button className="button danger" onClick={remove} disabled={busy}>{busy ? 'Удаляем…' : 'Удалить'}</button>
        </div>
    </Modal>;
}
