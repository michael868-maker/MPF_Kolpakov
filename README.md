# MPF_Kolpakov — Комплексна лабораторна: розгортання на Render

Багатомодульний Spring Boot-застосунок (каталог книг з коментарями, реєстрацією, ролями USER / ADMIN)
розгортається у хмарі: Docker-образ на Render Web Service, база даних — Render Managed PostgreSQL,
CI/CD — GitHub Actions, пошта — Resend HTTP API, моніторинг — Spring Boot Actuator.

Історія: Лаб 1 — тег `lab1`, …, Лаб 9 — `lab9`, Лаб 10 — `lab10`, комплексна — `main` / `predeploy` / `deploy`.

## Інфраструктура

```
GitHub (код)                 GitHub Actions                     Render
main ──push──> predeploy ──> build: mvn package + тести ──ok──> deploy ──> Web Service (Docker)
                              (PostgreSQL service container)                  │  SPRING_DATASOURCE_*
                              artifact web.jar                                ▼
                                                                Managed PostgreSQL (internal URL)
```

## Змінні середовища

| Змінна | Призначення | Локально за замовчуванням |
|---|---|---|
| `SPRING_DATASOURCE_URL` | JDBC URL, напр. `jdbc:postgresql://dpg-xxxx-a:5432/mpf_labs` | `jdbc:postgresql://localhost:5432/mpf_labs` |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | облікові дані БД | `mpf_user` / `mpf_pass` |
| `PORT` | порт (задає Render) | `8080` |
| `APP_BASE_URL` | публічна адреса для посилань у листах | `http://localhost:8080` |
| `RESEND_API_KEY` | ключ Resend (секрет) | порожньо — пошта вимкнена |
| `MAIL_FROM` | відправник | `Book App <onboarding@resend.dev>` |
| `APP_MAIL_ADMIN` | отримувач службових листів | — |
| `SHOW_SQL`, `AOP_LOG_LEVEL` | детальні логи (необов'язково) | `false`, `INFO` |

## Запуск локально

```bash
# PostgreSQL у Docker (один раз)
docker run -d --name mpf-pg -e POSTGRES_DB=mpf_labs -e POSTGRES_USER=mpf_user -e POSTGRES_PASSWORD=mpf_pass -p 5432:5432 postgres:16-alpine

mvn clean install
mvn -pl web spring-boot:run

# без PostgreSQL: H2 у режимі сумісності з PostgreSQL
mvn -pl web spring-boot:run -Dspring-boot.run.profiles=local
```

Docker-образ: `docker build -t mpf-kolpakov-web .` і `docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=... mpf-kolpakov-web`.

## Actuator

| Endpoint | Доступ |
|---|---|
| `/actuator/health` | публічний (health check Render), `{"status":"UP"}` |
| `/actuator/info` | публічний: назва, версія, автор, Java |
| `/actuator/metrics`, `/actuator/metrics/http.server.requests` | лише ADMIN |

Демо-акаунти: `admin / admin123` (ADMIN), `student / student123` (USER).
