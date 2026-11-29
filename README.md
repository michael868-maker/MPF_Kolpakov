# MPF_Kolpakov — Книга відгуків (Maven + Jetty 11 + JDBC/H2)

Веб-додаток Jakarta Servlet: одна сторінка з формою відгуку та список відгуків, дані зберігаються в H2 (файловий режим).

## Версії

| Засіб | Версія |
|---|---|
| JDK | 17 |
| Maven | 3.9.x |
| Jetty (jetty-maven-plugin) | 11.0.24 |
| Jakarta Servlet API | 5.0.0 |
| H2 | 2.2.224 |
| Jackson Databind | 2.17.2 |
| SLF4J / Logback | 2.0.13 / 1.5.6 |

## Запуск

```bash
mvn clean compile
mvn jetty:run
# зупинити: Ctrl+C
```

Сторінка: http://localhost:8080/

## База даних

- URL: `jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE` (користувач `sa`, без пароля)
- Файл: `./data/guest.mv.db` — відносно папки, з якої запущено `mvn jetty:run` (корінь проєкту)
- Таблиця створюється автоматично під час старту (`AppInit`).

## Ендпоїнти

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/` | HTML-сторінка з формою та списком |
| GET | `/comments` | 200 + JSON-масив відгуків (останні зверху); 500 `DB error` |
| POST | `/comments` | параметри `author` (≤ 64), `text` (≤ 1000); 204 без тіла; 400 — помилка валідації; 500 `DB error` |

Перевірка з консолі:

```bash
curl -i -X POST -d "author=Ivan" -d "text=Hello" http://localhost:8080/comments
curl -i http://localhost:8080/comments
```

Після успішного додавання в консолі з'являється лог:

```
INFO  [qtp...] a.w.CommentsServlet - New comment: id=1, author='Ivan', length=5
```
