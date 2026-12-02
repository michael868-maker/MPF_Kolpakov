package sumdu.edu.ua.core.domain;

/**
 * Result of a registration: the new user and whether a confirmation e-mail was sent.
 * When it was not sent (mail is not configured) the account is activated immediately.
 */
public class RegistrationResult {

  private final User user;
  private final boolean confirmationSent;

  public RegistrationResult(User user, boolean confirmationSent) {
    this.user = user;
    this.confirmationSent = confirmationSent;
  }

  public User getUser() {
    return user;
  }

  public boolean isConfirmationSent() {
    return confirmationSent;
  }
}
