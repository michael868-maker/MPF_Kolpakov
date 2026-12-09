package sumdu.edu.ua.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

/**
 * Sends letters through an SMTP server (Gmail App Password, Labs 7-9). For local runs only:
 * cloud platforms such as Render block outgoing SMTP ports.
 */
public class SmtpMailTransport implements MailTransport {

  private static final Logger log = LoggerFactory.getLogger(SmtpMailTransport.class);

  private final JavaMailSender mailSender;
  private final String from;

  public SmtpMailTransport(JavaMailSender mailSender, String from) {
    this.mailSender = mailSender;
    this.from = from;
  }

  @Override
  public String name() {
    return isConfigured() ? "smtp" : "disabled";
  }

  @Override
  public boolean isConfigured() {
    return from != null && !from.isBlank();
  }

  @Override
  public void send(String to, String subject, String html) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(from, "BookApp MPF");
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(html, true);
      mailSender.send(message);
      log.info("Email sent via SMTP to {} with subject '{}'", to, subject);
    } catch (Exception e) {
      log.error("SMTP error for {}: {}", to, e.getMessage());
      throw new IllegalStateException("Cannot send email via SMTP: " + e.getMessage(), e);
    }
  }
}
