package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

/**
 * Contract for book storage. Implemented in the persistence module.
 */
public interface CatalogRepositoryPort {

  /**
   * Searches books by title or author (case-insensitive); query may be null.
   */
  Page<Book> search(String query, PageRequest request);

  /**
   * Returns the book or null when it does not exist.
   */
  Book findById(long id);

  Book add(String title, String author, int pubYear);

  /**
   * Returns the updated book or null when it does not exist.
   */
  Book update(long id, String title, String author, int pubYear);

  /**
   * Returns true when a row was deleted (comments are removed by ON DELETE CASCADE).
   */
  boolean delete(long id);
}
