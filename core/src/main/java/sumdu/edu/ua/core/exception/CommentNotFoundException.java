package sumdu.edu.ua.core.exception;

/**
 * The comment does not exist or belongs to another book. Web layer: 404 Not Found.
 */
public class CommentNotFoundException extends NotFoundException {
  public CommentNotFoundException(long bookId, long commentId) {
    super("Коментар id=" + commentId + " для книги id=" + bookId + " не знайдено");
  }
}
