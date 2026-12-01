# MPF_Kolpakov — Лабораторна 6: Thymeleaf у Spring MVC

Застосунок Лаб 5 (REST-контролери, JSON) переведено на серверний рендеринг HTML:
контролери `@Controller` повертають імена представлень, Thymeleaf будує сторінки з даних `Model`.
Модулі `core` і `persistence` — без змін.

Історія: Лаб 1 — тег `lab1`, Лаб 2 — `lab2`, Лаб 3 — гілка `lab3-javalin`, Лаб 4 — `lab4`, Лаб 5 — `lab5`, Лаб 6 — `main`.

## Сторінки

| URL | Контролер → шаблон | Що показує |
|---|---|---|
| GET `/books?q=&sort=&page=&size=` | `BooksController.list` → `books.html` | таблиця книг (`th:each`), пошук, сортування, пагінація; «Немає книг» (`th:if`/`th:unless`) |
| GET `/books/add` | `showAddForm` → `book-form.html` | форма з прив'язкою до `BookForm` (`th:object`, `th:field`) |
| POST `/books/add` | `addBook` | валідація (`@Valid` + `BindingResult`) → помилки на формі або redirect на `/books` |
| GET `/books/{id}` | `bookPage` → `book.html` | книга, відгуки, форма відгуку, кнопки видалення |
| POST `/books/{id}/comments`, `/books/{id}/comments/{cid}/delete` | `CommentsController` | додавання / видалення відгуку + flash-повідомлення |
| будь-яка помилка | `ErrorPageAdvice` → `error.html` | 400 / 404 / 409 / 500 локалізованою мовою |
| GET `/info` | `InfoController` (`@RestController`) | JSON: параметри і біни |

Фрагменти: `templates/fragments/header.html` (`head(pageTitle)`, `header` — навігація і перемикач мов), `templates/fragments/footer.html`.
Підключення: `th:replace="~{fragments/header :: header}"`.

## Локалізація

- `messages.properties` — українська (за замовчуванням), `messages_en.properties`, `messages_fr.properties`; кодування UTF-8.
- Мова визначається так: параметр `?lang=uk|en|fr` (запам'ятовується в cookie `lang`, `LocaleChangeInterceptor` + `CookieLocaleResolver`) → інакше мова браузера (`Accept-Language`) → для мов без файлу — українська.
- Повідомлення валідації форми — також у `messages*.properties` (`NotBlank.bookForm.title` тощо).

> IntelliJ: Settings → Editor → File Encodings → *Default encoding for properties files* = **UTF-8**,
> інакше IDE може зіпсувати кирилицю при редагуванні `messages.properties`.

## Збірка та запуск (з кореня проєкту)

```bash
mvn clean install                 # збірка + тести (unit, ArchUnit, @SpringBootTest, MockMvc)
mvn -pl web spring-boot:run       # або java -jar web/target/web.jar
```

Відкрити: http://localhost:8080/books, http://localhost:8080/books?lang=en, http://localhost:8080/books/add

## Версії

JDK 17, Maven 3.9.x, Spring Boot 3.3.4 (Spring MVC 6.1, Thymeleaf 3.1, Hibernate Validator 8), H2 2.2.224, JUnit 5, ArchUnit 1.3.0.
