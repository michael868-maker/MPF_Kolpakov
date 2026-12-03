# MPF_Kolpakov — Лабораторна 10: обробка винятків, AOP і тестування

Видалення коментаря перенесено в сервіс core з валідацією та власними винятками, винятки перетворюються
на HTTP-відповіді глобальним обробником, виклики сервісів логуються аспектами AOP, поведінку покрито
юніт-тестами (JUnit 5 + Mockito) та інтеграційними тестами (Spring Boot Test + MockMvc).

Історія: Лаб 1 — тег `lab1`, …, Лаб 8 — `lab8`, Лаб 9 — `lab9`, Лаб 10 — `main`.

## Що додано

| Модуль | Класи |
|---|---|
| `core` | винятки `InvalidCommentDeleteException`, `CommentTooOldException`, `BookNotFoundException`, `CommentNotFoundException`, `InvalidCommentTextException` (пакет `core.exception`); `CommentService.delete(bookId, commentId, createdAt)`, `CommentService.validateText(..)` (заборонені слова, довжина); `CommentServiceTest` (Mockito) |
| `web` | `error/GlobalApiExceptionHandler` (`@RestControllerAdvice`, JSON `{"error": "..."}`), `error/ErrorPageAdvice` (HTML: редірект на `/error-page`), `aop/CommentServiceLoggingAspect`, `aop/ServiceTimingAspect`, `config/ServiceConfig`, оновлений `CommentsController`; тести `CommentDeleteExceptionTest` (`@MockBean`), `CommentDeleteFlowTest` |

## Видалення коментаря

| Запит | Результат |
|---|---|
| `POST /comments/delete` (`bookId`, `commentId`, `createdAt`) — форма на сторінці книги, ADMIN | успіх → редірект на `/books/{bookId}`; помилка → JSON |
| `POST /api/comments/delete` — те саме для Postman, Basic Auth `admin/admin123` | `{"message":"Коментар видалено",...}` або JSON-помилка |

| Ситуація | Виняток | Відповідь |
|---|---|---|
| `bookId <= 0` або `commentId <= 0` | `InvalidCommentDeleteException` | 400 `{"error":"Некоректний ідентифікатор книги або коментаря"}` |
| немає `createdAt` | `InvalidCommentDeleteException` | 400 |
| `createdAt` старший за 24 год | `CommentTooOldException` | 400 `{"error":"Коментар створено більше ніж 24 години тому і не може бути видалений"}` |
| немає такого коментаря | `CommentNotFoundException` | 404 |
| немає книги | `BookNotFoundException` | 404 |
| `createdAt=yesterday` | `MethodArgumentTypeMismatchException` | 400 |

`createdAt` — момент часу у форматі ISO-8601, наприклад `2024-01-01T00:00:00Z`.

## AOP

- `CommentServiceLoggingAspect` — `@Around("execution(* sumdu.edu.ua.core.service.CommentService.delete(..))")`: параметри, час, помилки (виняток прокидається далі).
- `ServiceTimingAspect` — `@Around("execution(* sumdu.edu.ua.core.service..*(..))")`: час кожного методу сервісів (`[TIMING]`, DEBUG; повільні > 200 мс — WARN).

## Збірка та запуск

```bash
mvn clean install
mvn -pl web spring-boot:run
```

Демо-акаунти: `admin / admin123` (ADMIN), `student / student123` (USER).
