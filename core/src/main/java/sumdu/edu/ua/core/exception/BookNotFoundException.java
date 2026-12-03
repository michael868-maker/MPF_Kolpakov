package sumdu.edu.ua.core.exception;

/**
 * The book does not exist. Web layer: 404 Not Found.
 */
public class BookNotFoundException extends NotFoundException {
  public BookNotFoundException(long bookId) {
    super("Книгу з id=" + bookId + " не знайдено");
  }
}
