# MPF_Kolpakov — Лабораторна 3: мікрофреймворк Javalin (гілка `lab3-javalin`)

HTTP-рівень модуля `web` переписано з Servlet API на Javalin 6. Модулі `core` і `persistence` — без змін (як у Лаб 2).
Лаб 2 (сервлети + JSP) — у гілці `main`, Лаб 1 — тег `lab1`.

## Модулі

| Модуль | Packaging | Вміст |
|---|---|---|
| `core` | jar | доменні моделі, порти, сервіси (без змін) |
| `persistence` | jar | JDBC/H2 реалізації портів, `schema.sql` (без змін) |
| `web` | jar | `JavalinBookApp` (main), контролери, middleware, обробка винятків, статична сторінка |

## Версії

JDK 17, Maven 3.9.x, Javalin 6.2.0 (вбудований Jetty 11), H2 2.2.224, Jackson 2.17.2, SLF4J 2.0.13 / Logback 1.5.6, JUnit 5.10.2, ArchUnit 1.3.0.

## Збірка та запуск (з кореня проєкту)

```bash
mvn clean install            # збірка всіх модулів + тести
mvn -pl web exec:java        # запуск sumdu.edu.ua.web.JavalinBookApp
```

Або в IntelliJ: запустити `main()` класу `JavalinBookApp`.

- Сторінка-клієнт: http://localhost:8080/
- API: http://localhost:8080/api/books

БД: `jdbc:h2:file:./data/library;AUTO_SERVER=TRUE` (файл `./data/library.mv.db` у папці запуску).

## Маршрути

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/api/books?q=&page=&size=&sort=` | 200, сторінка книг (`sort`: `id|title|author|pubYear` + `,asc|,desc`) |
| GET | `/api/books/{id}` | 200 / 404 |
| POST | `/api/books` | 201, тіло `{"title","author","pubYear"}` |
| GET | `/api/books/{id}/comments?author=&since=&page=&size=` | 200 / 404 |
| POST | `/api/comments` | 201, тіло `{"bookId","author","text"}` |
| DELETE | `/api/books/{bookId}/comments/{commentId}` | 204 / 404 / 409 (старший за 24 год) |

Помилки (через `app.exception()`): 400 — валідація, 404 — не знайдено, 409 — бізнес-правило, 500 — інше.

```json
{"timestamp":"2026-12-01T12:00:00Z","status":404,"error":"Not Found","message":"Book 999 not found","path":"/api/books/999"}
```

## Логування

- middleware `app.before()` / `app.after()`: `INFO GET /api/books` та `INFO GET /api/books -> 200 (5 ms)`
- `INFO` — створення / видалення коментаря
- `WARN` — 4xx, `ERROR` — 5xx (зі stack trace)

## Приклад запитів (REST Client / Postman)

```http
GET http://localhost:8080/api/books?q=java&sort=pubYear,desc

###
POST http://localhost:8080/api/comments
Content-Type: application/json

{"bookId": 1, "author": "Student", "text": "Interesting book"}
```
