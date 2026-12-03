package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.InvalidCommentTextException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests of CommentService: JUnit 5 + Mockito, no database and no Spring.
 * The repository port is a mock, so only the service logic is tested.
 */
class CommentServiceTest {

  private static final Instant NOW = Instant.parse("2026-12-03T12:00:00Z");

  private CommentRepositoryPort repo;
  private CatalogRepositoryPort books;
  private CommentService service;

  @BeforeEach
  void setUp() {
    repo = mock(CommentRepositoryPort.class);
    books = mock(CatalogRepositoryPort.class);
    service = new CommentService(repo, books, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  @Nested
  @DisplayName("delete(bookId, commentId, createdAt)")
  class Delete {

    @Test
    void delete_withNegativeIds_throwsInvalidCommentDeleteException() {
      CommentService lab = new CommentService(repo);   // constructor from the lab example

      InvalidCommentDeleteException e = assertThrows(InvalidCommentDeleteException.class,
          () -> lab.delete(-1, 0, Instant.now()));

      assertEquals(CommentService.MSG_INVALID_IDS, e.getMessage());
      verifyNoInteractions(repo);
    }

    @ParameterizedTest(name = "bookId={0}, commentId={1}")
    @CsvSource({"0, 1", "1, 0", "-5, 2", "3, -7"})
    void delete_withNonPositiveId_throwsAndDoesNotCallRepository(long bookId, long commentId) {
      assertThrows(InvalidCommentDeleteException.class,
          () -> service.delete(bookId, commentId, NOW.minusSeconds(60)));
      verifyNoInteractions(repo);
    }

    @Test
    void delete_withoutCreatedAt_throwsInvalidCommentDeleteException() {
      InvalidCommentDeleteException e = assertThrows(InvalidCommentDeleteException.class,
          () -> service.delete(1, 1, null));

      assertEquals(CommentService.MSG_NO_CREATED_AT, e.getMessage());
      verifyNoInteractions(repo);
    }

    @Test
    void delete_withCreatedAtInFuture_throwsInvalidCommentDeleteException() {
      assertThrows(InvalidCommentDeleteException.class,
          () -> service.delete(1, 1, NOW.plus(Duration.ofHours(1))));
      verifyNoInteractions(repo);
    }

    @Test
    void delete_tooOldComment_throwsCommentTooOldException() {
      Instant twoDaysAgo = NOW.minusSeconds(48 * 3600);

      CommentTooOldException e = assertThrows(CommentTooOldException.class,
          () -> service.delete(1, 1, twoDaysAgo));

      assertEquals("Коментар створено більше ніж 24 години тому і не може бути видалений", e.getMessage());
      verifyNoInteractions(repo);
    }

    @Test
    void delete_oneSecondAfter24Hours_isTooOld() {
      assertThrows(CommentTooOldException.class,
          () -> service.delete(1, 1, NOW.minus(Duration.ofHours(24)).minusSeconds(1)));
      verifyNoInteractions(repo);
    }

    @Test
    void delete_exactly24HoursOld_isStillAllowed() {
      when(repo.delete(1, 1)).thenReturn(true);

      service.delete(1, 1, NOW.minus(Duration.ofHours(24)));

      verify(repo).delete(1, 1);
    }

    @Test
    void delete_validData_callsRepositoryDelete() {
      when(repo.delete(10, 20)).thenReturn(true);
      Instant oneHourAgo = NOW.minusSeconds(3600);

      service.delete(10, 20, oneHourAgo);

      verify(repo).delete(10, 20);
    }

    @Test
    void delete_missingComment_throwsCommentNotFoundException() {
      when(repo.delete(1, 99)).thenReturn(false);   // nothing deleted: no such comment in this book

      assertThrows(CommentNotFoundException.class, () -> service.delete(1, 99, NOW.minusSeconds(60)));
      verify(repo).delete(1, 99);
    }
  }

  @Nested
  @DisplayName("add(bookId, author, text) - +20%: text rules")
  class Add {

    @BeforeEach
    void bookExists() {
      when(books.findById(1)).thenReturn(new Book(1, "Кобзар", "Тарас Шевченко", 1840));
    }

    @Test
    void add_validText_savesTrimmedComment() {
      Comment saved = new Comment(7, 1, "student", "Чудова книга", NOW);
      when(repo.add(1, "student", "Чудова книга")).thenReturn(saved);

      Comment result = service.add(1, " student ", "  Чудова книга  ");

      assertEquals(7, result.getId());
      verify(repo).add(1, "student", "Чудова книга");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Купуйте рекламу тут: СПАМ", "best casino ever", "Казино за рогом"})
    void add_withForbiddenWord_throwsInvalidCommentTextException(String text) {
      InvalidCommentTextException e = assertThrows(InvalidCommentTextException.class,
          () -> service.add(1, "student", text));

      assertTrue(e.getMessage().startsWith("Коментар містить заборонене слово"));
      verify(repo, never()).add(anyLong(), anyString(), anyString());
    }

    @Test
    void add_wordInsideAnotherWord_isAllowed() {
      // "spamming" is not the forbidden word "spam" (whole words only)
      when(repo.add(anyLong(), anyString(), anyString())).thenReturn(new Comment(8, 1, "a", "t", NOW));

      service.add(1, "student", "No spamming here");

      verify(repo).add(1, "student", "No spamming here");
    }

    @Test
    void add_tooLongText_throwsInvalidCommentTextException() {
      String longText = "a".repeat(CommentService.TEXT_MAX + 1);

      assertThrows(InvalidCommentTextException.class, () -> service.add(1, "student", longText));
      verify(repo, never()).add(anyLong(), anyString(), anyString());
    }

    @Test
    void add_blankText_throwsInvalidCommentTextException() {
      assertThrows(InvalidCommentTextException.class, () -> service.add(1, "student", "   "));
      verify(repo, never()).add(anyLong(), anyString(), anyString());
    }

    @Test
    void add_blankAuthor_throwsValidationException() {
      assertThrows(ValidationException.class, () -> service.add(1, " ", "text"));
      verify(repo, never()).add(anyLong(), anyString(), anyString());
    }

    @Test
    void add_toMissingBook_throwsBookNotFoundException() {
      when(books.findById(42)).thenReturn(null);

      assertThrows(BookNotFoundException.class, () -> service.add(42, "student", "text"));
      verifyNoInteractions(repo);
    }
  }

  @Test
  void getCommentsByUser_delegatesToRepository() {
    Comment c = new Comment(1, 2, "student", "Класика", NOW, 2L);
    when(repo.findByUserId(2)).thenReturn(List.of(c));

    assertEquals(List.of(c), service.getCommentsByUser(2));
    assertThrows(ValidationException.class, () -> service.getCommentsByUser(0));
  }
}
