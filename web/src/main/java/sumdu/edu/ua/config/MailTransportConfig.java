package sumdu.edu.ua.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.client.RestClient;
import sumdu.edu.ua.web.mail.MailTransport;
import sumdu.edu.ua.web.mail.ResendMailTransport;
import sumdu.edu.ua.web.mail.SmtpMailTransport;

/**
 * Chooses how letters are sent:
 *  RESEND_API_KEY set  -> Resend HTTP API (Render);
 *  otherwise           -> SMTP (works when MAIL_USERNAME / MAIL_PASSWORD are set, else mail is disabled).
 */
@Configuration
public class MailTransportConfig {

  private static final Logger log = LoggerFactory.getLogger(MailTransportConfig.class);

  @Bean
  public MailTransport mailTransport(RestClient.Builder restClientBuilder,
                                     JavaMailSender javaMailSender,
                                     @Value("${mail.resend.api-key:}") String resendApiKey,
                                     @Value("${mail.resend.from:Book App <onboarding@resend.dev>}") String resendFrom,
                                     @Value("${spring.mail.username:}") String smtpUser) {
    MailTransport transport;
    if (resendApiKey != null && !resendApiKey.isBlank()) {
      transport = new ResendMailTransport(restClientBuilder, resendApiKey, resendFrom);
    } else {
      transport = new SmtpMailTransport(javaMailSender, smtpUser);
    }
    log.info("Mail transport: {}", transport.name());
    return transport;
  }
}
