import {useEffect, useState} from 'react';
import {Link, NavLink, Navigate, Route, Routes, useLocation} from 'react-router-dom';
import {
    ArrowUpRight,
    CheckCheck,
    CircleUserRound,
    ChevronRight,
    CircleHelp,
    FolderKanban,
    LayoutDashboard,
    Layers,
    LogOut,
    Menu,
    ShieldCheck,
    Users,
    X
} from 'lucide-react';
import Dashboard from './pages/Dashboard.jsx';
import EntityPage from './pages/EntityPage.jsx';
import EntityDetail from './pages/EntityDetail.jsx';
import AuthPage from './pages/AuthPage.jsx';
import UsersPage from './pages/UsersPage.jsx';
import ProfilePage from './pages/ProfilePage.jsx';
import {entities} from './lib/entities.js';
import {roleLabels} from './lib/permissions.js';
import {useAuth} from './auth/AuthContext.jsx';
import {Loading} from './components/UI.jsx';

const navigation = [
    ['/', 'Обзор', LayoutDashboard],
    ['/projects', 'Проекты', FolderKanban],
    ['/tasks', 'Задачи', CheckCheck],
    ['/teams', 'Команды', Users],
    ['/profile', 'Профиль и права', CircleUserRound],
];
const adminNavigation = [['/users', 'Пользователи', ShieldCheck]];
const pageTitles = {profile: 'Профиль', users: 'Пользователи', login: 'Вход', signup: 'Регистрация'};

export default function App() {
    const auth = useAuth();
    const location = useLocation();
    if (auth.status === 'loading') return <div className="auth-page"><Loading/></div>;
    if (auth.status !== 'ready') return <Routes>
        <Route path="/login" element={<AuthPage mode="login"/>}/>
        <Route path="/signup" element={<AuthPage mode="signup"/>}/>
        <Route path="*" element={<Navigate to="/login" replace state={{from: location.pathname}}/>}/>
    </Routes>;
    return <Workspace/>;
}

function Workspace() {
    const {user, isAdmin, logout} = useAuth();
    const [open, setOpen] = useState(false);
    const location = useLocation();
    const section = location.pathname.split('/')[1];
    const title = entities[section]?.label || pageTitles[section] || 'Обзор';
    const role = isAdmin ? 'ADMIN' : 'USER';
    useEffect(() => {
        setOpen(false);
        document.title = `${title} — Project Flow`;
    }, [location.pathname, title]);
    return <div className="app-shell">
        {open && <button className="sidebar-overlay" aria-label="Закрыть меню" onClick={() => setOpen(false)}/>}
        <aside className={`sidebar ${open ? 'is-open' : ''}`}>
            <Link to="/" className="brand"><span className="brand-icon"><Layers size={23}/></span>project<span
                className="brand-light">flow</span><span className="brand-dot"/></Link>
            <div className="workspace"><span className="workspace-avatar">П</span>
                <div><strong>Рабочее пространство</strong><small>Управление проектами</small></div>
            </div>
            <p className="nav-label">РАБОЧЕЕ ПРОСТРАНСТВО</p>
            <nav
                aria-label="Главное меню">{[...navigation, ...(isAdmin ? adminNavigation : [])].map(([to, text, Icon]) =>
                <NavLink to={to} end={to === '/'}
                                                                                          key={to}
                                                                                          className={({isActive}) => `nav-link ${isActive ? 'active' : ''}`}><Icon
                size={19}/>{text}{to === '/' && <ChevronRight className="nav-chevron" size={15}/>}</NavLink>)}</nav>
            <div className="sidebar-bottom">
                <div className="sidebar-note"><CircleHelp size={18}/><strong>Всё начинается с плана</strong><p>Создайте
                    проект, соберите команду и двигайтесь к цели.</p><Link to="/projects">К проектам <ArrowUpRight
                    size={14}/></Link></div>
                <div className="profile"><span className="profile-avatar">{user.login.slice(0, 2).toUpperCase()}</span>
                    <div><strong>{user.login}</strong><small>{roleLabels[role]}</small></div>
                    <button className="icon-button logout-button" aria-label="Выйти" title="Выйти"
                            onClick={logout}><LogOut size={17}/></button>
                </div>
            </div>
        </aside>
        <div className="main-shell">
            <header className="topbar">
                <button className="icon-button mobile-menu" onClick={() => setOpen(!open)}
                        aria-label="Открыть меню">{open ? <X size={22}/> : <Menu size={22}/>}</button>
                <div className="breadcrumb"><span>Рабочее пространство</span><ChevronRight
                    size={14}/><strong>{title}</strong></div>
                <Link to="/profile" className={`topbar-label role-label role-${role.toLowerCase()}`}>
                    {isAdmin ? <ShieldCheck size={14}/> : <i/>}{user.login} · {role}</Link></header>
            <main id="main-content"><Routes>
                <Route path="/" element={<Dashboard/>}/>
                {Object.keys(entities).map((kind) => <Route key={kind} path={`/${kind}`}
                                                            element={<EntityPage key={kind} kind={kind}/>}/>)}
                {Object.keys(entities).map((kind) => <Route key={kind} path={`/${kind}/:id`}
                                                            element={<EntityDetail key={kind} kind={kind}/>}/>)}
                <Route path="/profile" element={<ProfilePage/>}/>
                <Route path="/users" element={isAdmin ? <UsersPage/> : <Navigate to="/profile" replace/>}/>
                {/* После входа возвращаем на страницу, с которой отправили на /login. */}
                <Route path="/login" element={<Navigate to={location.state?.from || '/'} replace/>}/>
                <Route path="/signup" element={<Navigate to="/" replace/>}/>
                <Route path="*" element={<Navigate to="/" replace/>}/>
            </Routes>
                <footer className="app-footer"><span>Project Flow</span><span>Меньше рутины. Больше результата.</span>
                </footer>
            </main>
        </div>
    </div>;
}
