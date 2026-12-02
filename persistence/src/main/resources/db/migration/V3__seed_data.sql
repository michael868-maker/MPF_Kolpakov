-- V3: demo data (books, users, comments)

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
       dateadd('DAY', -2, current_timestamp), null
from books b where b.title = 'Кобзар';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Класика, яку варто перечитувати', dateadd('HOUR', -3, current_timestamp), u.id
from books b, users u where b.title = 'Кобзар' and u.username = 'student';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Must-read for every developer', dateadd('HOUR', -30, current_timestamp), u.id
from books b, users u where b.title = 'Clean Code' and u.username = 'student';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Дуже корисні поради щодо Java', dateadd('HOUR', -1, current_timestamp), u.id
from books b, users u where b.title = 'Effective Java' and u.username = 'reader';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Чудова драма-феєрія', dateadd('HOUR', -5, current_timestamp), u.id
from books b, users u where b.title = 'Лісова пісня' and u.username = 'reader';

insert into comments(book_id, author, text, created_at, user_id)
select b.id, u.username, 'Recommended for the course', dateadd('HOUR', -2, current_timestamp), u.id
from books b, users u where b.title = 'Clean Architecture' and u.username = 'admin';
