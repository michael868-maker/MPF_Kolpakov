# MPF_Kolpakov — Лабораторна 2: 3-рівнева архітектура (core / persistence / web)

Багатомодульний Maven-проєкт: каталог книг з пошуком, сортуванням, пагінацією та коментарями.
Стан Лабораторної 1 (книга відгуків) — у тегу `lab1`.

## Модулі

| Модуль | Packaging | Вміст | Залежить від |
|---|---|---|---|
| `core` | jar | доменні моделі, порти (інтерфейси), сервіси з бізнес-правилами | — |
| `persistence` | jar | JDBC/H2 реалізації портів, `schema.sql` | core, h2 |
| `web` | war | сервлети, JSP, фільтр помилок, композиція залежностей (`config.Beans`) | core (+ persistence лише в `config`) |

## Версії

JDK 17, Maven 3.9.x, Jetty 11.0.24, Jakarta Servlet 5.0, H2 2.2.224, Jackson 2.17.2, SLF4J 2.0.13 / Logback 1.5.6, JUnit 5.10.2, ArchUnit 1.3.0.

## Збірка, тести, запуск (з кореня проєкту)

```bash
mvn clean install          # збирає всі модулі та запускає тести (ArchUnit + unit)
mvn -pl web jetty:run      # запуск web на Jetty
```

Сторінка: http://localhost:8080/books

## База даних

`jdbc:h2:file:./data/library;AUTO_SERVER=TRUE` (користувач `sa`, без пароля) — файл `./data/library.mv.db`
відносно папки, з якої запущено Maven. Схема і демо-дані (12 книг + 1 «старий» коментар) створюються при старті.

## Ендпоїнти

HTML:

| Метод | URL | Опис |
|---|---|---|
| GET | `/books?q=&page=&size=&sort=` | каталог: пошук, пагінація (`page` з 0, `size` 1..100), сортування `id|title|author|pubYear` + `,asc|,desc` |
| GET | `/books/{id}` | сторінка книги з коментарями |
| POST | `/books/{id}/comments` | додати коментар (форма `author`, `text`) |
| POST | `/books/{id}/comments/{cid}/delete` | видалити коментар (лише протягом 24 год) |

JSON API:

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/api/books?q=&page=&size=&sort=` | 200, сторінка книг |
| POST | `/api/books` | 201, `{"title","author","pubYear"}` |
| GET | `/api/books/{id}` | 200 / 404 |
| GET | `/api/books/{id}/comments?author=&since=&page=&size=` | 200 / 404 |
| POST | `/api/books/{id}/comments` | 201, `{"author","text"}` |
| DELETE | `/api/books/{id}/comments/{cid}` | 204 / 404 / 409 |

Коди помилок: 400 — валідація, 404 — не знайдено, 409 — порушення бізнес-правила (коментар старший за 24 год), 500 — внутрішня помилка.
Формат помилки:

```json
{"timestamp":"2026-11-28T18:00:00Z","status":409,"error":"Conflict","message":"Comment can be deleted only within 24 hours after creation","path":"/api/books/1/comments/1"}
```

## Логування

- `INFO` — створення / видалення коментаря (id, bookId, author, length)
- `WARN` — відповіді 4xx (метод, шлях, статус, причина)
- `ERROR` — відповіді 5xx (зі stack trace)
