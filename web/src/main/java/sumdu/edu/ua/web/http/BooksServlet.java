package sumdu.edu.ua.web.http;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;

import java.io.IOException;

/**
 * HTML pages:
 *   GET  /books?q=&page=&size=&sort=            - catalog with search and pagination
 *   GET  /books/{id}                            - book page with comments
 *   POST /books/{id}/comments                   - add comment (form), redirect back
 *   POST /books/{id}/comments/{cid}/delete      - delete comment (form), redirect back
 * Errors are thrown as exceptions and turned into JSON by ErrorFilter.
 */
public class BooksServlet extends HttpServlet {

  private static final Logger log = LoggerFactory.getLogger(BooksServlet.class);

  private final BookService bookService;
  private final CommentService commentService;
  private final AppProperties props;

  /**
   * Constructor injection: the servlet is created in ServletConfig with beans from the container.
   */
  public BooksServlet(BookService bookService, CommentService commentService, AppProperties props) {
    this.bookService = bookService;
    this.commentService = commentService;
    this.props = props;
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String[] parts = Params.segments(req.getPathInfo());

    if (parts.length == 0) {
      showCatalog(req, resp);
    } else if (parts.length == 1) {
      showBook(Params.id(parts[0], "book id"), req, resp);
    } else {
      throw new NotFoundException("Page not found: " + req.getRequestURI());
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String[] parts = Params.segments(req.getPathInfo());

    if (parts.length == 2 && parts[1].equals("comments")) {
      long bookId = Params.id(parts[0], "book id");
      Comment c = commentService.add(bookId, req.getParameter("author"), req.getParameter("text"));
      log.info("Comment created: id={}, bookId={}, author='{}', length={}",
          c.getId(), c.getBookId(), c.getAuthor(), c.getText().length());
      resp.sendRedirect(req.getContextPath() + "/books/" + bookId);
    } else if (parts.length == 4 && parts[1].equals("comments") && parts[3].equals("delete")) {
      long bookId = Params.id(parts[0], "book id");
      long commentId = Params.id(parts[2], "comment id");
      Comment c = commentService.delete(bookId, commentId);
      log.info("Comment deleted: id={}, bookId={}, author='{}'", c.getId(), c.getBookId(), c.getAuthor());
      resp.sendRedirect(req.getContextPath() + "/books/" + bookId);
    } else {
      throw new NotFoundException("Route not found: POST " + req.getRequestURI());
    }
  }

  private void showCatalog(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String q = req.getParameter("q");
    String sort = req.getParameter("sort");
    if (sort == null || sort.isBlank()) {
      sort = BookService.DEFAULT_SORT;
    }
    int page = Params.intParam(req, "page", 0);
    int size = Params.intParam(req, "size", props.defaultPageSize());

    Page<Book> result = bookService.search(q, page, size, sort);

    req.setAttribute("result", result);
    req.setAttribute("q", q);
    req.setAttribute("sort", sort);
    req.setAttribute("welcome", props.welcomeMessage());
    req.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(req, resp);
  }

  private void showBook(long id, HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    Book book = bookService.getById(id);
    Page<Comment> comments = commentService.list(id, null, null, 0, 50);

    req.setAttribute("book", book);
    req.setAttribute("comments", comments);
    req.getRequestDispatcher("/WEB-INF/views/book.jsp").forward(req, resp);
  }
}
