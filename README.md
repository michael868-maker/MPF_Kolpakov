# MPF_Kolpakov — Лабораторна 7: FreeMarker + HTML-листи через Gmail SMTP

Сторінки застосунку, як і в Лаб 6, рендерить Thymeleaf. FreeMarker використовується лише для HTML-листів:
після додавання книги через форму `/books/add` адміністратор отримує лист «Нова книга в каталозі».

Історія: Лаб 1 — тег `lab1`, Лаб 2 — `lab2`, Лаб 3 — гілка `lab3-javalin`, Лаб 4 — `lab4`, Лаб 5 — `lab5`, Лаб 6 — `lab6`, Лаб 7 — `main`.

## Що додано (модуль web)

| Файл | Призначення |
|---|---|
| `config/EmailFreemarkerConfig` | окрема `freemarker.template.Configuration` для листів: `classpath:/mail-templates/`, UTF-8, HTML-екранування |
| `config/AppMailProperties` | `app.mail.*`: отримувач, адреса застосунку, URL логотипу, рік «раритетності» |
| `web/mail/EmailTemplateProcessor` | шаблон + модель → HTML |
| `web/mail/MailService` | модель листа, рендеринг, відправка через `JavaMailSender` (`MimeMessageHelper`, HTML) |
| `web/controller/BooksController` | після збереження книги викликає `MailService` (помилка пошти не ламає додавання) |
| `web/controller/BookMailController` | `GET /books/{id}/mail-preview` — лист у браузері; `POST /books/{id}/mail` — надіслати лист про будь-яку книгу |
| `resources/mail-templates/new_book.ftl` | лист: змінні, `<#if>` «Раритетне видання!», `<#list>` відгуків, дата `yyyy-MM-dd HH:mm`, кнопка |
| `resources/mail-templates/layout/header.ftl`, `footer.ftl` | логотип (raw GitHub URL), панель, футер «BookApp © рік» |
| `resources/static/img/logo.png` | логотип, який лист завантажує з GitHub |

## Налаштування пошти (секрети — лише в змінних середовища)

```powershell
$env:MAIL_USERNAME = "your.name@gmail.com"     # Gmail-адреса
$env:MAIL_PASSWORD = "abcdefghijklmnop"        # 16-символьний App Password, без пробілів
$env:MAIL_TO       = "your.name@gmail.com"     # кому надсилати (необов'язково)
mvn -pl web spring-boot:run
```

Без цих змінних застосунок працює, але листи не надсилаються (повідомлення «пошту не налаштовано»).
Mailtrap замість Gmail: додатково `MAIL_HOST=sandbox.smtp.mailtrap.io`, `MAIL_PORT=2525`, логін/пароль з Mailtrap.

## Збірка та запуск

```bash
mvn clean install
mvn -pl web spring-boot:run
```

- http://localhost:8080/books — каталог; http://localhost:8080/books/add — форма (після збереження → лист)
- http://localhost:8080/books/1/mail-preview — як виглядає лист (FreeMarker), без надсилання
- у лозі: `Email sent to ... with subject 'Нова книга в каталозі: ...'` або `Failed to send email ...`

Логотип у листі завантажується з
`https://raw.githubusercontent.com/michael868-maker/MPF_Kolpakov/main/web/src/main/resources/static/img/logo.png`,
тому він з'явиться після push у публічний репозиторій.

## Версії

JDK 17, Spring Boot 3.3.4 (Spring MVC 6.1, Thymeleaf 3.1, FreeMarker 2.3.33, Jakarta Mail / Angus Mail 2.0), H2 2.2.224, JUnit 5 + Mockito, ArchUnit 1.3.0.
