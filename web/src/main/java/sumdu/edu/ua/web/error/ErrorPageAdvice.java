package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

/**
 * Errors from controllers -> templates/error.html with the right HTTP status and a localized text.
 * Requests that never reach a controller are rendered into the same error.html by Spring Boot.
 */
@ControllerAdvice
public class ErrorPageAdvice {

  private static final Logger log = LoggerFactory.getLogger(ErrorPageAdvice.class);

  @ExceptionHandler(NotFoundException.class)
  public ModelAndView notFound(NotFoundException e, HttpServletRequest req) {
    return page(HttpStatus.NOT_FOUND, "error.notFound", e.getMessage(), req);
  }

  @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class})
  public ModelAndView badRequest(Exception e, HttpServletRequest req) {
    return page(HttpStatus.BAD_REQUEST, "error.badRequest", e.getMessage(), req);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ModelAndView conflict(BusinessRuleException e, HttpServletRequest req) {
    return page(HttpStatus.CONFLICT, "error.conflict", e.getMessage(), req);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ModelAndView noResource(NoResourceFoundException e, HttpServletRequest req) {
    return page(HttpStatus.NOT_FOUND, "error.notFound", null, req);
  }

  @ExceptionHandler(Exception.class)
  public ModelAndView unexpected(Exception e, HttpServletRequest req) {
    log.error("{} {} -> 500", req.getMethod(), req.getRequestURI(), e);
    ModelAndView mav = new ModelAndView("error", HttpStatus.INTERNAL_SERVER_ERROR);
    fill(mav, HttpStatus.INTERNAL_SERVER_ERROR, "error.generic", null, req);
    return mav;
  }

  private ModelAndView page(HttpStatus status, String messageKey, String detail, HttpServletRequest req) {
    log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), status.value(), detail);
    ModelAndView mav = new ModelAndView("error", status);
    fill(mav, status, messageKey, detail, req);
    return mav;
  }

  private void fill(ModelAndView mav, HttpStatus status, String messageKey, String detail, HttpServletRequest req) {
    mav.addObject("status", status.value());
    mav.addObject("error", status.getReasonPhrase());
    mav.addObject("messageKey", messageKey);
    mav.addObject("detail", detail);
    mav.addObject("path", req.getRequestURI());
  }
}
