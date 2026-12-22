create table sec_users
(
    id       uuid primary key,
    login    varchar(20)  not null unique,
    password varchar(100) not null,
    role     varchar(20)  not null,
    constraint chk_user_role check (role in ('ADMIN', 'USER')),
    constraint chk_user_login check (login = lower(login))
);
