import {Link} from 'react-router-dom';
import {ArrowDownRight, ArrowRight, CheckCheck, Clock3, FolderKanban, Plus, Users} from 'lucide-react';
import {useRequest} from '../hooks/useRequest.js';
import {projectsApi} from '../services/projects.js';
import {tasksApi} from '../services/tasks.js';
import {teamsApi} from '../services/teams.js';
import {taskStatuses} from '../lib/entities.js';
import {Badge, EmptyState, ErrorState, Loading} from '../components/UI.jsx';

export default function Dashboard() {
    const result = useRequest(async (signal) => {
        const [projects, tasks, teams, statusStats, projectStats] = await Promise.all([
            projectsApi.page({page: 0, size: 4}, signal), tasksApi.page({page: 0, size: 5}, signal),
            teamsApi.page({
                page: 0,
                size: 1
            }, signal), tasksApi.statusStatistics(signal), tasksApi.projectStatistics(signal),
        ]);
        return {projects, tasks, teams, statusStats, projectStats};
    });
    if (result.loading) return <Loading/>;
    if (result.error) return <ErrorState error={result.error} retry={result.reload}/>;
    const {projects, tasks, teams, statusStats, projectStats} = result.data;
    const done = statusStats.find((stat) => stat.status === 'DONE')?.taskCount || 0;
    const progress = tasks.totalElements ? Math.round(done / tasks.totalElements * 100) : 0;
    const counts = [
        ['Всего проектов', projects.totalElements, FolderKanban, 'blue', '/projects', 'От идеи до результата'],
        ['Всего задач', tasks.totalElements, CheckCheck, 'purple', '/tasks', 'Каждый шаг имеет значение'],
        ['Команд', teams.totalElements, Users, 'amber', '/teams', 'Вместе к общим целям'],
        ['Задач выполнено', done, Clock3, 'green', '/tasks', `${progress}% от общего количества`],
    ];
    return <>
        <div className="page-heading">
            <div>
                <div className="eyebrow">ДЕРЖИМ ФОКУС НА ГЛАВНОМ</div>
                <h1>Обзор пространства<span className="wave">✦</span></h1><p>Все проекты, задачи и команды — в одном
                месте.</p></div>
            <Link className="button primary" to="/projects"><Plus size={18}/>К проектам</Link></div>
        <div className="hero-strip"><span className="hero-icon"><FolderKanban size={27}/></span>
            <div><strong>Большие результаты начинаются с маленьких задач.</strong><p>Распределяйте работу, следите за
                прогрессом и двигайтесь вперёд вместе.</p></div>
            <Link to="/tasks">Открыть задачи <ArrowRight size={17}/></Link>
            <div className="hero-decoration"/>
        </div>
        <div className="stats-grid">{counts.map(([label, count, Icon, color, href, hint]) => <Link className="stat-card"
                                                                                                   to={href}
                                                                                                   key={label}>
            <div className="stat-top"><span>{label}</span><span className={`stat-icon ${color}`}><Icon
                size={19}/></span></div>
            <strong className="stat-value">{count}</strong><span className="stat-hint">{hint}</span></Link>)}</div>
        <div className="dashboard-columns">
            <section className="panel">
                <div className="section-heading">
                    <div><h2>Проекты в фокусе</h2><p>Текущее состояние ваших проектов</p></div>
                    <Link to="/projects" className="text-link">Все проекты <ArrowRight size={15}/></Link></div>
                {!projects.content.length ? <EmptyState description="Добавьте проект и начните планировать работу."/> :
                    <div className="project-preview-list">{projects.content.map((project, index) => <Link
                        to={`/projects/${project.id}`} key={project.id} className="project-preview"><span
                        className={`entity-icon color-${index % 4}`}><FolderKanban size={21}/></span>
                        <div><strong>{project.name}</strong><p>{project.description}</p><span
                            className="small-label">{projectStats.find((stat) => stat.projectId === project.id)?.taskCount || 0} задач в проекте</span>
                        </div>
                        <ArrowDownRight size={19} className="muted"/></Link>)}</div>}
            </section>
            <section className="panel status-panel">
                <div className="section-heading">
                    <div><h2>Ритм работы</h2><p>Распределение задач по статусам</p></div>
                    <span className="small-label">Сейчас</span></div>
                <div className="completion"><strong>{progress}<span>%</span></strong><p>задач завершено</p></div>
                <div className="stacked-progress"
                     aria-label={`Выполнено ${progress}% задач`}>{Object.keys(taskStatuses).map((status) => <span
                    key={status} className={`segment segment-${status.toLowerCase()}`}
                    style={{width: `${tasks.totalElements ? (statusStats.find((stat) => stat.status === status)?.taskCount || 0) / tasks.totalElements * 100 : 0}%`}}/>)}</div>
                <div className="status-legend">{Object.entries(taskStatuses).map(([value, label]) => <div key={value}>
                    <span><i
                        className={`legend-dot segment-${value.toLowerCase()}`}/>{label}</span><strong>{statusStats.find((stat) => stat.status === value)?.taskCount || 0}</strong>
                </div>)}</div>
            </section>
        </div>
        <section className="panel">
            <div className="section-heading">
                <div><h2>Список задач</h2><p>Следующий шаг к вашим целям</p></div>
                <Link to="/tasks" className="text-link">Все задачи <ArrowRight size={15}/></Link></div>
            {!tasks.content.length ? <EmptyState description="Создайте задачу и назначьте её команде."/> :
                <div className="dashboard-tasks">{tasks.content.map((task) => <Link key={task.id}
                                                                                    to={`/tasks/${task.id}`}
                                                                                    className="dashboard-task"><span
                    className={`task-check ${task.status === 'DONE' ? 'completed' : ''}`}>{task.status === 'DONE' &&
                    <CheckCheck size={14}/>}</span><strong>{task.title}</strong><Badge value={task.status}
                                                                                       labels={taskStatuses}/><ArrowRight
                    size={17} className="muted"/></Link>)}</div>}
        </section>
    </>;
}
