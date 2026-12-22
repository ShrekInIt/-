import {useState} from 'react';
import {Link} from 'react-router-dom';
import {Layers, LoaderCircle, LogIn, UserPlus} from 'lucide-react';
import {useAuth} from '../auth/AuthContext.jsx';
import {authApi} from '../services/auth.js';
import {useRequest} from '../hooks/useRequest.js';

export default function AuthPage({mode}) {
    const signup = mode === 'signup';
    const auth = useAuth();
    const [values, setValues] = useState({login: '', password: '', passwordConfirm: '', teamId: ''});
    const teams = useRequest((signal) => signup ? authApi.teams(signal) : Promise.resolve([]), [signup]);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const update = (event) => {
        setValues((old) => ({...old, [event.target.name]: event.target.value}));
        setError(null);
    };

    async function submit(event) {
        event.preventDefault();
        if (signup && values.password !== values.passwordConfirm) {
            setError({message: 'Пароли не совпадают.'});
            return;
        }
        setBusy(true);
        setError(null);
        try {
            if (signup) await auth.signup({...values, login: values.login.trim()});
            else await auth.login(values.login.trim(), values.password);
            // Дальше App сам покажет рабочее пространство и вернёт на исходную страницу.
        } catch (failure) {
            setBusy(false);
            setError(failure.status === 401
                ? {message: 'Неверный логин или пароль, либо пользователь заблокирован.'}
                : failure);
        }
    }

    const fieldError = (name) => error?.fieldErrors?.[name];
    return <div className="auth-page">
        <form className="auth-card panel" onSubmit={submit}>
            <div className="brand auth-brand"><span className="brand-icon"><Layers size={23}/></span>project<span
                className="brand-light">flow</span><span className="brand-dot"/></div>
            <h1>{signup ? 'Регистрация' : 'Вход'}</h1>
            <p className="muted">{signup
                ? 'Выберите команду: вы сможете брать её свободные задачи в работу.'
                : 'Войдите, чтобы работать с проектами, задачами и командами.'}</p>
            <label className="field">Логин <span>*</span>
                <input autoFocus name="login" value={values.login} onChange={update} required minLength={3}
                       maxLength={20} pattern="[a-zA-Z0-9_.\-]+" autoComplete="username"
                       aria-invalid={!!fieldError('login')}/>
                {fieldError('login') && <small className="field-error">{fieldError('login')}</small>}
            </label>
            <label className="field">Пароль <span>*</span>
                <input type="password" name="password" value={values.password} onChange={update} required
                       minLength={3} maxLength={72} autoComplete={signup ? 'new-password' : 'current-password'}
                       aria-invalid={!!fieldError('password')}/>
                {fieldError('password') && <small className="field-error">{fieldError('password')}</small>}
            </label>
            {signup && <label className="field">Повторите пароль <span>*</span>
                <input type="password" name="passwordConfirm" value={values.passwordConfirm} onChange={update}
                       required minLength={3} maxLength={72} autoComplete="new-password"/>
            </label>}
            {signup && <label className="field">Команда <span>*</span>
                <select name="teamId" value={values.teamId} onChange={update} required disabled={teams.loading || !!teams.error}>
                    <option value="">{teams.loading ? 'Загружаем команды…' : 'Выберите команду'}</option>
                    {teams.data?.map((team) => <option key={team.id} value={team.id}>{team.name}</option>)}
                </select>
                {fieldError('teamId') && <small className="field-error">{fieldError('teamId')}</small>}
                {teams.error && <small className="field-error" role="alert">{teams.error.message}
                    <button type="button" className="text-link" onClick={teams.reload}>Повторить</button></small>}
                {!teams.loading && !teams.error && !teams.data?.length && <small>Команды пока не созданы. Обратитесь к администратору.</small>}
            </label>}
            {error && <div className="inline-error" role="alert">{error.message}</div>}
            <button className="button primary auth-submit" disabled={busy || (signup && (!values.teamId || teams.loading || !!teams.error))}>
                {busy ? <LoaderCircle size={17} className="spin"/> : signup ? <UserPlus size={17}/> : <LogIn size={17}/>}
                {signup ? 'Зарегистрироваться' : 'Войти'}
            </button>
            <p className="auth-switch">{signup
                ? <>Уже есть аккаунт? <Link className="text-link" to="/login">Войти</Link></>
                : <>Нет аккаунта? <Link className="text-link" to="/signup">Зарегистрироваться</Link></>}</p>
        </form>
    </div>;
}
