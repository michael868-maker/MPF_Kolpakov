package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * The whole chain with the real CommentService, H2 database, security and AOP proxies:
 * controller -> aspect -> service -> JPA adapter, and exceptions -> GlobalApiExceptionHandler / ErrorPageAdvice.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:lab10flow;DB_CLOSE_DELAY=-1",
    "spring.mail.username=",
    "app.mail.admin="
})
@AutoConfigureMockMvc
class CommentDeleteFlowTest {

  @Autowired
  private MockMvc mvc;

  @Autowired
  private CommentService commentService;

  @Autowired
  private BookService bookService;

  @Test
  void coreServicesAreWrappedByAopProxies() {
    assertTrue(AopUtils.isAopProxy(commentService), "CommentServiceLoggingAspect + ServiceTimingAspect");
    assertTrue(AopUtils.isAopProxy(bookService), "ServiceTimingAspect covers sumdu.edu.ua.core.service..*");
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void freshCommentIsDeleted() throws Exception {
    Comment c = commentService.add(3, "admin", "Тимчасовий коментар для видалення");

    mvc.perform(post("/comments/delete").with(csrf())
            .param("bookId", "3")
            .param("commentId", String.valueOf(c.getId()))
            .param("createdAt", c.getCreatedAt().toString()))
        .andExpect(redirectedUrl("/books/3"))
        .andExpect(flash().attribute("flashKey", "flash.commentDeleted"));

    mvc.perform(get("/books/3"))
        .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Тимчасовий коментар"))));
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void seededTwoDaysOldCommentGives400Json() throws Exception {
    // comment #1 from Flyway V3 was created 2 days ago; the book page sends its real createdAt
    String page = mvc.perform(get("/books/1")).andReturn().getResponse().getContentAsString();
    String marker = "name=\"commentId\" value=\"1\">";
    int i = page.indexOf(marker);
    assertTrue(i > 0, "delete form of comment #1 is on the page");
    String rest = page.substring(i);
    String createdAt = rest.substring(rest.indexOf("name=\"createdAt\" value=\"") + 24);
    createdAt = createdAt.substring(0, createdAt.indexOf('"'));

    mvc.perform(post("/comments/delete").with(csrf())
            .param("bookId", "1").param("commentId", "1").param("createdAt", createdAt))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value(CommentService.MSG_TOO_OLD));
  }

  @Test
  void apiWithBasicAuthReturnsJsonErrors() throws Exception {
    mvc.perform(post("/api/comments/delete").with(httpBasic("admin", "admin123"))
            .param("bookId", "0").param("commentId", "5").param("createdAt", "2026-12-03T10:00:00Z"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value(CommentService.MSG_INVALID_IDS));

    mvc.perform(post("/api/comments/delete").with(httpBasic("admin", "admin123"))
            .param("bookId", "1").param("commentId", "1").param("createdAt", "2024-01-01T00:00:00Z"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value(CommentService.MSG_TOO_OLD));
  }

  @Test
  void userCannotDeleteComments() throws Exception {
    mvc.perform(post("/api/comments/delete").with(httpBasic("student", "student123"))
            .param("bookId", "1").param("commentId", "1").param("createdAt", "2026-12-03T10:00:00Z"))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void htmlPageErrorRedirectsToErrorPageWithMessage() throws Exception {
    // +20%: MVC advice - invalid input on a page -> redirect to /error-page with a flash message
    mvc.perform(get("/books/abc"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/error-page"))
        .andExpect(flash().attribute("status", 400))
        .andExpect(flash().attribute("detail", "Некоректне значення параметра 'id': abc"));

    mvc.perform(get("/error-page").flashAttr("status", 400).flashAttr("error", "Bad Request")
            .flashAttr("messageKey", "error.badRequest").flashAttr("detail", "Некоректне значення")
            .header(HttpHeaders.ACCEPT_LANGUAGE, "uk"))
        .andExpect(status().isOk())
        .andExpect(view().name("error"))
        .andExpect(model().attribute("detail", "Некоректне значення"))
        .andExpect(content().string(containsString("Некоректний запит")));
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void zeroIdOnHtmlPageRedirectsToo() throws Exception {
    mvc.perform(get("/books/0/edit"))
        .andExpect(redirectedUrl("/error-page"));
  }
}
