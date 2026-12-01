# MPF_Kolpakov — Лабораторна 4: Spring Core & Boot (IoC / DI)

Проєкт Лаб 2 (core / persistence / web, сервлети + JSP) переведено на Spring Boot 3.3:
об'єкти створює і зв'язує IoC-контейнер Spring, налаштування — в `application.properties`.

Історія: Лаб 1 — тег `lab1`, Лаб 2 — тег `lab2`, Лаб 3 (Javalin) — гілка `lab3-javalin`, Лаб 4 — `main`.

## Модулі та біни

| Модуль | Що змінилось | Біни |
|---|---|---|
| `core` | без змін, без залежності від Spring (перевіряє ArchUnit) | — (сервіси реєструються через `@Bean`) |
| `persistence` | репозиторії отримують `DataSource` через конструктор; `Db`/`DbInit` видалено | `@Repository JdbcBookRepository`, `@Repository JdbcCommentRepository` |
| `web` | `web.xml` видалено, запуск через `main()` з `@SpringBootApplication` | `@Configuration CoreConfig` (`@Bean BookService`, `CommentService`, `Clock`), `@Configuration ServletConfig` (сервлети, фільтр), `@Service AppInfoService`, `@Component StartupReport`, `AppProperties` (`@ConfigurationProperties`) |

Ін'єкція: через конструктор — сервлети, сервіси, репозиторії, `StartupReport`; через поле — `@Autowired ApplicationContext` в `AppInfoService`.
Життєвий цикл: `@PostConstruct` / `@PreDestroy` в `AppInfoService`.

## Версії

JDK 17, Maven 3.9.x, Spring Boot 3.3.4 (Spring 6.1, вбудований Tomcat 10.1), JSTL 3.0, H2 2.2.224, HikariCP, JUnit 5, ArchUnit 1.3.0.

## Збірка та запуск (з кореня проєкту)

```bash
mvn clean install                 # збірка + тести (ArchUnit, unit, @SpringBootTest)
mvn -pl web spring-boot:run       # запуск
```

або `java -jar web/target/web.war` (виконуваний WAR із вбудованим Tomcat).

У IntelliJ: запустити `main()` класу `sumdu.edu.ua.web.AppInit`, у Run Configuration вказати
Working directory = папка модуля `web` (потрібно, щоб Tomcat знайшов JSP у `src/main/webapp`).

- Каталог: http://localhost:8080/books
- Інформація про застосунок і біни: http://localhost:8080/api/info
- JSON API: http://localhost:8080/api/books

## Налаштування (`web/src/main/resources/application.properties`)

| Параметр | Значення |
|---|---|
| `spring.application.name` | `MPF_Kolpakov Book Catalog` |
| `server.port` | `8080` |
| `spring.datasource.url` | `jdbc:h2:file:./data/library;AUTO_SERVER=TRUE` (файл у папці запуску, для `spring-boot:run` — `web/data`) |
| `spring.sql.init.mode` | `always` — `schema.sql` з модуля persistence виконується при старті |
| `app.version`, `app.author`, `app.default-page-size`, `app.welcome-message` | власні параметри → `AppProperties` |

## Ендпоїнти

| Метод | URL | Опис |
|---|---|---|
| GET | `/books?q=&page=&size=&sort=` | HTML-каталог (розмір сторінки за замовчуванням — `app.default-page-size`) |
| GET | `/books/{id}` | сторінка книги з коментарями |
| POST | `/books/{id}/comments`, `/books/{id}/comments/{cid}/delete` | додати / видалити коментар |
| GET | `/api/books`, `/api/books/{id}`, `/api/books/{id}/comments` | JSON API |
| POST | `/api/books`, `/api/books/{id}/comments` | 201 |
| DELETE | `/api/books/{id}/comments/{cid}` | 204 / 404 / 409 |
| GET | `/api/info` | назва, версія, параметри з properties і список бінів проєкту |
