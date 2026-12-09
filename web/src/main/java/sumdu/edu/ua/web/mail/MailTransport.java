package sumdu.edu.ua.web.mail;

/**
 * How a ready HTML letter leaves the application.
 * Implementations: ResendMailTransport (HTTP API, used on Render) and SmtpMailTransport (Gmail SMTP, local runs).
 * The choice is made in sumdu.edu.ua.config.MailTransportConfig from the configured secrets.
 */
public interface MailTransport {

  /**
   * Short name for logs: "resend", "smtp" or "disabled".
   */
  String name();

  /**
   * True when the credentials (API key or SMTP login) are present.
   */
  boolean isConfigured();

  /**
   * Sends the letter or throws IllegalStateException.
   */
  void send(String to, String subject, String html);
}
