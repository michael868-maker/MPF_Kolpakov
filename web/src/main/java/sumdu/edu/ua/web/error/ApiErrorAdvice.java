package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.web.controller.BooksApiController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON errors for the REST API (pages get HTML error pages from ErrorPageAdvice).
 */
@RestControllerAdvice(assignableTypes = BooksApiController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiErrorAdvice {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String, Object>> notFound(NotFoundException e, HttpServletRequest req) {
    return body(HttpStatus.NOT_FOUND, e.getMessage(), req);
  }

  @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class,
      HttpMessageNotReadableException.class})
  public ResponseEntity<Map<String, Object>> badRequest(Exception e, HttpServletRequest req) {
    return body(HttpStatus.BAD_REQUEST, e.getMessage(), req);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Map<String, Object>> forbidden(AccessDeniedException e, HttpServletRequest req) {
    return body(HttpStatus.FORBIDDEN, "ADMIN role required", req);
  }

  private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message, HttpServletRequest req) {
    Map<String, Object> b = new LinkedHashMap<>();
    b.put("timestamp", Instant.now().toString());
    b.put("status", status.value());
    b.put("error", status.getReasonPhrase());
    b.put("message", message);
    b.put("path", req.getRequestURI());
    return ResponseEntity.status(status).body(b);
  }
}
