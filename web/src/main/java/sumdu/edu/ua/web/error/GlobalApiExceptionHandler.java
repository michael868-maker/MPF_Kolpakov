package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.web.controller.BooksApiController;
import sumdu.edu.ua.web.controller.CommentsController;

import java.util.Map;

/**
 * Global REST exception handler: exceptions from core services -> HTTP status + JSON {"error": "..."}.
 * Applies to the JSON controllers (comment deletion, /api/books); HTML pages are handled by ErrorPageAdvice.
 * The most specific handler wins, e.g. CommentTooOldException is handled by handleTooOld,
 * not by the handler of its parent BusinessRuleException.
 */
@RestControllerAdvice(assignableTypes = {CommentsController.class, BooksApiController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalApiExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

  @ExceptionHandler(InvalidCommentDeleteException.class)
  public ResponseEntity<Map<String, String>> handleInvalidDelete(InvalidCommentDeleteException ex) {
    log.info("Invalid comment delete request: {}", ex.getMessage());
    return error(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(CommentTooOldException.class)
  public ResponseEntity<Map<String, String>> handleTooOld(CommentTooOldException ex) {
    log.info("Comment too old to delete: {}", ex.getMessage());
    return error(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(BookNotFoundException.class)
  public ResponseEntity<Map<String, String>> handleBookNotFound(BookNotFoundException ex) {
    log.info("Book not found: {}", ex.getMessage());
    return error(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  // ----- other core exceptions (comment not found, other validation and business rules) -----

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
    log.info("Not found: {}", ex.getMessage());
    return error(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<Map<String, String>> handleValidation(ValidationException ex) {
    log.info("Validation failed: {}", ex.getMessage());
    return error(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ResponseEntity<Map<String, String>> handleBusinessRule(BusinessRuleException ex) {
    log.info("Business rule violated: {}", ex.getMessage());
    return error(HttpStatus.CONFLICT, ex.getMessage());
  }

  // ----- request problems detected by Spring MVC before the service is called -----

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    String msg = "Некоректне значення параметра '" + ex.getName() + "': " + ex.getValue();
    log.info("Bad request parameter: {}", msg);
    return error(HttpStatus.BAD_REQUEST, msg);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<Map<String, String>> handleMissingParam(MissingServletRequestParameterException ex) {
    String msg = "Не передано обовʼязковий параметр '" + ex.getParameterName() + "'";
    log.info("Bad request: {}", msg);
    return error(HttpStatus.BAD_REQUEST, msg);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String, String>> handleUnreadable(HttpMessageNotReadableException ex) {
    log.info("Unreadable request body: {}", ex.getMessage());
    return error(HttpStatus.BAD_REQUEST, "Некоректне тіло запиту (JSON)");
  }

  /**
   * @PreAuthorize refused the call (e.g. BookAdminService for a USER).
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
    log.warn("Access denied: {}", ex.getMessage());
    return error(HttpStatus.FORBIDDEN, "Недостатньо прав: потрібна роль ADMIN");
  }

  /**
   * Anything unexpected: 500 without internal details in the answer, full stack trace in the log.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex, HttpServletRequest req) {
    log.error("{} {} -> 500", req.getMethod(), req.getRequestURI(), ex);
    return error(HttpStatus.INTERNAL_SERVER_ERROR, "Внутрішня помилка сервера");
  }

  private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(Map.of("error", message));
  }
}
