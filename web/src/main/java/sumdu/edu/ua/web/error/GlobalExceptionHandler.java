package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.web.dto.ApiError;

import java.time.Instant;

/**
 * Centralized error handling for all controllers (replaces ErrorFilter):
 * exception -> HTTP status + JSON body. WARN for 4xx, ERROR for 5xx.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  // ----- business errors from core -----

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ApiError> validation(ValidationException e, HttpServletRequest req) {
    return error(HttpStatus.BAD_REQUEST, e.getMessage(), req);
  }

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest req) {
    return error(HttpStatus.NOT_FOUND, e.getMessage(), req);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ResponseEntity<ApiError> conflict(BusinessRuleException e, HttpServletRequest req) {
    return error(HttpStatus.CONFLICT, e.getMessage(), req);
  }

  // ----- malformed requests detected by Spring MVC -----

  /**
   * /books/abc or ?page=x: value cannot be converted to the parameter type.
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest req) {
    return error(HttpStatus.BAD_REQUEST, e.getName() + " has invalid value '" + e.getValue() + "'", req);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ApiError> missingParam(MissingServletRequestParameterException e, HttpServletRequest req) {
    return error(HttpStatus.BAD_REQUEST, e.getParameterName() + " is required", req);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> badJson(HttpMessageNotReadableException e, HttpServletRequest req) {
    return error(HttpStatus.BAD_REQUEST, "Invalid or missing JSON body", req);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiError> methodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest req) {
    return error(HttpStatus.METHOD_NOT_ALLOWED, e.getMessage(), req);
  }

  @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
  public ResponseEntity<ApiError> noRoute(Exception e, HttpServletRequest req) {
    return error(HttpStatus.NOT_FOUND, "No route for " + req.getMethod() + " " + req.getRequestURI(), req);
  }

  // ----- everything else -----

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> unexpected(Exception e, HttpServletRequest req) {
    log.error("{} {} -> 500", req.getMethod(), req.getRequestURI(), e);
    return body(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", req);
  }

  private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest req) {
    log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), status.value(), message);
    return body(status, message, req);
  }

  private ResponseEntity<ApiError> body(HttpStatus status, String message, HttpServletRequest req) {
    ApiError error = new ApiError(Instant.now().toString(), status.value(), status.getReasonPhrase(),
        message, req.getRequestURI());
    return ResponseEntity.status(status).body(error);
  }
}
