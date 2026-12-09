-- V3: demo data (books, users, comments)
-- portable SQL: works in PostgreSQL (production) and H2 (tests, local profile)

insert into books(title, author, pub_year) values
  ('Кобзар', 'Тарас Шевченко', 1840),
  ('Лісова пісня', 'Леся Українка', 1911),
  ('Тіні забутих предків', 'Михайло Коцюбинський', 1911),
  ('Захар Беркут', 'Іван Франко', 1883),
  ('Intermezzo', 'Михайло Коцюбинський', 1908),
  ('Місто', 'Валер''ян Підмогильний', 1928),
  ('Clean Code', 'Robert C. Martin', 2008),
  ('Clean Architecture', 'Robert C. Martin', 2017),
  ('Effective Java', 'Joshua Bloch', 2018),
  ('Java Concurrency in Practice', 'Brian Goetz', 2006),
  ('Patterns of Enterprise Application Architecture', 'Martin Fowler', 2002),
  ('Domain-Driven Design', 'Eric Evans', 2003);

-- passwords are placeholders; real hashing comes with Spring Security
insert into users(username, password, role) values
  ('admin',   '{noop}admin',   'ADMIN'),
  ('student', '{noop}student', 'USER'),
  ('reader',  '{noop}reader',  'USER');

-- comment #1: two days old and without a user -> demonstrates the 24-hour delete rule
insert into comments(book_id, author, text, created_at, user_id)
select b.id, 'Архів', 'Старий відгук (старший за 24 години) - видалити не можна',
       current_timestamp - interval '2' day, null
from books b where b.title = 'Кобзар';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Класика, яку варто перечитувати', current_timestamp - interval '3' hour, u.id
from books b, users u where b.title = 'Кобзар' and u.username = 'student';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Must-read for every developer', current_timestamp - interval '30' hour, u.id
from books b, users u where b.title = 'Clean Code' and u.username = 'student';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Дуже корисні поради щодо Java', current_timestamp - interval '1' hour, u.id
from books b, users u where b.title = 'Effective Java' and u.username = 'reader';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Чудова драма-феєрія', current_timestamp - interval '5' hour, u.id
from books b, users u where b.title = 'Лісова пісня' and u.username = 'reader';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Recommended for the course', current_timestamp - interval '2' hour, u.id
from books b, users u where b.title = 'Clean Architecture' and u.username = 'admin';
