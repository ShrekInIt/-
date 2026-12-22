import {useState} from 'react';
import {Link} from 'react-router-dom';
import {Check, KeyRound, LoaderCircle, Minus} from 'lucide-react';
import {useAuth} from '../auth/AuthContext.jsx';
import {usersApi} from '../services/users.js';
import {permissions, roleLabels} from '../lib/permissions.js';

export default function ProfilePage() {
    const {user, isAdmin} = useAuth();
    const role = isAdmin ? 'ADMIN' : 'USER';
    return <>
        <div className="page-heading">
            <div>
                <div className="eyebrow">ПРОФИЛЬ</div>
                <h1>{user.login}<span className={`badge role-${role.toLowerCase()}`}><i/>{roleLabels[role]}</span></h1>
                <p>{isAdmin
                    ? 'Вам доступны все действия: управление данными и пользователями.'
                    : 'Вы можете выбирать свободные задачи своей команды и завершать их.'}</p>
                <p>Моя команда: <Link className="text-link" to={`/teams/${user.teamId}`}>{user.teamName}</Link>
                    {' · '}<Link className="text-link" to="/tasks">Перейти к задачам</Link></p>
            </div>
        </div>
        <section className="panel">
            <div className="section-heading">
                <div><h2>Права доступа по ролям</h2><p>Колонка вашей роли выделена</p></div>
            </div>
            <div className="table-scroll">
                <table className="data-table permissions-table">
                    <thead>
                    <tr>
                        <th>Действие</th>
                        <th>Метод API</th>
                        <th className={role === 'USER' ? 'current-role' : ''}>USER</th>
                        <th className={role === 'ADMIN' ? 'current-role' : ''}>ADMIN</th>
                    </tr>
                    </thead>
                    <tbody>
                    {permissions.map((item) => <tr key={item.action}>
                        <td>{item.action}</td>
                        <td><code>{item.api}</code></td>
                        <PermissionCell allowed={item.user} current={role === 'USER'}/>
                        <PermissionCell allowed={item.admin} current={role === 'ADMIN'}/>
                    </tr>)}
                    </tbody>
                </table>
            </div>
        </section>
        <PasswordForm login={user.login}/>
    </>;
}

function PermissionCell({allowed, current}) {
    return <td className={current ? 'current-role' : ''}>
        {allowed ? <span className="permission yes" aria-label="Разрешено"><Check size={16}/></span>
            : <span className="permission no" aria-label="Запрещено"><Minus size={16}/></span>}
    </td>;
}

function PasswordForm({login}) {
    const empty = {oldPassword: '', newPassword: '', newPasswordConfirm: ''};
    const [values, setValues] = useState(empty);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const [done, setDone] = useState(false);
    const update = (event) => {
        setValues((old) => ({...old, [event.target.name]: event.target.value}));
        setError(null);
        setDone(false);
    };

    async function submit(event) {
        event.preventDefault();
        if (values.newPassword !== values.newPasswordConfirm) {
            setError({message: 'Новые пароли не совпадают.'});
            return;
        }
        setBusy(true);
        try {
            await usersApi.changePassword(login, values);
            setValues(empty);
            setDone(true);
        } catch (failure) {
            setError(failure);
        } finally {
            setBusy(false);
        }
    }

    return <section className="panel">
        <div className="section-heading">
            <div><h2>Смена пароля</h2><p>PUT /api/v1/users/{login}</p></div>
        </div>
        <form className="password-form" onSubmit={submit}>
            <label className="field">Текущий пароль <span>*</span>
                <input type="password" name="oldPassword" value={values.oldPassword} onChange={update} required
                       autoComplete="current-password"/></label>
            <div className="form-grid">
                <label className="field">Новый пароль <span>*</span>
                    <input type="password" name="newPassword" value={values.newPassword} onChange={update} required
                           minLength={3} maxLength={72} autoComplete="new-password"/></label>
                <label className="field">Повторите новый пароль <span>*</span>
                    <input type="password" name="newPasswordConfirm" value={values.newPasswordConfirm}
                           onChange={update} required minLength={3} maxLength={72} autoComplete="new-password"/></label>
            </div>
            {error && <div className="inline-error" role="alert">{error.message}</div>}
            {done && <div className="success-note" role="status">Пароль изменён.</div>}
            <button className="button primary" disabled={busy}>{busy ? <LoaderCircle size={17} className="spin"/> :
                <KeyRound size={17}/>}Сменить пароль
            </button>
        </form>
    </section>;
}
