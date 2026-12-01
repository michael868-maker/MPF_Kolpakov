package sumdu.edu.ua.web.error;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handling via app.exception(): no try/catch in routes.
 * Core exceptions -> 400 / 404 / 409 (WARN), anything else -> 500 (ERROR).
 */
public final class ErrorHandlers {

  private static final Logger log = LoggerFactory.getLogger(ErrorHandlers.class);

  private ErrorHandlers() {
  }

  public static void register(Javalin app) {
    app.exception(ValidationException.class, (e, ctx) -> clientError(ctx, 400, e.getMessage()));
    app.exception(NotFoundException.class, (e, ctx) -> clientError(ctx, 404, e.getMessage()));
    app.exception(BusinessRuleException.class, (e, ctx) -> clientError(ctx, 409, e.getMessage()));

    // Javalin's own errors (e.g. NotFoundResponse) in the same JSON format
    app.exception(HttpResponseException.class, (e, ctx) -> clientError(ctx, e.getStatus(), e.getMessage()));

    app.exception(Exception.class, (e, ctx) -> {
      log.error("{} {} -> 500", ctx.method(), ctx.path(), e);
      write(ctx, 500, "Internal server error");
    });
  }

  private static void clientError(Context ctx, int status, String message) {
    log.warn("{} {} -> {}: {}", ctx.method(), ctx.path(), status, message);
    write(ctx, status, message);
  }

  /**
   * {"timestamp":"...","status":404,"error":"Not Found","message":"...","path":"/api/books/99"}
   */
  private static void write(Context ctx, int status, String message) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", Instant.now().toString());
    body.put("status", status);
    body.put("error", reasonPhrase(status));
    body.put("message", message);
    body.put("path", ctx.path());
    ctx.status(status).json(body);
  }

  private static String reasonPhrase(int status) {
    if (status == 400) {
      return "Bad Request";
    } else if (status == 404) {
      return "Not Found";
    } else if (status == 405) {
      return "Method Not Allowed";
    } else if (status == 409) {
      return "Conflict";
    } else if (status >= 500) {
      return "Internal Server Error";
    } else {
      return "Error";
    }
  }
}
