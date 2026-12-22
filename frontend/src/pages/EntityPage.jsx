import {useEffect, useState} from 'react';
import {Eye, Plus, RotateCcw, Search, SlidersHorizontal, X} from 'lucide-react';
import {entities, priorities} from '../lib/entities.js';
import {useRequest} from '../hooks/useRequest.js';
import {projectsApi} from '../services/projects.js';
import {teamsApi} from '../services/teams.js';
import EntityList from '../components/EntityList.jsx';
import EntityForm from '../components/EntityForm.jsx';
import DeleteDialog from '../components/DeleteDialog.jsx';
import {EmptyState, ErrorState, Loading, Pagination} from '../components/UI.jsx';
import {useAuth} from '../auth/AuthContext.jsx';

export default function EntityPage({kind}) {
    const config = entities[kind];
    const {isAdmin, user} = useAuth();
    const [scope, setScope] = useState(isAdmin ? 'all' : 'team');
    const [page, setPage] = useState(0);
    const [size, setSize] = useState(kind === 'tasks' ? 10 : 6);
    const [searchInput, setSearchInput] = useState('');
    const [search, setSearch] = useState('');
    const [status, setStatus] = useState('');
    const [priority, setPriority] = useState('');
    const [projectId, setProjectId] = useState('');
    const [teamId, setTeamId] = useState('');
    const [form, setForm] = useState(null);
    const [deleting, setDeleting] = useState(null);
    const [notice, setNotice] = useState('');
    useEffect(() => {
        const timeout = setTimeout(() => {
            setSearch(searchInput);
            setPage(0);
        }, 300);
        return () => clearTimeout(timeout);
    }, [searchInput]);
    useEffect(() => {
        if (!notice) return;
        const timeout = setTimeout(() => setNotice(''), 5000);
        return () => clearTimeout(timeout);
    }, [notice]);
    const result = useRequest((signal) => config.api.page({
        page, size, search, status, ...(kind === 'tasks' ? {
            priority,
            projectId,
            teamId: scope === 'team' ? user?.teamId : teamId,
            assigneeId: scope === 'mine' ? user?.id : ''
        } : {})
    }, signal), [kind, page, size, search, status, priority, projectId, teamId, scope, user?.id, user?.teamId]);
    const relations = useRequest((signal) => kind === 'tasks' ? Promise.all([projectsApi.list({}, signal), teamsApi.list({}, signal)]) : Promise.resolve([[], []]), [kind]);
    useEffect(() => {
        if (result.data && page > 0 && page >= result.data.totalPages) setPage(Math.max(0, result.data.totalPages - 1));
    }, [result.data, page]);
    const [projects, teams] = relations.data || [[], []];
    const effectiveTeamId = scope === 'team' ? user?.teamId : teamId;
    const activeFilters = [
        search.trim() && `Поиск: ${search.trim()}`,
        status && `Статус: ${config.statuses?.[status] || status}`,
        kind === 'tasks' && priority && `Приоритет: ${priorities[priority]}`,
        kind === 'tasks' && projectId && `Проект: ${projects.find((project) => project.id === projectId)?.name || projectId}`,
        kind === 'tasks' && effectiveTeamId && `Команда: ${teams.find((team) => team.id === effectiveTeamId)?.name || user?.teamName || effectiveTeamId}`,
        kind === 'tasks' && scope === 'mine' && 'Исполнитель: я',
    ].filter(Boolean);
    const filtered = activeFilters.length > 0;

    function resetFilters() {
        setSearchInput('');
        setSearch('');
        setStatus('');
        setPriority('');
        setProjectId('');
        setTeamId('');
        setScope('all');
        setPage(0);
    }
    const changeFilter = (setter) => (event) => {
        setter(event.target.value);
        setPage(0);
    };
    return <>
        <div className="page-heading">
            <div>
                <div className="eyebrow">ВАШЕ РАБОЧЕЕ ПРОСТРАНСТВО</div>
                <h1>{config.label}<span className="count-pill">{result.data?.totalElements ?? '—'}</span></h1>
                <p>{config.description}</p></div>
            {isAdmin
                ? <button className="button primary" onClick={() => setForm({})}><Plus size={18}/>{config.create}</button>
                : <span className="read-only-pill"><Eye size={15}/>{kind === 'tasks' ? 'Задачи команды' : 'Просмотр'}</span>}
        </div>
        {!isAdmin && <div className="role-hint">Вы можете брать свободные задачи своей команды, освобождать и завершать свои задачи.
            Проектами и составом команд управляет администратор.</div>}
        {notice && <div className="toast" role="status">{notice}
            <button className="icon-button" aria-label="Скрыть уведомление" onClick={() => setNotice('')}><X size={16}/>
            </button>
        </div>}
        <section className="panel" aria-label={`Список: ${config.label}`}>
            <div className="filters-heading">
                <div><h2><SlidersHorizontal
                    size={18}/>{kind === 'projects' ? 'Фильтры проектов' : kind === 'tasks' ? 'Фильтры задач' : 'Поиск команд'}
                </h2>
                    <p>Выберите условия. Список и количество записей обновятся автоматически.</p></div>
                <button className="button secondary small" onClick={resetFilters} disabled={!filtered && !searchInput}>
                    <RotateCcw size={15}/>Сбросить фильтры
                </button>
            </div>
            <div className="toolbar">
                <div className="filter-search"><label htmlFor={`${kind}-search`}>Название или описание</label>
                    <div className="search-field"><Search size={18}/><input id={`${kind}-search`} aria-label="Поиск"
                                                                                               placeholder={`Поиск: ${kind === 'tasks' ? 'название или описание задачи' : 'название или описание'}…`}
                                                                                               value={searchInput}
                                                                                               maxLength={100}
                                                                            onChange={(event) => setSearchInput(event.target.value)}/>
                    </div>
                </div>
                <div className="filter-group">{config.statuses && <label className="filter-control"><span>Статус</span>
                    <select aria-label="Фильтр по статусу" value={status} onChange={changeFilter(setStatus)}>
                        <option value="">Все статусы</option>
                        {Object.entries(config.statuses).map(([value, label]) => <option key={value}
                                                                                         value={value}>{label}</option>)}
                    </select></label>}{kind === 'tasks' && <label className="filter-control"><span>Приоритет</span>
                    <select aria-label="Фильтр по приоритету" value={priority} onChange={changeFilter(setPriority)}>
                        <option value="">Все приоритеты</option>
                        {Object.entries(priorities).map(([value, label]) => <option key={value}
                                                                                    value={value}>{label}</option>)}
                    </select></label>}{kind === 'teams' &&
                    <span className="muted">Поиск по названию и описанию</span>}</div>
            </div>
            {kind === 'tasks' &&
                <div className="relation-filters"><label
                    className="filter-control"><span>Какие задачи показать</span><select aria-label="Область задач"
                                                                                         value={scope}
                                                                                         onChange={changeFilter(setScope)}>
                    <option value="all">Все задачи</option><option value="team">Задачи моей команды</option><option value="mine">Мои задачи</option>
                </select></label><label className="filter-control"><span>Проект</span><select
                    aria-label="Фильтр по проекту" value={projectId}
                                                          onChange={changeFilter(setProjectId)}>
                    <option value="">Все проекты</option>
                    {projects.map((project) => <option key={project.id} value={project.id}>{project.name}</option>)}
                </select></label><label className="filter-control"><span>Команда</span><select
                    aria-label="Фильтр по команде" value={scope === 'team' ? user?.teamId || '' : teamId}
                                 disabled={scope === 'team'} onChange={changeFilter(setTeamId)}>
                    <option value="">Все команды</option>
                    {teams.map((team) => <option key={team.id} value={team.id}>{team.name}</option>)}</select></label>
                </div>}
            <div className="filter-summary" aria-live="polite">
                <span>{filtered ? `Активных условий: ${activeFilters.length}` : 'Фильтры не заданы'}</span>
                {activeFilters.map((label) => <span className="filter-chip" key={label}>{label}</span>)}
            </div>
            {relations.error && kind === 'tasks' && <ErrorState error={relations.error} retry={relations.reload}/>}
            {result.loading ? <Loading/> : result.error ?
                <ErrorState error={result.error} retry={result.reload}/> : !result.data?.content.length ?
                    <EmptyState title={filtered ? 'Ничего не найдено' : 'Здесь начинается ваша работа'}
                                description={filtered ? 'Попробуйте изменить поисковый запрос или фильтры.' : isAdmin ? `Нажмите «${config.create}», чтобы добавить первую запись.` : 'Записи появятся, когда их добавит администратор.'}>{!filtered && isAdmin &&
                        <button className="button secondary" onClick={() => setForm({})}><Plus
                            size={17}/>{config.create}</button>}</EmptyState> :
                    <EntityList kind={kind} items={result.data.content} projects={projects} teams={teams}
                                onChanged={result.reload}
                                onEdit={isAdmin ? setForm : null} onDelete={isAdmin ? setDeleting : null}/>}
            {!result.loading && !result.error &&
                <Pagination data={result.data} page={page} size={size} onPage={setPage} onSize={(value) => {
                    setSize(value);
                    setPage(0);
                }}/>}
        </section>
        <p className="page-note">Изменения сохраняются в базе данных. Данные обновляются после каждого действия.</p>
        {form && <EntityForm kind={kind} item={form.id ? form : null} onClose={() => setForm(null)} onSaved={() => {
            setForm(null);
            setNotice('Изменения сохранены');
            result.reload();
            relations.reload();
        }}/>}
        {deleting && <DeleteDialog kind={kind} item={deleting} onClose={() => setDeleting(null)} onDeleted={() => {
            setDeleting(null);
            setNotice('Запись удалена');
            result.reload();
        }}/>}
    </>;
}
