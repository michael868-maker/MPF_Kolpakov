package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.time.Year;
import java.util.Set;

/**
 * Business rules for the book catalog: search parameters and book validation.
 */
public class BookService {

  public static final Set<String> SORT_FIELDS = Set.of("id", "title", "author", "pubYear");
  public static final String DEFAULT_SORT = "id,asc";
  public static final int QUERY_MAX = 100;
  public static final int TITLE_MAX = 255;
  public static final int AUTHOR_MAX = 255;

  private final CatalogRepositoryPort repo;

  public BookService(CatalogRepositoryPort repo) {
    this.repo = repo;
  }

  /**
   * sort format: "field" or "field,asc" / "field,desc", field is one of SORT_FIELDS.
   */
  public Page<Book> search(String q, int page, int size, String sort) {
    String query = null;
    if (q != null && !q.isBlank()) {
      query = q.trim();
      if (query.length() > QUERY_MAX) {
        throw new ValidationException("q must be at most " + QUERY_MAX + " characters");
      }
    }
    return repo.search(query, buildRequest(page, size, sort));
  }

  public Book getById(long id) {
    Book book = repo.findById(id);
    if (book == null) {
      throw new NotFoundException("Book " + id + " not found");
    }
    return book;
  }

  public Book add(String title, String author, Integer pubYear) {
    String cleanTitle = requireText(title, "title", TITLE_MAX);
    String cleanAuthor = requireText(author, "author", AUTHOR_MAX);
    int currentYear = Year.now().getValue();
    if (pubYear == null || pubYear < 1 || pubYear > currentYear) {
      throw new ValidationException("pubYear must be between 1 and " + currentYear);
    }
    return repo.add(cleanTitle, cleanAuthor, pubYear);
  }

  private PageRequest buildRequest(int page, int size, String sort) {
    String field = "id";
    boolean ascending = true;
    if (sort != null && !sort.isBlank()) {
      String[] parts = sort.trim().split(",");
      field = parts[0].trim();
      if (parts.length == 2) {
        String direction = parts[1].trim().toLowerCase();
        if (direction.equals("asc")) {
          ascending = true;
        } else if (direction.equals("desc")) {
          ascending = false;
        } else {
          throw new ValidationException("sort direction must be asc or desc");
        }
      } else if (parts.length > 2) {
        throw new ValidationException("sort must look like field,asc or field,desc");
      }
    }
    if (!SORT_FIELDS.contains(field)) {
      throw new ValidationException("sort field must be one of: id, title, author, pubYear");
    }
    return new PageRequest(page, size, field, ascending);
  }

  private String requireText(String value, String name, int max) {
    if (value == null || value.isBlank()) {
      throw new ValidationException(name + " is required");
    }
    String clean = value.trim();
    if (clean.length() > max) {
      throw new ValidationException(name + " must be at most " + max + " characters");
    }
    return clean;
  }
}
