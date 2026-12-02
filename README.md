# MPF_Kolpakov — Лабораторна 9: Spring Security (автентифікація та авторизація)

Каталог книг захищено Spring Security: вхід через форму, реєстрація з підтвердженням e-mail,
ролі `USER` і `ADMIN`, паролі у вигляді хешів BCrypt, REST API з HTTP Basic.

Історія: Лаб 1 — тег `lab1`, Лаб 2 — `lab2`, Лаб 3 — гілка `lab3-javalin`, Лаб 4 — `lab4`, Лаб 5 — `lab5`,
Лаб 6 — `lab6`, Лаб 7 — `lab7`, Лаб 8 — `lab8`, Лаб 9 — `main`.

## Облікові записи (демо)

| Логін | Пароль | Роль |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `student` | `student123` | USER |
| `reader` | `reader123` | USER |

Міграція `V4__security.sql` записує паролі як `{noop}...`; під час першого запуску `DemoPasswordsInitializer`
замінює їх на хеші BCrypt (`$2a$10$...`), тож у БД відкритих паролів не лишається.

## Права доступу

| URL | Гість | USER | ADMIN |
|---|---|---|---|
| `/login`, `/register`, `/confirm`, статика | ✔ | ✔ | ✔ |
| `GET /books`, `/books/{id}`, `/users/**` | → `/login` | ✔ | ✔ |
| `POST /books/{id}/comments` | → `/login` | ✔ (автор — поточний користувач) | ✔ |
| `/books/add`, `/books/{id}/edit`, `/books/{id}/delete`, видалення коментарів, листи, `/h2-console`, `/info` | → `/login` | 403 | ✔ |
| `/api/**` (HTTP Basic) | 401 JSON | 403 JSON | ✔ |

Додатково методи `BookAdminService` позначені `@PreAuthorize("hasRole('ADMIN')")`.

## Що додано

| Модуль | Класи |
|---|---|
| `core` | `User` (+ email, passwordHash, enabled), `RegistrationResult`; порти `PasswordHasher`, `VerificationMailPort`; `UserService.register / confirm / rehashPlainPasswords` |
| `persistence` | `UserEntity` (+ email, enabled, verification_token), `V4__security.sql` |
| `web` | `config/SecurityConfig` (два `SecurityFilterChain`: API і сторінки, BCrypt), `security/AppUserDetailsService`, `BCryptPasswordHasher`, `SecurityAuditListener`, `ApiSecurityErrors`; `AuthController` (`/login`, `/register`, `/confirm`, `/403`), `BooksApiController` (`/api/books`), `BookAdminService` (`@PreAuthorize`); шаблони `auth/*.html`, `error/403.html`, `error/404.html`, лист `verify_account.ftl` |

## Збірка та запуск

```bash
mvn clean install
mvn -pl web spring-boot:run
```

- http://localhost:8080/login — вхід; http://localhost:8080/register — реєстрація
- Postman: `GET http://localhost:8080/api/books` — без авторизації 401, Basic `student/student123` — 403, `admin/admin123` — 200

Якщо задано `MAIL_USERNAME` / `MAIL_PASSWORD`, новий користувач отримує лист із посиланням
`/confirm?code=...` і може увійти лише після підтвердження. Без налаштованої пошти акаунт активується одразу.

Аудит безпеки пишеться в лог `SECURITY_AUDIT`: `LOGIN success`, `LOGIN failed`, `LOGOUT`, `ACCESS DENIED`.

## Версії

JDK 17, Spring Boot 3.3.4 (Spring Security 6.3, Spring Data JPA, Flyway 10), H2, Thymeleaf 3.1 + thymeleaf-extras-springsecurity6, FreeMarker, JUnit 5, spring-security-test, ArchUnit 1.3.0.
