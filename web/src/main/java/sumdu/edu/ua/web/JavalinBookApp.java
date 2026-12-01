package sumdu.edu.ua.web;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.config.Beans;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.controller.BooksController;
import sumdu.edu.ua.web.controller.CommentsController;
import sumdu.edu.ua.web.error.ErrorHandlers;
import sumdu.edu.ua.web.middleware.RequestLogging;

/**
 * Entry point: a plain Java application with main(), Javalin starts embedded Jetty itself.
 */
public class JavalinBookApp {

  private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);
  private static final int PORT = 8080;

  public static void main(String[] args) {
    Beans.init();
    Javalin app = create(Beans.bookService(), Beans.commentService());
    app.start(PORT);
    log.info("App started at: http://localhost:{}/", PORT);
  }

  /**
   * Builds the application: static page, middleware, exception handlers and routes.
   */
  public static Javalin create(BookService bookService, CommentService commentService) {
    Javalin app = Javalin.create(config -> {
      // index.html + app.js from src/main/resources/public
      config.staticFiles.add("/public", Location.CLASSPATH);
    });

    RequestLogging.register(app);
    ErrorHandlers.register(app);

    new BooksController(bookService).registerRoutes(app);
    new CommentsController(commentService).registerRoutes(app);

    return app;
  }
}
