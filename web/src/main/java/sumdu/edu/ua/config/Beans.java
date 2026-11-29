package sumdu.edu.ua.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.persistence.jdbc.DbInit;
import sumdu.edu.ua.persistence.jdbc.JdbcBookRepository;
import sumdu.edu.ua.persistence.jdbc.JdbcCommentRepository;

/**
 * Composition root: the only place that knows concrete persistence classes.
 * Servlets in sumdu.edu.ua.web.* receive only core services from here.
 */
public final class Beans {

  private static BookService bookService;
  private static CommentService commentService;
  private static ObjectMapper objectMapper;

  private Beans() {
  }

  public static synchronized void init() {
    DbInit.init();

    CatalogRepositoryPort bookRepo = new JdbcBookRepository();
    CommentRepositoryPort commentRepo = new JdbcCommentRepository();

    bookService = new BookService(bookRepo);
    commentService = new CommentService(commentRepo, bookRepo);

    objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
  }

  public static BookService bookService() {
    return bookService;
  }

  public static CommentService commentService() {
    return commentService;
  }

  public static ObjectMapper objectMapper() {
    return objectMapper;
  }
}
