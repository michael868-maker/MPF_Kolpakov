package sumdu.edu.ua.web.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;
import java.time.Instant;

/**
 * JSON answers of the API security chain (Postman, curl): 401 for guests, 403 for users without the role.
 */
public final class ApiSecurityErrors {

  private static final Logger log = LoggerFactory.getLogger(ApiSecurityErrors.class);

  private ApiSecurityErrors() {
  }

  public static void unauthorized(HttpServletRequest req, HttpServletResponse resp, AuthenticationException e)
      throws IOException {
    log.warn("API {} {} -> 401: {}", req.getMethod(), req.getRequestURI(), e.getMessage());
    resp.setHeader("WWW-Authenticate", "Basic realm=\"BookApp API\"");
    write(resp, 401, "Unauthorized", "Authentication required (HTTP Basic)", req.getRequestURI());
  }

  public static void forbidden(HttpServletRequest req, HttpServletResponse resp, AccessDeniedException e)
      throws IOException {
    log.warn("API {} {} -> 403 for '{}'", req.getMethod(), req.getRequestURI(),
        req.getUserPrincipal() == null ? "?" : req.getUserPrincipal().getName());
    write(resp, 403, "Forbidden", "ADMIN role required", req.getRequestURI());
  }

  private static void write(HttpServletResponse resp, int status, String error, String message, String path)
      throws IOException {
    resp.setStatus(status);
    resp.setContentType("application/json;charset=UTF-8");
    resp.getWriter().write("{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
        + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\",\"path\":\"" + path + "\"}");
  }
}
