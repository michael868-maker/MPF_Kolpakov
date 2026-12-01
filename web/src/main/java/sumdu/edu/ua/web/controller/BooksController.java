package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.BookDetailsResponse;
import sumdu.edu.ua.web.dto.BookRequest;

import java.net.URI;

/**
 * Books (replaces BooksServlet + BooksApiServlet).
 * @RestController = @Controller + @ResponseBody: return values are written as JSON by Jackson.
 */
@RestController
@RequestMapping("/books")
public class BooksController {

  private static final Logger log = LoggerFactory.getLogger(BooksController.class);

  private final BookService bookService;
  private final CommentService commentService;
  private final AppProperties props;

  // constructor injection: Spring passes beans from the context
  public BooksController(BookService bookService, CommentService commentService, AppProperties props) {
    this.bookService = bookService;
    this.commentService = commentService;
    this.props = props;
  }

  /**
   * GET /books?q=&page=&size=&sort= - page of books (JSON).
   */
  @GetMapping
  public Page<Book> getBooks(@RequestParam(required = false) String q,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(required = false) Integer size,
                             @RequestParam(defaultValue = BookService.DEFAULT_SORT) String sort) {
    int pageSize = props.defaultPageSize();
    if (size != null) {
      pageSize = size;
    }
    return bookService.search(q, page, pageSize, sort);
  }

  /**
   * GET /books/{id} - one book with its comments.
   */
  @GetMapping("/{id}")
  public BookDetailsResponse getBook(@PathVariable long id) {
    Book book = bookService.getById(id);
    Page<Comment> comments = commentService.list(id, null, null, 0, 50);
    return new BookDetailsResponse(book, comments);
  }

  /**
   * POST /books - create, 201 Created + Location header.
   */
  @PostMapping
  public ResponseEntity<Book> addBook(@RequestBody BookRequest request) {
    Book saved = bookService.add(request.title(), request.author(), request.pubYear());
    log.info("Book created: id={}, title='{}'", saved.getId(), saved.getTitle());
    return ResponseEntity.created(URI.create("/books/" + saved.getId())).body(saved);
  }

  /**
   * PUT /books/{id} - update, 200 OK.
   */
  @PutMapping("/{id}")
  public Book updateBook(@PathVariable long id, @RequestBody BookRequest request) {
    Book updated = bookService.update(id, request.title(), request.author(), request.pubYear());
    log.info("Book updated: id={}, title='{}'", updated.getId(), updated.getTitle());
    return updated;
  }

  /**
   * DELETE /books/{id} - delete with its comments, 204 No Content.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteBook(@PathVariable long id) {
    bookService.delete(id);
    log.info("Book deleted: id={}", id);
    return ResponseEntity.noContent().build();
  }
}
