package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.service.BookAdminService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lab 9: authentication (form login with users from the DB, BCrypt), authorization by roles,
 * registration, e-mail confirmation, 401/403 for the REST API, role-dependent UI.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab9security;DB_CLOSE_DELAY=-1",
        "spring.mail.username=",
        "app.mail.admin="
})
@AutoConfigureMockMvc
class SecurityTest {

  private static final String UK = "uk";

  @Autowired
  private MockMvc mvc;

  @Autowired
  private UserService userService;

  @Autowired
  private PasswordEncoder encoder;

  @Autowired
  private BookAdminService bookAdminService;

  @Autowired
  private UserRepositoryPort userRepo;

  // ---------- authentication ----------

  @Test
  void guestIsRedirectedToLoginPage() throws Exception {
    mvc.perform(get("/books"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  void loginPageIsPublic() throws Exception {
    mvc.perform(get("/login").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("name=\"username\"")))
            .andExpect(content().string(containsString("name=\"password\"")))
            .andExpect(content().string(containsString("name=\"_csrf\"")));
  }

  @Test
  void demoPasswordsAreStoredAsBcrypt() {
    User admin = userService.findByUsername("admin");
    assertTrue(admin.getPasswordHash().startsWith("$2a$"), "BCrypt hash after the start-up migration");
    assertTrue(encoder.matches("admin123", admin.getPasswordHash()), "hash matches the demo password");
  }

  @Test
  void loginWithDatabaseUserRedirectsToBooks() throws Exception {
    mvc.perform(formLogin("/login").user("student").password("student123"))
            .andExpect(authenticated().withUsername("student").withRoles("USER"))
            .andExpect(redirectedUrl("/books"));
  }

  @Test
  void wrongPasswordIsRejected() throws Exception {
    mvc.perform(formLogin("/login").user("student").password("wrong"))
            .andExpect(unauthenticated())
            .andExpect(redirectedUrl("/login?error"));
  }

  @Test
  void logoutRedirectsToLoginWithLogoutParam() throws Exception {
    mvc.perform(post("/logout").with(user("student").roles("USER")).with(csrf()))
            .andExpect(redirectedUrl("/login?logout"));
  }

  @Test
  void postWithoutCsrfTokenIsForbidden() throws Exception {
    mvc.perform(post("/books/2/comments").with(user("student").roles("USER")).param("text", "no token"))
            .andExpect(status().isForbidden());
  }

  // ---------- authorization by role ----------

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void userCanViewBooksAndComments() throws Exception {
    mvc.perform(get("/books")).andExpect(status().isOk());
    mvc.perform(get("/books/1")).andExpect(status().isOk());
    mvc.perform(get("/users/2/comments")).andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void userGets403ForAdminPages() throws Exception {
    // AccessDeniedHandler sets 403 and forwards to the /403 page
    mvc.perform(get("/books/add"))
            .andExpect(status().isForbidden())
            .andExpect(forwardedUrl("/403"));
    mvc.perform(post("/books/1/delete").with(csrf())).andExpect(status().isForbidden());
    mvc.perform(get("/books/1/edit")).andExpect(status().isForbidden());
    mvc.perform(get("/h2-console")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void forbiddenPageShowsUserAndRoles() throws Exception {
    mvc.perform(get("/403").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(status().isForbidden())
            .andExpect(content().string(containsString("Недостатньо прав")))
            .andExpect(content().string(containsString("ROLE_USER")));
  }

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void preAuthorizeProtectsServiceMethods() {
    assertThrows(org.springframework.security.access.AccessDeniedException.class,
            () -> bookAdminService.delete(1), "USER cannot call an ADMIN method even bypassing the URL rules");
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void adminCanEditAndDeleteBooks() throws Exception {
    mvc.perform(post("/books/12/edit").with(csrf())
                    .param("title", "Edited title").param("author", "Somebody").param("pubYear", "2001"))
            .andExpect(redirectedUrl("/books/12"));
    mvc.perform(get("/books/12")).andExpect(content().string(containsString("Edited title")));

    mvc.perform(post("/books/11/delete").with(csrf()))
            .andExpect(redirectedUrl("/books"));
    mvc.perform(get("/books/11")).andExpect(status().isNotFound());
  }

  // ---------- role-dependent UI ----------

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void userDoesNotSeeAdminButtons() throws Exception {
    mvc.perform(get("/books").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(content().string(containsString("student")))
            .andExpect(content().string(containsString("Вийти")))
            .andExpect(content().string(not(containsString("/books/add"))))
            .andExpect(content().string(not(containsString("Редагувати"))));
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void adminSeesAdminButtons() throws Exception {
    mvc.perform(get("/books").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(content().string(containsString("/books/add")))
            .andExpect(content().string(containsString("Редагувати")))
            .andExpect(content().string(containsString("Вийти")));
  }

  @Test
  void guestDoesNotSeeLogoutButton() throws Exception {
    mvc.perform(get("/login").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(content().string(not(containsString("Вийти"))))
            .andExpect(content().string(containsString("Реєстрація")));
  }

  // ---------- REST API ----------

  @Test
  void apiReturns401ForGuest() throws Exception {
    mvc.perform(get("/api/books"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void apiReturns403ForUser() throws Exception {
    mvc.perform(get("/api/books").with(httpBasic("student", "student123")))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
  }

  @Test
  void apiWorksForAdminWithBasicAuth() throws Exception {
    mvc.perform(get("/api/books").with(httpBasic("admin", "admin123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items").isArray());
    mvc.perform(delete("/api/books/999").with(httpBasic("admin", "admin123")))
            .andExpect(status().isNotFound());
  }

  // ---------- registration and confirmation ----------

  @Test
  void registrationCreatesUserWithRoleUserAndHashedPassword() throws Exception {
    mvc.perform(post("/register").with(csrf())
                    .param("username", "newstudent").param("email", "new@student.com")
                    .param("password", "secret12").param("confirmPassword", "secret12"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("newstudent")));

    User u = userService.findByUsername("newstudent");
    assertEquals("USER", u.getRole(), "default role");
    assertTrue(encoder.matches("secret12", u.getPasswordHash()), "BCrypt hash, not plain text");
    assertTrue(u.isEnabled(), "mail is off in tests -> activated at once");

    mvc.perform(formLogin("/login").user("newstudent").password("secret12"))
            .andExpect(authenticated().withRoles("USER"));
  }

  @Test
  void registrationValidatesForm() throws Exception {
    mvc.perform(post("/register").with(csrf()).header(HttpHeaders.ACCEPT_LANGUAGE, UK)
                    .param("username", "student").param("email", "bad")
                    .param("password", "123").param("confirmPassword", "321"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Некоректний e-mail")))
            .andExpect(content().string(containsString("Паролі не збігаються")));
  }

  @Test
  void unconfirmedAccountCannotLogInUntilConfirmed() throws Exception {
    // simulate a sent letter: create a disabled account with a known code
    String hash = encoder.encode("pending1");
    userRepo.create("pending", "pending@mail.com", hash, "USER", false, "code-xyz");

    mvc.perform(formLogin("/login").user("pending").password("pending1"))
            .andExpect(unauthenticated());

    mvc.perform(get("/confirm").param("code", "code-xyz").header(HttpHeaders.ACCEPT_LANGUAGE, UK))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Акаунт підтверджено")));
    assertFalse(userService.confirm("code-xyz"), "code works only once");

    mvc.perform(formLogin("/login").user("pending").password("pending1"))
            .andExpect(authenticated().withUsername("pending"));
  }
}