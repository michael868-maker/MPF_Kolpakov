package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Pages rendered by Thymeleaf: list, form binding, conditional elements, i18n, error page.
 * Since Lab 9 all pages need a login: the class runs as ADMIN (@WithMockUser), POST requests carry csrf().
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:lab9pages;DB_CLOSE_DELAY=-1",
    // tests never send real e-mails, even if MAIL_USERNAME is set in the shell
    "spring.mail.username=",
    "app.mail.admin="
})
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class ThymeleafPagesTest {

  private static final String UK = "uk";

  @Autowired
  private MockMvc mvc;

  @Test
  void booksPageRendersCollection() throws Exception {
    mvc.perform(get("/books").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(view().name("books"))
        .andExpect(model().attributeExists("books", "result"))
        .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
        .andExpect(content().string(containsString("Каталог книг")))
        .andExpect(content().string(containsString("Кобзар")));
  }

  @Test
  void emptyResultShowsNoBooksMessage() throws Exception {
    mvc.perform(get("/books").param("q", "zzz-no-such-book").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Немає книг")));
  }

  @Test
  void languageFollowsAcceptLanguageHeader() throws Exception {
    mvc.perform(get("/books").header(HttpHeaders.ACCEPT_LANGUAGE, "en"))
        .andExpect(content().string(containsString("Books catalog")));
    mvc.perform(get("/books").header(HttpHeaders.ACCEPT_LANGUAGE, "fr"))
        .andExpect(content().string(containsString("Catalogue des livres")));
  }

  @Test
  void langParameterSwitchesLanguageAndSetsCookie() throws Exception {
    mvc.perform(get("/books").param("lang", "en").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(cookie().exists("lang"))
        .andExpect(content().string(containsString("Books catalog")));
  }

  @Test
  void addFormIsBoundToBookForm() throws Exception {
    mvc.perform(get("/books/add").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(view().name("book-form"))
        .andExpect(model().attributeExists("bookForm"))
        .andExpect(content().string(containsString("name=\"title\"")))
        .andExpect(content().string(containsString("Нова книга")));
  }

  @Test
  void validFormAddsBookAndRedirects() throws Exception {
    mvc.perform(post("/books/add").with(csrf())
            .param("title", "Spring in Action")
            .param("author", "Craig Walls")
            .param("pubYear", "2022"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/books"))
        .andExpect(flash().attribute("flashKey", "flash.bookAdded"))
        // no MAIL_USERNAME in tests -> letter is skipped, the book is still saved
        .andExpect(flash().attribute("mailKey", "flash.mailDisabled"));

    mvc.perform(get("/books").param("q", "Spring in Action"))
        .andExpect(content().string(containsString("Craig Walls")));
  }

  @Test
  void invalidFormIsShownAgainWithErrors() throws Exception {
    mvc.perform(post("/books/add").with(csrf())
            .header(HttpHeaders.ACCEPT_LANGUAGE, UK)
            .param("title", "")
            .param("author", "Someone")
            .param("pubYear", "1999"))
        .andExpect(status().isOk())
        .andExpect(view().name("book-form"))
        .andExpect(model().attributeHasFieldErrors("bookForm", "title"))
        .andExpect(content().string(containsString("Вкажіть назву книги")))
        .andExpect(content().string(containsString("value=\"Someone\"")));
  }

  @Test
  void bookPageShowsComments() throws Exception {
    mvc.perform(get("/books/1").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(view().name("book"))
        .andExpect(content().string(containsString("Архів")));
  }

  @Test
  void commentFormsRedirectWithFlashMessages() throws Exception {
    mvc.perform(post("/books/2/comments").with(user("student").roles("USER")).with(csrf())
            .param("text", "Interesting book"))
        .andExpect(redirectedUrl("/books/2"))
        .andExpect(flash().attribute("flashKey", "flash.commentAdded"));

    // +20%: forbidden word -> InvalidCommentTextException -> message on the book page
    mvc.perform(post("/books/2/comments").with(user("student").roles("USER")).with(csrf())
            .param("text", "Найкраще казино тут"))
        .andExpect(redirectedUrl("/books/2"))
        .andExpect(flash().attribute("errorKey", "error.commentInvalid"))
        .andExpect(flash().attribute("errorDetail", "Коментар містить заборонене слово: казино"));
  }

  @Test
  void mailPreviewIsRenderedByFreemarker() throws Exception {
    mvc.perform(get("/books/1/mail-preview"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
        .andExpect(content().string(containsString("Кобзар")))
        .andExpect(content().string(containsString("Раритетне видання!")))
        .andExpect(content().string(containsString("BookApp &copy;")));
  }

  @Test
  void usersPageListsUsers() throws Exception {
    mvc.perform(get("/users").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(view().name("users"))
        .andExpect(content().string(containsString("student")))
        .andExpect(content().string(containsString("reader")));
  }

  @Test
  void userCommentsPageShowsCommentsWithBooks() throws Exception {
    // users from Flyway V3: 1 admin, 2 student, 3 reader
    mvc.perform(get("/users/2/comments").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isOk())
        .andExpect(view().name("user-comments"))
        .andExpect(model().attribute("username", "student"))
        .andExpect(content().string(containsString("Класика, яку варто перечитувати")))
        .andExpect(content().string(containsString("Clean Code")));

    mvc.perform(get("/users/999/comments"))
        .andExpect(status().isNotFound());
  }

  @Test
  void unknownBookShowsErrorPage() throws Exception {
    mvc.perform(get("/books/999").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
        .andExpect(status().isNotFound())
        .andExpect(view().name("error/404"))
        .andExpect(content().string(containsString("не знайдено")));
  }
}
