--логин admin, пароль admin123
insert into sec_users (id, login, password, role, blocked)
values ('d798d1a1-7ed0-4163-a753-06693b1c5df0',
        'admin',
        '$2a$10$4qa54bel92vUm5ek6db8NuhusTBPWUXnr/N6vGWwNHnYgimnVnx2G',
        'ADMIN',
        false)
on conflict (login) do update set role = 'ADMIN';
