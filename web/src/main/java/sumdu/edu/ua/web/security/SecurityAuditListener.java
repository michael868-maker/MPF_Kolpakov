package sumdu.edu.ua.web.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Security audit: successful / failed login, logout and access denied are written to the log "SECURITY_AUDIT".
 * Each handler logs the event and then does the standard Spring Security action (redirect / forward).
 */
@Component
public class SecurityAuditListener {

  private static final Logger log = LoggerFactory.getLogger("SECURITY_AUDIT");

  /**
   * Login succeeded -> always redirect to targetUrl (/books).
   */
  public AuthenticationSuccessHandler loginSuccess(String targetUrl) {
    SimpleUrlAuthenticationSuccessHandler redirect = new SimpleUrlAuthenticationSuccessHandler(targetUrl);
    redirect.setAlwaysUseDefaultTargetUrl(true);
    return (req, resp, auth) -> {
      log.info("LOGIN success: user='{}', roles={}, ip={}", auth.getName(), auth.getAuthorities(), req.getRemoteAddr());
      redirect.onAuthenticationSuccess(req, resp, auth);
    };
  }

  /**
   * Wrong password, unknown user or not confirmed (disabled) account -> redirect to failureUrl.
   */
  public AuthenticationFailureHandler loginFailure(String failureUrl) {
    SimpleUrlAuthenticationFailureHandler redirect = new SimpleUrlAuthenticationFailureHandler(failureUrl);
    return (req, resp, ex) -> {
      log.warn("LOGIN failed: user='{}', reason={}, ip={}", req.getParameter("username"),
          ex.getClass().getSimpleName(), req.getRemoteAddr());
      redirect.onAuthenticationFailure(req, resp, ex);
    };
  }

  /**
   * LogoutHandler: called before the security context is cleared, so the user is still known.
   */
  public void onLogout(HttpServletRequest req, HttpServletResponse resp, Authentication auth) {
    if (auth != null) {
      log.info("LOGOUT: user='{}'", auth.getName());
    }
  }

  /**
   * Logs the denied request and forwards to the 403 page (status 403).
   */
  public AccessDeniedHandler accessDeniedHandler(String errorPage) {
    AccessDeniedHandlerImpl forward = new AccessDeniedHandlerImpl();
    forward.setErrorPage(errorPage);
    return (req, resp, ex) -> {
      String user = "anonymous";
      if (req.getUserPrincipal() != null) {
        user = req.getUserPrincipal().getName();
      }
      log.warn("ACCESS DENIED: user='{}', {} {} ({})", user, req.getMethod(), req.getRequestURI(),
          ex.getClass().getSimpleName());
      forward.handle(req, resp, ex);
    };
  }
}
