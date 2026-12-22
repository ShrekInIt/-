create table projects (
    id uuid primary key,
    name varchar(100) not null,
    description varchar(1000) not null,
    status varchar(32) not null
);

create table teams (
    id uuid primary key,
    name varchar(100) not null,
    description varchar(1000) not null
);

create table tasks (
    id uuid primary key,
    title varchar(255) not null,
    description varchar(1000) not null,
    status varchar(32) not null,
    priority varchar(32) not null,
    due_date date not null,
    project_id uuid not null,
    team_id uuid not null,

    constraint fk_tasks_project foreign key (project_id) references projects (id),
    constraint fk_tasks_team foreign key (team_id) references teams (id)
);

insert into projects (id, name, description, status) values
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Мобильное приложение', 'Разработка приложения для управления задачами', 'ACTIVE'),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Корпоративный портал', 'Обновление внутреннего портала компании', 'PLANNED'),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'Аналитическая платформа', 'Платформа для отчетности и аналитики', 'COMPLETED');

insert into teams (id, name, description) values
    ('11111111-1111-1111-1111-111111111111', 'Команда разработки', 'Backend и frontend разработчики'),
    ('22222222-2222-2222-2222-222222222222', 'Команда аналитики', 'Сбор требований и анализ данных'),
    ('33333333-3333-3333-3333-333333333333', 'Команда тестирования', 'Контроль качества и приемочное тестирование');

insert into tasks (id, title, description, status, priority, due_date, project_id, team_id) values
    ('10000000-0000-0000-0000-000000000001', 'Спроектировать API', 'Подготовить REST API для задач и проектов', 'IN_PROGRESS', 'HIGH', '2026-10-15', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111'),
    ('10000000-0000-0000-0000-000000000002', 'Собрать требования', 'Провести интервью с заказчиками портала', 'TODO', 'MEDIUM', '2026-11-01', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '22222222-2222-2222-2222-222222222222'),
    ('10000000-0000-0000-0000-000000000003', 'Проверить отчеты', 'Выполнить финальную проверку аналитических отчетов', 'DONE', 'LOW', '2026-09-30', 'cccccccc-cccc-cccc-cccc-cccccccccccc', '33333333-3333-3333-3333-333333333333');
