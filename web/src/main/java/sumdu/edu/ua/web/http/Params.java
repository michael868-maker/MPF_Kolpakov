package sumdu.edu.ua.web.http;

import jakarta.servlet.http.HttpServletRequest;
import sumdu.edu.ua.core.exception.ValidationException;

import java.time.Instant;
import java.time.format.DateTimeParseException;

/**
 * Helpers for reading request parameters and path segments. Bad input -> 400.
 */
final class Params {

  private Params() {
  }

  static int intParam(HttpServletRequest req, String name, int defaultValue) {
    String raw = req.getParameter(name);
    if (raw == null || raw.isBlank()) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(raw.trim());
    } catch (NumberFormatException e) {
      throw new ValidationException(name + " must be a number");
    }
  }

  static Instant instantParam(HttpServletRequest req, String name) {
    String raw = req.getParameter(name);
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return Instant.parse(raw.trim());
    } catch (DateTimeParseException e) {
      throw new ValidationException(name + " must be an ISO-8601 instant, e.g. 2026-11-28T10:00:00Z");
    }
  }

  static long id(String raw, String name) {
    try {
      return Long.parseLong(raw);
    } catch (NumberFormatException e) {
      throw new ValidationException(name + " must be a number");
    }
  }

  /**
   * "/5/comments" -> ["5", "comments"]; null or "/" -> [].
   */
  static String[] segments(String pathInfo) {
    if (pathInfo == null || pathInfo.equals("/")) {
      return new String[0];
    }
    String path = pathInfo;
    if (path.startsWith("/")) {
      path = path.substring(1);
    }
    if (path.endsWith("/")) {
      path = path.substring(0, path.length() - 1);
    }
    return path.split("/");
  }
}
