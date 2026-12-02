package sumdu.edu.ua.web.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.service.BookService;

/**
 * Write operations on books, allowed only to ADMIN.
 * Second line of defence: even if a URL rule is missed, @PreAuthorize refuses the call (AccessDeniedException).
 */
@Service
@PreAuthorize("hasRole('ADMIN')")
public class BookAdminService {

  private final BookService bookService;

  public BookAdminService(BookService bookService) {
    this.bookService = bookService;
  }

  public Book add(String title, String author, Integer pubYear) {
    return bookService.add(title, author, pubYear);
  }

  public Book update(long id, String title, String author, Integer pubYear) {
    return bookService.update(id, title, author, pubYear);
  }

  public void delete(long id) {
    bookService.delete(id);
  }
}
