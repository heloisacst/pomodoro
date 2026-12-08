insert into app_user (id, name) values (1, 'Helo');

select setval(pg_get_serial_sequence('app_user', 'id'), (select max(id) from app_user));

insert into config (user_id) values (1);
