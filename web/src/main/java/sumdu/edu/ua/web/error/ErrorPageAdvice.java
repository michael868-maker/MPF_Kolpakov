package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

/**
 * Exception handler for the MVC (HTML) controllers:
 *  - invalid input / business rule -> redirect to /error-page with the message (flash attributes);
 *  - not found -> error/404.html (404), access denied by @PreAuthorize -> error/403.html (403),
 *  - anything else -> error.html (500).
 * JSON controllers are handled earlier by GlobalApiExceptionHandler (HIGHEST_PRECEDENCE).
 */
@ControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class ErrorPageAdvice {

  private static final Logger log = LoggerFactory.getLogger(ErrorPageAdvice.class);

  @ExceptionHandler(NotFoundException.class)
  public ModelAndView notFound(NotFoundException e, HttpServletRequest req) {
    return notFoundPage(e.getMessage(), req);
  }

  /**
   * Lab 10 (+20%): invalid input on an HTML page -> redirect to /error-page with a message for the user.
   * The data survives the redirect as flash attributes (shown once).
   */
  @ExceptionHandler(ValidationException.class)
  public ModelAndView badRequest(ValidationException e, HttpServletRequest req) {
    return redirectToErrorPage(HttpStatus.BAD_REQUEST, "error.badRequest", e.getMessage(), req);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ModelAndView badParameter(MethodArgumentTypeMismatchException e, HttpServletRequest req) {
    return redirectToErrorPage(HttpStatus.BAD_REQUEST, "error.badRequest",
        "Некоректне значення параметра '" + e.getName() + "': " + e.getValue(), req);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ModelAndView conflict(BusinessRuleException e, HttpServletRequest req) {
    return redirectToErrorPage(HttpStatus.CONFLICT, "error.conflict", e.getMessage(), req);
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

  private ModelAndView redirectToErrorPage(HttpStatus status, String messageKey, String detail,
                                          HttpServletRequest req) {
    log.warn("{} {} -> {} (redirect to /error-page): {}", req.getMethod(), req.getRequestURI(), status.value(), detail);
    FlashMap flash = RequestContextUtils.getOutputFlashMap(req);
    flash.put("status", status.value());
    flash.put("error", status.getReasonPhrase());
    flash.put("messageKey", messageKey);
    flash.put("detail", detail);
    flash.put("path", req.getRequestURI());
    return new ModelAndView("redirect:/error-page");
  }

  private void fill(ModelAndView mav, HttpStatus status, String messageKey, String detail, HttpServletRequest req) {
    mav.addObject("status", status.value());
    mav.addObject("error", status.getReasonPhrase());
    mav.addObject("messageKey", messageKey);
    mav.addObject("detail", detail);
    mav.addObject("path", req.getRequestURI());
  }
}
