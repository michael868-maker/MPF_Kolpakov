package sumdu.edu.ua.web.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;

import java.io.IOException;

/**
 * JSON API:
 *   GET    /api/books?q=&page=&size=&sort=          - 200, page of books
 *   POST   /api/books                               - 201, create book {title, author, pubYear}
 *   GET    /api/books/{id}                          - 200 / 404
 *   GET    /api/books/{id}/comments?author=&since=&page=&size=
 *   POST   /api/books/{id}/comments                 - 201, {author, text}
 *   DELETE /api/books/{id}/comments/{commentId}     - 204 / 404 / 409 (older than 24h)
 */
public class BooksApiServlet extends HttpServlet {

  private static final Logger log = LoggerFactory.getLogger(BooksApiServlet.class);
  private static final String JSON = "application/json;charset=UTF-8";

  private final BookService bookService;
  private final CommentService commentService;
  private final ObjectMapper om;

  /**
   * Constructor injection. ObjectMapper is the bean auto-configured by Spring Boot
   * (JavaTimeModule registered, dates written as ISO strings).
   */
  public BooksApiServlet(BookService bookService, CommentService commentService, ObjectMapper om) {
    this.bookService = bookService;
    this.commentService = commentService;
    this.om = om;
  }

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String[] parts = Params.segments(req.getPathInfo());

    if (parts.length == 0) {
      String sort = req.getParameter("sort");
      if (sort == null || sort.isBlank()) {
        sort = BookService.DEFAULT_SORT;
      }
      writeJson(resp, HttpServletResponse.SC_OK, bookService.search(
          req.getParameter("q"),
          Params.intParam(req, "page", 0),
          Params.intParam(req, "size", 10),
          sort));
    } else if (parts.length == 1) {
      writeJson(resp, HttpServletResponse.SC_OK, bookService.getById(Params.id(parts[0], "book id")));
    } else if (parts.length == 2 && parts[1].equals("comments")) {
      writeJson(resp, HttpServletResponse.SC_OK, commentService.list(
          Params.id(parts[0], "book id"),
          req.getParameter("author"),
          Params.instantParam(req, "since"),
          Params.intParam(req, "page", 0),
          Params.intParam(req, "size", 20)));
    } else {
      throw new NotFoundException("Route not found: GET " + req.getRequestURI());
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String[] parts = Params.segments(req.getPathInfo());

    if (parts.length == 0) {
      BookRequest body = readJson(req, BookRequest.class);
      Book book = bookService.add(body.title, body.author, body.pubYear);
      log.info("Book created: id={}, title='{}'", book.getId(), book.getTitle());
      writeJson(resp, HttpServletResponse.SC_CREATED, book);
    } else if (parts.length == 2 && parts[1].equals("comments")) {
      long bookId = Params.id(parts[0], "book id");
      CommentRequest body = readJson(req, CommentRequest.class);
      Comment c = commentService.add(bookId, body.author, body.text);
      log.info("Comment created: id={}, bookId={}, author='{}', length={}",
          c.getId(), c.getBookId(), c.getAuthor(), c.getText().length());
      writeJson(resp, HttpServletResponse.SC_CREATED, c);
    } else {
      throw new NotFoundException("Route not found: POST " + req.getRequestURI());
    }
  }

  @Override
  protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
    String[] parts = Params.segments(req.getPathInfo());

    if (parts.length == 3 && parts[1].equals("comments")) {
      long bookId = Params.id(parts[0], "book id");
      long commentId = Params.id(parts[2], "comment id");
      Comment c = commentService.delete(bookId, commentId);
      log.info("Comment deleted: id={}, bookId={}, author='{}'", c.getId(), c.getBookId(), c.getAuthor());
      resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } else {
      throw new NotFoundException("Route not found: DELETE " + req.getRequestURI());
    }
  }

  private <T> T readJson(HttpServletRequest req, Class<T> type) throws IOException {
    try {
      T body = om.readValue(req.getInputStream(), type);
      if (body == null) {
        throw new ValidationException("Request body is empty");
      }
      return body;
    } catch (JsonProcessingException e) {
      throw new ValidationException("Invalid JSON body");
    }
  }

  private void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
    resp.setStatus(status);
    resp.setContentType(JSON);
    om.writeValue(resp.getWriter(), body);
  }
}
