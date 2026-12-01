# MPF_Kolpakov — Лабораторна 5: Spring MVC (REST-контролери)

Застосунок Лаб 4 (Spring Boot + сервлети) переведено на архітектуру Spring MVC без шару View:
сервлети замінено контролерами `@RestController`, запити маршрутизує `DispatcherServlet`, відповіді — JSON.

Історія: Лаб 1 — тег `lab1`, Лаб 2 — `lab2`, Лаб 3 (Javalin) — гілка `lab3-javalin`, Лаб 4 — тег `lab4`, Лаб 5 — `main`.

## Структура модуля web

| Пакет | Класи |
|---|---|
| `web` | `AppInit` — `@SpringBootApplication`, `main()` |
| `config` | `WebConfig` (`@Configuration @EnableWebMvc`, `WebMvcConfigurer`), `CoreConfig` (`@Bean` сервіси core), `AppProperties` |
| `web.controller` | `BooksController`, `CommentsController`, `InfoController` (`@RestController`) |
| `web.error` | `GlobalExceptionHandler` (`@RestControllerAdvice`) |
| `web.interceptor` | `RequestLoggingInterceptor` (`HandlerInterceptor`) |
| `web.dto` | `BookRequest`, `CommentRequest`, `BookDetailsResponse`, `ApiError` |

`core` — моделі, порти, сервіси (додано update/delete книги, перевірку id > 0); `persistence` — JDBC/H2 (`@Repository`).

## Збірка та запуск (з кореня проєкту)

```bash
mvn clean install                 # збірка + тести (unit, ArchUnit, @SpringBootTest, MockMvc)
mvn -pl web spring-boot:run       # або: java -jar web/target/web.jar
```

БД: `jdbc:h2:file:./data/library;AUTO_SERVER=TRUE` (для `spring-boot:run` — папка `web/data`).

## Маршрути

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/books?q=&page=&size=&sort=` | 200, сторінка книг (JSON) |
| GET | `/books/{id}` | 200, книга + коментарі; 404; 400 (id не число або ≤ 0) |
| POST | `/books` | 201 + `Location`, тіло `{"title","author","pubYear"}` |
| PUT | `/books/{id}` | 200 / 400 / 404 |
| DELETE | `/books/{id}` | 204 / 404 (коментарі видаляються каскадно) |
| GET | `/comments?bookId=&author=&since=&page=&size=` | 200 / 404 |
| POST | `/comments` | 201, тіло `{"bookId","author","text"}` |
| DELETE | `/comments/{id}?bookId=` | 204 / 404 / 409 (старший за 24 год) |
| GET | `/info` | параметри застосунку і біни |
| GET | `/` | redirect → `/books` |

Помилки (`GlobalExceptionHandler`): 400, 404, 405, 409, 500 у форматі

```json
{"timestamp":"2026-12-01T14:00:00Z","status":404,"error":"Not Found","message":"Book 999 not found","path":"/books/999"}
```

Готові запити — у файлі `requests.http` (IntelliJ HTTP Client) або для Postman / curl.
