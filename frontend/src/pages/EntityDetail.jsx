import {useState} from 'react';
import {Link, useNavigate, useParams} from 'react-router-dom';
import {ArrowLeft, CalendarDays, FolderKanban, Pencil, Trash2, Users} from 'lucide-react';
import {useRequest} from '../hooks/useRequest.js';
import {entities, priorities, dateLabel} from '../lib/entities.js';
import {tasksApi} from '../services/tasks.js';
import {projectsApi} from '../services/projects.js';
import {teamsApi} from '../services/teams.js';
import {Badge, EmptyState, ErrorState, Loading, Pagination} from '../components/UI.jsx';
import EntityForm from '../components/EntityForm.jsx';
import DeleteDialog from '../components/DeleteDialog.jsx';
import {useAuth} from '../auth/AuthContext.jsx';
import TaskActions from '../components/TaskActions.jsx';
import TeamMembers from '../components/TeamMembers.jsx';

export default function EntityDetail({kind}) {
    const {id} = useParams();
    const navigate = useNavigate();
    const config = entities[kind];
    const {isAdmin} = useAuth();
    const [edit, setEdit] = useState(false);
    const [deleting, setDeleting] = useState(false);
    const [page, setPage] = useState(0);
    const [size, setSize] = useState(10);
    const result = useRequest((signal) => config.api.get(id, signal), [kind, id]);
    const related = useRequest(async (signal) => {
        const item = await config.api.get(id, signal);
        if (kind === 'tasks') {
            const [project, team] = await Promise.all([projectsApi.get(item.projectId, signal), teamsApi.get(item.teamId, signal)]);
            return {project, team};
        }
        const [tasks, projects] = await Promise.all([
            tasksApi.page({page, size, [kind === 'projects' ? 'projectId' : 'teamId']: id}, signal),
            kind === 'teams' ? teamsApi.projects(item.name, signal) : Promise.resolve([]),
        ]);
        return {tasks, projects};
    }, [kind, id, page, size, result.data]);
    if (result.loading) return <Loading/>;
    if (result.error) return <ErrorState error={result.error} retry={result.reload}/>;
    const item = result.data;
    return <>
        <Link className="back-link" to={`/${kind}`}><ArrowLeft size={17}/>{config.label}</Link>
        <div className="page-heading detail-heading">
            <div>
                <div className="eyebrow">{config.single.toUpperCase()}</div>
                <h1>{item[config.nameField]}</h1>{config.statuses &&
                <Badge value={item.status} labels={config.statuses}/>}</div>
            {isAdmin && <div className="heading-actions">
                <button className="button secondary" onClick={() => setEdit(true)}><Pencil size={16}/>Редактировать
                </button>
                <button className="button danger-outline" onClick={() => setDeleting(true)}><Trash2 size={16}/>Удалить
                </button>
            </div>}
        </div>
        <section className="panel detail-panel">
            <h2>О {kind === 'projects' ? 'проекте' : kind === 'teams' ? 'команде' : 'задаче'}</h2><p
            className="detail-description">{item.description}</p>
            <div className="record-id">ID: {item.id}</div>
            {kind === 'tasks' && <div className="detail-properties"><span><CalendarDays
                size={17}/>Срок: <strong>{dateLabel(item.dueDate)}</strong></span><span>Приоритет: <Badge
                value={item.priority} labels={priorities}/></span></div>}
            {kind === 'tasks' && <div className="assignment-panel"><p>Исполнитель: <strong>{item.assigneeLogin || 'Не назначен'}</strong></p>
                <TaskActions task={item} onChanged={result.reload}/></div>}
        </section>
        {kind === 'teams' && <TeamMembers key={id} teamId={id}/>}
        {related.loading ? <Loading/> : related.error ?
            <ErrorState error={related.error} retry={related.reload}/> : kind === 'tasks' ?
                <div className="relation-cards"><Link to={`/projects/${related.data.project.id}`}
                                                      className="panel relation-card"><FolderKanban size={24}/>
                    <div><small>Проект</small><strong>{related.data.project.name}</strong></div>
                </Link><Link to={`/teams/${related.data.team.id}`} className="panel relation-card"><Users size={24}/>
                    <div><small>Команда</small><strong>{related.data.team.name}</strong></div>
                </Link></div> : <>
                    {kind === 'teams' && <section className="panel">
                        <div className="section-heading">
                            <div><h2>Проекты команды</h2><p>Проекты, в которых у команды есть задачи</p></div>
                        </div>
                        {!related.data.projects.length ? <EmptyState title="Пока нет проектов"
                                                                     description="Назначьте команде задачу, чтобы связать её с проектом."/> :
                            <div className="team-projects">{related.data.projects.map((project) => <Link
                                className="project-preview" key={project.projectId}
                                to={`/projects/${project.projectId}`}><FolderKanban
                                size={21}/><strong>{project.projectName}</strong><span
                                className="count-pill">{project.taskCount} задач</span></Link>)}</div>}</section>}
                    <section className="panel">
                        <div className="section-heading">
                            <div><h2>Связанные задачи</h2>
                                <p>Задачи {kind === 'projects' ? 'этого проекта' : 'этой команды'}</p></div>
                            <Link className="text-link" to="/tasks">Управление задачами →</Link></div>
                        {!related.data.tasks.content.length ? <EmptyState title="Задач пока нет"
                                                                          description="Создайте задачу и выберите эту запись в форме."/> :
                            <div className="dashboard-tasks">{related.data.tasks.content.map((task) => <Link
                                className="dashboard-task" key={task.id} to={`/tasks/${task.id}`}><span
                                className="task-check"/><strong>{task.title}</strong><span
                                className="small-label">{task.assigneeLogin || 'Свободна'} · {dateLabel(task.dueDate)}</span></Link>)}</div>}<Pagination
                        data={related.data.tasks} page={page} size={size} onPage={setPage} onSize={(value) => {
                        setSize(value);
                        setPage(0);
                    }}/></section>
                </>}
        {edit && <EntityForm kind={kind} item={item} onClose={() => setEdit(false)} onSaved={() => {
            setEdit(false);
            result.reload();
        }}/>}
        {deleting && <DeleteDialog kind={kind} item={item} onClose={() => setDeleting(false)}
                                   onDeleted={() => navigate(`/${kind}`)}/>}
    </>;
}
