# MPF_Kolpakov — Лабораторна 8: JPA / Hibernate, Flyway, користувачі

Шар доступу до даних переведено з JDBC на JPA/Hibernate і Spring Data JPA, схемою БД керує Flyway.
Додано сутність користувача та сторінку коментарів користувача.

Історія: Лаб 1 — тег `lab1`, Лаб 2 — `lab2`, Лаб 3 — гілка `lab3-javalin`, Лаб 4 — `lab4`, Лаб 5 — `lab5`, Лаб 6 — `lab6`, Лаб 7 — `lab7`, Лаб 8 — `main`.

## Модулі

| Модуль | Вміст |
|---|---|
| `core` | доменні моделі `Book`, `Comment` (+ `userId`), `User`; порти `CatalogRepositoryPort`, `CommentRepositoryPort`, `UserRepositoryPort`; сервіси `BookService`, `CommentService` (+ `getCommentsByUser`), `UserService` — без JPA і Spring |
| `persistence` | `jpa/entity`: `BookEntity`, `UserEntity`, `CommentEntity` (зв'язки One-To-Many / Many-To-One); `jpa/repository`: `BookJpaRepository`, `UserJpaRepository`, `CommentJpaRepository` (Spring Data); `jpa/adapter`: реалізації портів з `@Transactional`; `db/migration`: Flyway |
| `web` | Thymeleaf-сторінки, `UserController` (`/users`, `/users/{id}/comments`), `PersistenceConfig` (`@EnableJpaRepositories`, `@EntityScan`) |

JDBC-код (`Db`, `DbInit`, `Jdbc*Repository`, `schema.sql`) видалено; ArchUnit перевіряє, що жоден клас не використовує `java.sql`.

## Схема БД (Flyway)

| Міграція | Що робить |
|---|---|
| `V1__init.sql` | таблиці `books`, `comments`, FK `comments.book_id → books.id ON DELETE CASCADE` |
| `V2__users.sql` | таблиця `users` (unique `username`), колонка `comments.user_id`, FK `ON DELETE SET NULL` |
| `V3__seed_data.sql` | 12 книг, 3 користувачі (`admin`, `student`, `reader`), 6 коментарів |

## Збірка та запуск

```bash
mvn clean install
mvn -pl web spring-boot:run
```

- http://localhost:8080/books — каталог
- http://localhost:8080/users — користувачі; http://localhost:8080/users/2/comments — коментарі `student`
- http://localhost:8080/h2-console — JDBC URL `jdbc:h2:file:./data/bookapp`, user `sa`, пароль порожній

У консолі: `Successfully applied 3 migrations` (Flyway) і SQL-запити Hibernate (`spring.jpa.show-sql=true`).

Нова БД — файл `web/data/bookapp.mv.db` (стара `library` не має історії Flyway і більше не використовується).

## Налаштування

```properties
spring.jpa.hibernate.ddl-auto=none        # схемою керує Flyway
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.h2.console.enabled=true
```

Пошта (Лаб 7) — як і раніше через змінні `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_TO`.

## Версії

JDK 17, Spring Boot 3.3.4 (Spring Data JPA, Hibernate 6.5, Flyway 10), H2 2.2.224, Thymeleaf 3.1, FreeMarker 2.3.33, JUnit 5, ArchUnit 1.3.0.
