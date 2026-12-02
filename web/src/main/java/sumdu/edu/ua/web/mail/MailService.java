package sumdu.edu.ua.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.config.AppMailProperties;
import sumdu.edu.ua.core.domain.Book;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the "new book" HTML letter with FreeMarker and sends it through SMTP (Gmail).
 */
@Service
public class MailService {

  private static final Logger log = LoggerFactory.getLogger(MailService.class);
  private static final String TEMPLATE = "new_book.ftl";
  private static final String SUBJECT = "Нова книга в каталозі: ";

  private final JavaMailSender mailSender;
  private final EmailTemplateProcessor templateProcessor;
  private final AppMailProperties props;
  private final String from;

  public MailService(JavaMailSender mailSender,
                     EmailTemplateProcessor templateProcessor,
                     AppMailProperties props,
                     @Value("${spring.mail.username:}") String from) {
    this.mailSender = mailSender;
    this.templateProcessor = templateProcessor;
    this.props = props;
    this.from = from;
  }

  /**
   * Mail is sent only when SMTP login and recipient are configured.
   */
  public boolean isEnabled() {
    return from != null && !from.isBlank() && props.admin() != null && !props.admin().isBlank();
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

  public void sendHtml(String to, String subject, String html) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(from, "BookApp MPF");
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(html, true);
      mailSender.send(message);
      log.info("Email sent to {} with subject '{}'", to, subject);
    } catch (Exception e) {
      log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
      throw new IllegalStateException("Cannot send email: " + e.getMessage(), e);
    }
  }
}
