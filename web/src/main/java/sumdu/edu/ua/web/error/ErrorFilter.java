package sumdu.edu.ua.web.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns exceptions into a unified JSON error (instead of a stack trace page)
 * and logs: WARN for 4xx, ERROR for 5xx.
 *
 * {"timestamp":"...","status":409,"error":"Conflict","message":"...","path":"/api/books/1/comments/1"}
 */
public class ErrorFilter implements Filter {

  private static final Logger log = LoggerFactory.getLogger(ErrorFilter.class);

  private final ObjectMapper om;

  public ErrorFilter(ObjectMapper om) {
    this.om = om;
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp = (HttpServletResponse) response;

    // read form fields as UTF-8 everywhere (must be set before the first getParameter())
    if (req.getCharacterEncoding() == null) {
      req.setCharacterEncoding("UTF-8");
    }

    try {
      chain.doFilter(req, resp);
      logStatus(req, resp.getStatus(), null);
    } catch (Exception e) {
      Throwable cause = unwrap(e);
      int status = statusFor(cause);
      String message;
      if (status >= 500) {
        message = "Internal server error";
      } else {
        message = cause.getMessage();
      }
      logStatus(req, status, cause);
      writeError(req, resp, status, message);
    }
  }

  private int statusFor(Throwable t) {
    if (t instanceof ValidationException) {
      return HttpServletResponse.SC_BAD_REQUEST;
    } else if (t instanceof NotFoundException) {
      return HttpServletResponse.SC_NOT_FOUND;
    } else if (t instanceof BusinessRuleException) {
      return HttpServletResponse.SC_CONFLICT;
    } else {
      return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    }
  }

  private void logStatus(HttpServletRequest req, int status, Throwable cause) {
    String target = req.getMethod() + " " + req.getRequestURI();
    if (status >= 500) {
      log.error("{} -> {}", target, status, cause);
    } else if (status >= 400) {
      String reason = "";
      if (cause != null) {
        reason = ": " + cause.getMessage();
      }
      log.warn("{} -> {}{}", target, status, reason);
    }
  }

  private void writeError(HttpServletRequest req, HttpServletResponse resp, int status, String message)
      throws IOException {
    if (resp.isCommitted()) {
      return;
    }
    resp.reset();
    resp.setStatus(status);
    resp.setContentType("application/json;charset=UTF-8");

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", Instant.now().toString());
    body.put("status", status);
    body.put("error", reasonPhrase(status));
    body.put("message", message);
    body.put("path", req.getRequestURI());
    om.writeValue(resp.getWriter(), body);
  }

  private String reasonPhrase(int status) {
    if (status == 400) {
      return "Bad Request";
    } else if (status == 404) {
      return "Not Found";
    } else if (status == 409) {
      return "Conflict";
    } else {
      return "Internal Server Error";
    }
  }

  /**
   * ServletException (e.g. from JSP forward) wraps the real cause.
   */
  private Throwable unwrap(Throwable t) {
    Throwable current = t;
    while (current instanceof ServletException && current.getCause() != null) {
      current = current.getCause();
    }
    return current;
  }
}
