import {Link} from 'react-router-dom';
import {ArrowRight, CalendarDays, FolderKanban, Pencil, Trash2, Users} from 'lucide-react';
import {Badge} from './UI.jsx';
import {dateLabel, priorities, projectStatuses, taskStatuses, today} from '../lib/entities.js';
import TaskActions from './TaskActions.jsx';

export default function EntityList({kind, items, onEdit, onDelete, onChanged, projects = [], teams = []}) {
    if (kind === 'tasks') return <div className="table-scroll">
        <table className="data-table">
            <thead>
            <tr>
                <th>Задача</th>
                <th>Статус</th>
                <th>Приоритет</th>
                <th>Исполнитель</th>
                <th>Срок</th>
                <th>Действия</th>
            </tr>
            </thead>
            <tbody>
            {items.map((task) => <tr key={task.id}>
                <td><Link className="entity-title" to={`/tasks/${task.id}`}>{task.title}</Link>
                    <div
                        className="table-meta">{projects.find((p) => p.id === task.projectId)?.name || 'Проект'}<span>·</span>{teams.find((t) => t.id === task.teamId)?.name || 'Команда'}
                    </div>
                </td>
                <td><Badge value={task.status} labels={taskStatuses}/></td>
                <td><span className={`priority priority-${task.priority.toLowerCase()}`}><i/>{priorities[task.priority]}</span>
                </td>
                <td>{task.assigneeLogin || <span className="muted">Не назначен</span>}</td>
                <td><span
                    className={`date ${task.dueDate < today() && task.status !== 'DONE' ? 'overdue' : ''}`}><CalendarDays
                    size={14}/>{dateLabel(task.dueDate)}</span></td>
                <td><TaskActions task={task} onChanged={onChanged}/><Actions item={task} onEdit={onEdit} onDelete={onDelete}/></td>
            </tr>)}
            </tbody>
        </table>
    </div>;

    return <div className="card-grid">{items.map((item, index) => <article className="entity-card" key={item.id}>
        <div className="card-top"><span className={`entity-icon color-${index % 4}`}>{kind === 'projects' ?
            <FolderKanban size={23}/> : <Users size={23}/>}</span>{kind === 'projects' &&
            <Badge value={item.status} labels={projectStatuses}/>}{kind === 'teams' &&
            <span className="small-label">Команда</span>}</div>
        <Link className="card-title" to={`/${kind}/${item.id}`}>{item.name}</Link><p
        className="card-description">{item.description}</p>
        <div className="card-footer"><Link to={`/${kind}/${item.id}`}
                                           className="text-link">{kind === 'teams' ? 'Участники и задачи' : 'Открыть проект'}<ArrowRight
            size={15}/></Link><Actions item={item} onEdit={onEdit} onDelete={onDelete}/></div>
    </article>)}</div>;
}

function Actions({item, onEdit, onDelete}) {
    return <div className="row-actions">{onEdit &&
        <button className="icon-button" aria-label={`Редактировать ${item.name || item.title}`} title="Редактировать"
                onClick={() => onEdit(item)}><Pencil size={16}/></button>}{onDelete &&
        <button className="icon-button delete-button" aria-label={`Удалить ${item.name || item.title}`} title="Удалить"
                onClick={() => onDelete(item)}><Trash2 size={16}/></button>}</div>;
}
