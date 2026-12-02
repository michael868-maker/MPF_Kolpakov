-- V4: accounts for Spring Security (e-mail, activation, verification code)

alter table users add column email varchar(128);
alter table users add column enabled boolean default true not null;
alter table users add column verification_token varchar(64);

update users set email = username || '@bookapp.local' where email is null;

alter table users alter column email set not null;
alter table users add constraint uq_users_email unique (email);
create index idx_users_token on users(verification_token);

-- demo passwords: re-hashed with BCrypt by the application on its first start
-- (UserService.rehashPlainPasswords); log in as admin / admin123, student / student123, reader / reader123
update users set password = '{noop}admin123'   where username = 'admin';
update users set password = '{noop}student123' where username = 'student';
update users set password = '{noop}reader123'  where username = 'reader';
