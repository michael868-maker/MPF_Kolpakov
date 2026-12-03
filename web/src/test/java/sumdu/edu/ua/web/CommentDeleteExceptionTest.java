package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test of the web layer: exceptions of the (mocked) core CommentService
 * must be turned into HTTP answers by GlobalApiExceptionHandler.
 * addFilters = false: Spring Security filters are off, the test checks only MVC + exception handling.
 */
@SpringBootTest(classes = AppInit.class, properties = {
    "spring.datasource.url=jdbc:h2:mem:lab10mock;DB_CLOSE_DELAY=-1",
    "spring.mail.username=",
    "app.mail.admin="
})
@AutoConfigureMockMvc(addFilters = false)
class CommentDeleteExceptionTest {

  private static final String TOO_OLD = "Коментар створено більше ніж 24 години тому і не може бути видалений";

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private CommentService commentService;

  @Test
  void tooOldCommentGives400WithJsonError() throws Exception {
    doThrow(new CommentTooOldException(TOO_OLD))
        .when(commentService).delete(eq(1L), eq(2L), any(Instant.class));

    mockMvc.perform(post("/comments/delete")
            .param("bookId", "1")
            .param("commentId", "2")
            .param("createdAt", "2024-01-01T00:00:00Z"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value(TOO_OLD));
  }

  @Test
  void invalidIdsGive400() throws Exception {
    doThrow(new InvalidCommentDeleteException(CommentService.MSG_INVALID_IDS))
        .when(commentService).delete(eq(-1L), eq(0L), any(Instant.class));

    mockMvc.perform(post("/comments/delete")
            .param("bookId", "-1")
            .param("commentId", "0")
            .param("createdAt", "2026-01-01T00:00:00Z"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Некоректний ідентифікатор книги або коментаря"));
  }

  @Test
  void missingCreatedAtIsPassedAsNullAndGives400() throws Exception {
    doThrow(new InvalidCommentDeleteException(CommentService.MSG_NO_CREATED_AT))
        .when(commentService).delete(eq(1L), eq(2L), isNull());

    mockMvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "2"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Не вказано дату створення коментаря"));
  }

  @Test
  void unknownBookGives404() throws Exception {
    doThrow(new BookNotFoundException(999))
        .when(commentService).delete(eq(999L), eq(1L), any(Instant.class));

    mockMvc.perform(post("/comments/delete")
            .param("bookId", "999")
            .param("commentId", "1")
            .param("createdAt", "2026-01-01T00:00:00Z"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Книгу з id=999 не знайдено"));
  }

  @Test
  void badDateFormatGives400BeforeTheServiceIsCalled() throws Exception {
    mockMvc.perform(post("/comments/delete")
            .param("bookId", "1")
            .param("commentId", "2")
            .param("createdAt", "yesterday"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Некоректне значення параметра 'createdAt': yesterday"));

    verifyNoInteractions(commentService);
  }

  @Test
  void validRequestCallsServiceAndRedirectsToBook() throws Exception {
    mockMvc.perform(post("/comments/delete")
            .param("bookId", "1")
            .param("commentId", "2")
            .param("createdAt", "2026-12-03T10:00:00Z"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/books/1"));

    verify(commentService).delete(1L, 2L, Instant.parse("2026-12-03T10:00:00Z"));
  }

  @Test
  void apiEndpointAnswersWithJson() throws Exception {
    mockMvc.perform(post("/api/comments/delete")
            .param("bookId", "3")
            .param("commentId", "4")
            .param("createdAt", "2026-12-03T10:00:00Z"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Коментар видалено"))
        .andExpect(jsonPath("$.commentId").value(4));
  }
}
