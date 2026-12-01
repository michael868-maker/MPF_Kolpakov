package sumdu.edu.ua.web.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Logs method, path, status and time of every request that goes through DispatcherServlet.
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
  private static final String START = "startNanos";

  @Override
  public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
    req.setAttribute(START, System.nanoTime());
    return true;
  }

  @Override
  public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
    Object start = req.getAttribute(START);
    long ms = 0;
    if (start instanceof Long nanos) {
      ms = (System.nanoTime() - nanos) / 1_000_000;
    }
    String query = "";
    if (req.getQueryString() != null) {
      query = "?" + req.getQueryString();
    }
    log.info("{} {}{} -> {} ({} ms)", req.getMethod(), req.getRequestURI(), query, resp.getStatus(), ms);
  }
}
