package sumdu.edu.ua.web.controller;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.web.dto.BookRequest;
import sumdu.edu.ua.web.dto.PageResponse;

import java.util.function.Function;

/**
 * Book catalog routes:
 *   GET  /api/books?q=&page=&size=&sort=  - 200, page of books
 *   GET  /api/books/{id}                  - 200 / 404
 *   POST /api/books                       - 201, {"title","author","pubYear"}
 */
public class BooksController {

  private static final Logger log = LoggerFactory.getLogger(BooksController.class);

  private final BookService bookService;

  public BooksController(BookService bookService) {
    this.bookService = bookService;
  }

  public void registerRoutes(Javalin app) {
    app.get("/api/books", this::getBooks);
    app.get("/api/books/{id}", this::getBook);
    app.post("/api/books", this::addBook);
  }

  private void getBooks(Context ctx) {
    String sort = ctx.queryParam("sort");
    if (sort == null || sort.isBlank()) {
      sort = BookService.DEFAULT_SORT;
    }
    var page = bookService.search(
        ctx.queryParam("q"),
        Params.queryInt(ctx, "page", 0),
        Params.queryInt(ctx, "size", 10),
        sort);
    ctx.json(PageResponse.from(page, Function.identity()));
  }

  private void getBook(Context ctx) {
    long id = Params.pathLong(ctx, "id");
    ctx.json(bookService.getById(id));
  }

  private void addBook(Context ctx) {
    BookRequest body = Params.body(ctx, BookRequest.class);
    Book book = bookService.add(body.title(), body.author(), body.pubYear());
    log.info("Book created: id={}, title='{}'", book.getId(), book.getTitle());
    ctx.status(201).json(book);
  }
}
