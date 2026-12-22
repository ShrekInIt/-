// Что разрешено каждой роли. Те же правила проверяет backend:
// @PreAuthorize("hasRole('ADMIN')") в *WebResourceImpl.
export const roleLabels = {ADMIN: 'Администратор', USER: 'Пользователь'};

export const permissions = [
    {action: 'Участники команд', api: 'GET /api/v1/teams/{id}/members', user: true, admin: true},
    {action: 'Взять свободную задачу своей команды', api: 'PUT /api/v1/tasks/{id}/claim', user: true, admin: true},
    {action: 'Освободить или завершить свою задачу', api: 'PUT /api/v1/tasks/{id}/release, /complete', user: true, admin: true},
    {action: 'Перевести участника в другую команду', api: 'PUT /api/v1/users/{login}/team', user: false, admin: true},
    {action: 'Просмотр проектов, задач, команд и статистики', api: 'GET /api/v1/projects, /tasks, /teams', user: true, admin: true},
    {action: 'Свой профиль и смена своего пароля', api: 'GET, PUT /api/v1/users/{свой логин}', user: true, admin: true},
    {action: 'Создание проектов, задач и команд', api: 'POST /api/v1/projects, /tasks, /teams', user: false, admin: true},
    {action: 'Редактирование проектов, задач и команд', api: 'PUT /api/v1/projects/{id}, /tasks/{id}, /teams/{id}', user: false, admin: true},
    {action: 'Удаление проектов, задач и команд', api: 'DELETE /api/v1/projects/{id}, /tasks/{id}, /teams/{id}', user: false, admin: true},
    {action: 'Список всех пользователей', api: 'GET /api/v1/users', user: false, admin: true},
    {action: 'Блокировка и разблокировка пользователей', api: 'PUT /api/v1/users/{login}/block', user: false, admin: true},
    {action: 'Удаление пользователей', api: 'DELETE /api/v1/users/{login}', user: false, admin: true},
];
