package sumdu.edu.ua.web.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.config.AppMailProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.VerificationMailPort;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds HTML letters with FreeMarker ("new book" for the administrator, "confirm your e-mail" for new users)
 * and hands them to a MailTransport: Resend HTTP API on Render or SMTP locally.
 */
@Service
public class MailService implements VerificationMailPort {

  private static final Logger log = LoggerFactory.getLogger(MailService.class);
  private static final String TEMPLATE = "new_book.ftl";
  private static final String SUBJECT = "Нова книга в каталозі: ";

  private final MailTransport transport;
  private final EmailTemplateProcessor templateProcessor;
  private final AppMailProperties props;

  public MailService(MailTransport transport,
                     EmailTemplateProcessor templateProcessor,
                     AppMailProperties props) {
    this.transport = transport;
    this.templateProcessor = templateProcessor;
    this.props = props;
  }

  /**
   * Service letters are sent only when a transport (Resend key or SMTP login) and the recipient are configured.
   */
  public boolean isEnabled() {
    return transport.isConfigured() && props.admin() != null && !props.admin().isBlank();
  }

  /**
   * Renders the letter without sending it (used by /books/{id}/mail-preview and tests).
   */
  public String renderNewBookEmail(Book book, List<String> comments) {
    Map<String, Object> model = new HashMap<>();
    model.put("id", book.getId());
    model.put("title", book.getTitle());
    model.put("author", book.getAuthor());
    model.put("year", book.getPubYear());
    model.put("added", new Date());
    model.put("comments", comments);
    model.put("rareBeforeYear", props.rareBeforeYear());
    model.put("bookUrl", props.baseUrl() + "/books/" + book.getId());
    model.put("logoUrl", props.logoUrl());
    return templateProcessor.process(TEMPLATE, model);
  }

  public void sendNewBookEmail(Book book) {
    sendNewBookEmail(book, List.of());
  }

  public void sendNewBookEmail(Book book, List<String> comments) {
    String html = renderNewBookEmail(book, comments);
    sendHtml(props.admin(), SUBJECT + book.getTitle(), html);
  }

  /**
   * Registration letter with the link /confirm?code=... (core port VerificationMailPort).
   * Returns false when mail is not configured or sending failed - then core activates the account at once.
   */
  @Override
  public boolean sendVerification(User user, String verificationCode) {
    String link = props.baseUrl() + "/confirm?code=" + verificationCode;
    if (!transport.isConfigured()) {
      log.warn("Mail is not configured: account '{}' is activated without e-mail confirmation", user.getUsername());
      return false;
    }
    Map<String, Object> model = new HashMap<>();
    model.put("username", user.getUsername());
    model.put("confirmUrl", link);
    model.put("logoUrl", props.logoUrl());
    try {
      sendHtml(user.getEmail(), "Підтвердження реєстрації в BookApp", templateProcessor.process("verify_account.ftl", model));
      return true;
    } catch (RuntimeException e) {
      // e.g. Resend without an own domain refuses foreign addresses -> the account is activated at once
      log.warn("Confirmation letter for '{}' not sent ({}), account is activated without confirmation",
          user.getUsername(), e.getMessage());
      return false;
    }
  }

  public void sendHtml(String to, String subject, String html) {
    transport.send(to, subject, html);
  }
}
