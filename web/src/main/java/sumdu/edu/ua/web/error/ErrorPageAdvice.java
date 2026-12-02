package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

/**
 * Errors from controllers -> error pages with the right HTTP status and a localized text:
 * error/404.html, error/403.html (access denied by @PreAuthorize), error.html for the rest.
 */
@ControllerAdvice
public class ErrorPageAdvice {

  private static final Logger log = LoggerFactory.getLogger(ErrorPageAdvice.class);

  @ExceptionHandler(NotFoundException.class)
  public ModelAndView notFound(NotFoundException e, HttpServletRequest req) {
    return notFoundPage(e.getMessage(), req);
  }

  @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class})
  public ModelAndView badRequest(Exception e, HttpServletRequest req) {
    return page(HttpStatus.BAD_REQUEST, "error.badRequest", e.getMessage(), req);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ModelAndView conflict(BusinessRuleException e, HttpServletRequest req) {
    return page(HttpStatus.CONFLICT, "error.conflict", e.getMessage(), req);
  }

  /**
   * @PreAuthorize refused the call inside a controller -> the same 403 page as for URL rules.
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ModelAndView forbidden(AccessDeniedException e, HttpServletRequest req) {
    String user = "anonymous";
    if (req.getUserPrincipal() != null) {
      user = req.getUserPrincipal().getName();
    }
    log.warn("ACCESS DENIED (method security): user='{}', {} {}", user, req.getMethod(), req.getRequestURI());
    return new ModelAndView("error/403", HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ModelAndView noResource(NoResourceFoundException e, HttpServletRequest req) {
    return notFoundPage(null, req);
  }

  /**
   * 404 -> templates/error/404.html (Spring Boot also picks this template for unknown URLs).
   */
  private ModelAndView notFoundPage(String detail, HttpServletRequest req) {
    log.warn("{} {} -> 404: {}", req.getMethod(), req.getRequestURI(), detail);
    ModelAndView mav = new ModelAndView("error/404", HttpStatus.NOT_FOUND);
    fill(mav, HttpStatus.NOT_FOUND, "error.notFound", detail, req);
    return mav;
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
