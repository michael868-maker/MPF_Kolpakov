package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Validation of search parameters and books.
 */
class BookServiceTest {

  private final CommentServiceTest.FakeBooks books = new CommentServiceTest.FakeBooks();
  private final BookService service = new BookService(books);

  @Test
  void rejectsUnknownSortField() {
    assertThrows(ValidationException.class, () -> service.search(null, 0, 10, "price,asc"),
        "Only id, title, author, pubYear are allowed");
  }

  @Test
  void rejectsBadPagination() {
    assertThrows(ValidationException.class, () -> service.search(null, -1, 10, null),
        "Negative page must be rejected");
    assertThrows(ValidationException.class, () -> service.search(null, 0, 0, null),
        "Zero size must be rejected");
    assertThrows(ValidationException.class, () -> service.search(null, 0, 101, null),
        "Size above 100 must be rejected");
  }

  @Test
  void acceptsValidSort() {
    assertEquals(0, service.search("java", 0, 5, "pubYear,desc").getTotal(),
        "Empty fake storage returns zero books");
  }

  @Test
  void unknownBookIsNotFound() {
    assertThrows(NotFoundException.class, () -> service.getById(42), "Book 42 does not exist");
  }

  @Test
  void addTrimsAndValidates() {
    Book saved = service.add("  Clean Code ", " Robert C. Martin ", 2008);
    assertEquals("Clean Code", saved.getTitle(), "Title should be trimmed");
    assertThrows(ValidationException.class, () -> service.add("Title", "Author", 3000),
        "Future year must be rejected");
  }

  @Test
  void updateAndDeleteFollowBusinessRules() {
    Book saved = service.add("Title", "Author", 2000);
    Book updated = service.update(saved.getId(), " New title ", "Author", 2001);
    assertEquals("New title", updated.getTitle(), "Title should be trimmed on update");
    assertThrows(NotFoundException.class, () -> service.update(42, "T", "A", 2000), "Book 42 does not exist");
    assertThrows(ValidationException.class, () -> service.update(saved.getId(), "", "A", 2000),
        "Blank title must be rejected");

    service.delete(saved.getId());
    assertThrows(NotFoundException.class, () -> service.getById(saved.getId()), "Deleted book is gone");
    assertThrows(NotFoundException.class, () -> service.delete(saved.getId()), "Second delete is not found");
  }

  @Test
  void rejectsNonPositiveBookId() {
    assertThrows(ValidationException.class, () -> service.getById(0), "id 0 is invalid");
    assertThrows(ValidationException.class, () -> service.delete(-1), "negative id is invalid");
  }
}
