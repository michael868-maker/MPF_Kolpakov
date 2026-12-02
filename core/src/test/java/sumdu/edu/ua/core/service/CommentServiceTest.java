package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the "delete only within 24 hours" rule with in-memory fakes.
 */
class CommentServiceTest {

  private static final Instant NOW = Instant.parse("2026-11-28T12:00:00Z");

  private FakeComments comments;
  private CommentService service;

  @BeforeEach
  void setUp() {
    comments = new FakeComments();
    FakeBooks books = new FakeBooks();
    books.save(new Book(1, "Кобзар", "Тарас Шевченко", 1840));
    books.save(new Book(2, "Лісова пісня", "Леся Українка", 1911));
    service = new CommentService(comments, books, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  @Test
  void deletesFreshComment() {
    comments.save(new Comment(10, 1, "Ivan", "Hello", NOW.minus(Duration.ofHours(23))));

    Comment deleted = service.delete(1, 10);

    assertEquals(10, deleted.getId(), "Deleted comment should be returned");
    assertNull(comments.findById(10), "Comment should be removed from storage");
  }

  @Test
  void deletesCommentExactlyAt24Hours() {
    comments.save(new Comment(11, 1, "Ivan", "Hello", NOW.minus(Duration.ofHours(24))));

    service.delete(1, 11);

    assertNull(comments.findById(11), "24h old comment is still deletable");
  }

  @Test
  void refusesToDeleteCommentOlderThan24Hours() {
    comments.save(new Comment(12, 1, "Ivan", "Old", NOW.minus(Duration.ofHours(24)).minusSeconds(1)));

    assertThrows(BusinessRuleException.class, () -> service.delete(1, 12),
        "Comment older than 24h must not be deleted");
  }

  @Test
  void deleteOfCommentFromAnotherBookIsNotFound() {
    comments.save(new Comment(13, 2, "Ivan", "Hello", NOW));

    assertThrows(NotFoundException.class, () -> service.delete(1, 13),
        "Comment belongs to another book");
  }

  @Test
  void addValidatesAuthorAndText() {
    assertThrows(ValidationException.class, () -> service.add(1, "  ", "text"),
        "Blank author must be rejected");
    assertThrows(ValidationException.class, () -> service.add(1, "a".repeat(65), "text"),
        "Author longer than 64 must be rejected");
    assertThrows(ValidationException.class, () -> service.add(1, "Ivan", "t".repeat(1001)),
        "Text longer than 1000 must be rejected");
  }

  @Test
  void rejectsNonPositiveIds() {
    assertThrows(ValidationException.class, () -> service.delete(0, 10), "book id must be positive");
    assertThrows(ValidationException.class, () -> service.delete(1, -5), "comment id must be positive");
    assertThrows(ValidationException.class, () -> service.add(-1, "Ivan", "text"), "book id must be positive");
  }

  @Test
  void findsCommentsOfUser() {
    comments.save(new Comment(20, 1, "student", "Mine", NOW, 7L));
    comments.save(new Comment(21, 2, "reader", "Not mine", NOW, 8L));

    List<Comment> result = service.getCommentsByUser(7);

    assertEquals(1, result.size(), "Only comments of user 7");
    assertEquals("Mine", result.get(0).getText(), "Comment text");
    assertThrows(ValidationException.class, () -> service.getCommentsByUser(0), "user id must be positive");
  }

  @Test
  void addToMissingBookIsNotFound() {
    assertThrows(NotFoundException.class, () -> service.add(99, "Ivan", "text"),
        "Book 99 does not exist");
  }

  /** In-memory comment storage. */
  static class FakeComments implements CommentRepositoryPort {
    private final Map<Long, Comment> data = new HashMap<>();
    private long nextId = 100;

    void save(Comment c) {
      data.put(c.getId(), c);
    }

    @Override
    public Comment add(long bookId, String author, String text) {
      Comment c = new Comment(nextId++, bookId, author, text, NOW);
      save(c);
      return c;
    }

    @Override
    public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
      List<Comment> items = new ArrayList<>();
      for (Comment c : data.values()) {
        if (c.getBookId() == bookId) {
          items.add(c);
        }
      }
      return new Page<>(items, request, items.size());
    }

    @Override
    public Comment findById(long commentId) {
      return data.get(commentId);
    }

    @Override
    public boolean delete(long bookId, long commentId) {
      return data.remove(commentId) != null;
    }

    @Override
    public List<Comment> findByUserId(long userId) {
      List<Comment> result = new ArrayList<>();
      for (Comment c : data.values()) {
        if (c.getUserId() != null && c.getUserId() == userId) {
          result.add(c);
        }
      }
      return result;
    }
  }

  /** In-memory book storage. */
  static class FakeBooks implements CatalogRepositoryPort {
    private final Map<Long, Book> data = new HashMap<>();

    void save(Book b) {
      data.put(b.getId(), b);
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
      return new Page<>(new ArrayList<>(data.values()), request, data.size());
    }

    @Override
    public Book findById(long id) {
      return data.get(id);
    }

    @Override
    public Book add(String title, String author, int pubYear) {
      Book b = new Book(data.size() + 1, title, author, pubYear);
      save(b);
      return b;
    }

    @Override
    public Book update(long id, String title, String author, int pubYear) {
      if (!data.containsKey(id)) {
        return null;
      }
      Book b = new Book(id, title, author, pubYear);
      save(b);
      return b;
    }

    @Override
    public boolean delete(long id) {
      return data.remove(id) != null;
    }
  }
}
