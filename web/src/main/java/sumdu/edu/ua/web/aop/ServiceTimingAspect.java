package sumdu.edu.ua.web.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Measures the execution time of every method of the core service layer
 * (BookService, CommentService, UserService). Normal calls - DEBUG, slow calls - WARN.
 */
@Aspect
@Component
@Order(1)   // outermost aspect: its time includes the logging aspect
public class ServiceTimingAspect {

  private static final Logger log = LoggerFactory.getLogger(ServiceTimingAspect.class);

  private final long slowThresholdMs;

  public ServiceTimingAspect(@Value("${app.aop.slow-threshold-ms:200}") long slowThresholdMs) {
    this.slowThresholdMs = slowThresholdMs;
  }

  @Pointcut("execution(* sumdu.edu.ua.core.service..*(..))")
  public void serviceLayer() {
  }

  @Around("serviceLayer()")
  public Object measure(ProceedingJoinPoint pjp) throws Throwable {
    String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
    long start = System.nanoTime();
    boolean ok = false;
    try {
      Object result = pjp.proceed();
      ok = true;
      return result;
    } finally {
      long ms = (System.nanoTime() - start) / 1_000_000;
      String outcome = ok ? "ok" : "exception";
      if (ms >= slowThresholdMs) {
        log.warn("[TIMING] SLOW {}(..) took {} ms ({})", method, ms, outcome);
      } else {
        log.debug("[TIMING] {}(..) took {} ms ({})", method, ms, outcome);
      }
    }
  }
}
