package sumdu.edu.ua.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.web.form.BookForm;
import sumdu.edu.ua.web.service.BookAdminService;

import java.net.URI;

/**
 * REST API protected by the API security chain: HTTP Basic, ADMIN only, 401 for guests, 403 for USER.
 */
@RestController
@RequestMapping("/api/books")
public class BooksApiController {

  private final BookService bookService;
  private final BookAdminService bookAdminService;

  public BooksApiController(BookService bookService, BookAdminService bookAdminService) {
    this.bookService = bookService;
    this.bookAdminService = bookAdminService;
  }

  @GetMapping
  public Page<Book> list(@RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(defaultValue = BookService.DEFAULT_SORT) String sort) {
    return bookService.search(q, page, size, sort);
  }

  @GetMapping("/{id}")
  public Book get(@PathVariable long id) {
    return bookService.getById(id);
  }

  @PostMapping
  public ResponseEntity<Book> create(@RequestBody BookForm body) {
    Book saved = bookAdminService.add(body.getTitle(), body.getAuthor(), body.getPubYear());
    return ResponseEntity.created(URI.create("/api/books/" + saved.getId())).body(saved);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable long id) {
    bookAdminService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
