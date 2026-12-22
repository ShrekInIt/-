import {projectsApi} from '../services/projects.js';
import {tasksApi} from '../services/tasks.js';
import {teamsApi} from '../services/teams.js';

export const projectStatuses = {
    PLANNED: 'Запланирован',
    ACTIVE: 'В работе',
    COMPLETED: 'Завершён',
    ARCHIVED: 'В архиве'
};
export const taskStatuses = {TODO: 'К выполнению', IN_PROGRESS: 'В работе', DONE: 'Готово', BLOCKED: 'Заблокирована'};
export const priorities = {LOW: 'Низкий', MEDIUM: 'Средний', HIGH: 'Высокий', CRITICAL: 'Критический'};
export const entities = {
    projects: {
        label: 'Проекты', single: 'Проект', create: 'Новый проект', edit: 'Редактировать проект',
        description: 'От идеи до результата — всё под контролем.',
        nameField: 'name', api: projectsApi, statuses: projectStatuses,
    },
    tasks: {
        label: 'Задачи', single: 'Задача', create: 'Новая задача', edit: 'Редактировать задачу',
        description: 'Понятные приоритеты. Слаженная работа.',
        nameField: 'title', api: tasksApi, statuses: taskStatuses,
    },
    teams: {
        label: 'Команды', single: 'Команда', create: 'Новая команда', edit: 'Редактировать команду',
        description: 'Люди, которые превращают планы в результат.',
        nameField: 'name', api: teamsApi,
    },
};

export function today() {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
}

export function dateLabel(value) {
    if (!value) return 'Не указан';
    return new Intl.DateTimeFormat('ru', {day: 'numeric', month: 'short', year: 'numeric'})
        .format(new Date(`${value}T00:00:00`));
}
