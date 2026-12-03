package sumdu.edu.ua.web.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Logs every call of CommentService.delete(..): arguments, execution time and errors.
 * The service itself contains no logging code - the aspect adds it transparently through a proxy.
 */
@Aspect
@Component
@Order(2)   // inside ServiceTimingAspect (Order 1)
public class CommentServiceLoggingAspect {

  private static final Logger log = LoggerFactory.getLogger(CommentServiceLoggingAspect.class);

  @Around("execution(* sumdu.edu.ua.core.service.CommentService.delete(..))")
  public Object logDeleteCall(ProceedingJoinPoint pjp) throws Throwable {
    long start = System.currentTimeMillis();

    Object[] args = pjp.getArgs();
    Long bookId = (Long) args[0];       // primitive long arguments arrive boxed
    Long commentId = (Long) args[1];

    log.info("Calling CommentService.delete(bookId={}, commentId={}, createdAt={})",
        bookId, commentId, args[2]);

    try {
      Object result = pjp.proceed();
      long time = System.currentTimeMillis() - start;
      log.info("CommentService.delete(bookId={}, commentId={}) finished in {} ms", bookId, commentId, time);
      return result;
    } catch (Exception ex) {
      long time = System.currentTimeMillis() - start;
      log.warn("CommentService.delete(bookId={}, commentId={}) failed in {} ms: {} - {}",
          bookId, commentId, time, ex.getClass().getSimpleName(), ex.getMessage());
      throw ex;   // important: the exception is not swallowed, GlobalApiExceptionHandler handles it
    }
  }
}
