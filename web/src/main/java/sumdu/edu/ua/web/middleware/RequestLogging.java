package sumdu.edu.ua.web.middleware;

import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Middleware: logs every HTTP request before the route handler and its status after it.
 */
public final class RequestLogging {

  private static final Logger log = LoggerFactory.getLogger(RequestLogging.class);
  private static final String START = "startNanos";

  private RequestLogging() {
  }

  public static void register(Javalin app) {
    app.before(ctx -> {
      ctx.attribute(START, System.nanoTime());
      log.info("{} {}", ctx.method(), ctx.path());
    });

    app.after(ctx -> {
      Long start = ctx.attribute(START);
      long ms = 0;
      if (start != null) {
        ms = (System.nanoTime() - start) / 1_000_000;
      }
      log.info("{} {} -> {} ({} ms)", ctx.method(), ctx.path(), ctx.statusCode(), ms);
    });
  }
}
