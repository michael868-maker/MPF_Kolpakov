package sumdu.edu.ua.web.mail;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import sumdu.edu.ua.config.AppMailProperties;
import sumdu.edu.ua.config.EmailFreemarkerConfig;
import sumdu.edu.ua.core.domain.Book;

import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FreeMarker letter rendering and sending through SmtpMailTransport without a real SMTP server
 * (JavaMailSender is a mock). The Resend transport is tested in ResendMailTransportTest.
 */
class MailServiceTest {

  private static final String LOGO = "https://example.com/logo.png";

  private JavaMailSender sender;
  private MailService service;

  @BeforeEach
  void setUp() {
    sender = mock(JavaMailSender.class);
    when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
    EmailTemplateProcessor processor =
        new EmailTemplateProcessor(new EmailFreemarkerConfig().emailFreemarkerConfiguration());
    AppMailProperties props = new AppMailProperties("admin@example.com", "http://localhost:8080", LOGO, 2000);
    service = new MailService(new SmtpMailTransport(sender, "bookapp@example.com"), processor, props);
  }

  @Test
  void oldBookIsMarkedAsRare() {
    String html = service.renderNewBookEmail(new Book(1, "Кобзар", "Тарас Шевченко", 1840), List.of("Чудова книга"));
    assertTrue(html.contains("Кобзар"), "title");
    assertTrue(html.contains("1840"), "year without grouping (1840, not 1,840)");
    assertTrue(html.contains("Раритетне видання!"), "conditional block for books before 2000");
    assertTrue(html.contains("Чудова книга"), "comments list");
    assertTrue(html.contains(LOGO), "logo URL");
    assertTrue(html.contains("http://localhost:8080/books/1"), "link to the book");
    assertTrue(html.matches("(?s).*\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}.*"), "date as yyyy-MM-dd HH:mm");
  }

  @Test
  void modernBookIsNotRare() {
    String html = service.renderNewBookEmail(new Book(2, "Effective Java", "Joshua Bloch", 2018), List.of());
    assertFalse(html.contains("Раритетне видання!"), "2018 is not a rare edition");
    assertTrue(html.contains("Відгуків поки немає"), "empty comments branch");
  }

  @Test
  void valuesAreHtmlEscaped() {
    String html = service.renderNewBookEmail(new Book(3, "<script>x</script>", "A", 2020), List.of());
    assertFalse(html.contains("<script>x</script>"), "raw HTML from data must not appear");
    assertTrue(html.contains("&lt;script&gt;"), "HTML output format escapes values");
  }

  @Test
  void letterIsSentToAdmin() throws Exception {
    service.sendNewBookEmail(new Book(1, "Кобзар", "Тарас Шевченко", 1840));

    ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
    verify(sender).send(captor.capture());
    MimeMessage message = captor.getValue();
    assertEquals("Нова книга в каталозі: Кобзар", message.getSubject(), "subject");
    assertEquals("admin@example.com", message.getAllRecipients()[0].toString(), "recipient");
  }

  @Test
  void smtpErrorIsReported() {
    doThrow(new MailSendException("535 Authentication failed")).when(sender).send(any(MimeMessage.class));
    assertThrows(IllegalStateException.class,
        () -> service.sendNewBookEmail(new Book(1, "Кобзар", "Тарас Шевченко", 1840)),
        "SMTP failure must be visible to the caller");
  }

  @Test
  void disabledWithoutCredentials() {
    MailService noMail = new MailService(new SmtpMailTransport(sender, ""), null,
        new AppMailProperties("", "", LOGO, 2000));
    assertFalse(noMail.isEnabled(), "no username -> mail is off");
    assertTrue(service.isEnabled(), "username and admin set -> mail is on");
  }
}
