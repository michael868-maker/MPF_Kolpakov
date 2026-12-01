package sumdu.edu.ua.web.controller;

import io.javalin.http.Context;
import sumdu.edu.ua.core.exception.ValidationException;

import java.time.Instant;
import java.time.format.DateTimeParseException;

/**
 * Reading query/path parameters and JSON body from Context. Bad input -> ValidationException (400).
 */
final class Params {

  private Params() {
  }

  static int queryInt(Context ctx, String name, int defaultValue) {
    String raw = ctx.queryParam(name);
    if (raw == null || raw.isBlank()) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(raw.trim());
    } catch (NumberFormatException e) {
      throw new ValidationException(name + " must be a number");
    }
  }

  static Instant queryInstant(Context ctx, String name) {
    String raw = ctx.queryParam(name);
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return Instant.parse(raw.trim());
    } catch (DateTimeParseException e) {
      throw new ValidationException(name + " must be an ISO-8601 instant, e.g. 2026-12-01T10:00:00Z");
    }
  }

  static long pathLong(Context ctx, String name) {
    String raw = ctx.pathParam(name);
    try {
      return Long.parseLong(raw);
    } catch (NumberFormatException e) {
      throw new ValidationException(name + " must be a number");
    }
  }

  static <T> T body(Context ctx, Class<T> type) {
    T value;
    try {
      value = ctx.bodyAsClass(type);
    } catch (Exception e) {
      throw new ValidationException("Invalid JSON body");
    }
    if (value == null) {
      throw new ValidationException("Request body is empty");
    }
    return value;
  }
}
