package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;

/**
 * Sends the "confirm your e-mail" letter. Implemented by the mail service in the web module.
 */
public interface VerificationMailPort {

  /**
   * Returns true when the letter was sent; false when mail is not configured or sending failed.
   */
  boolean sendVerification(User user, String verificationCode);
}
