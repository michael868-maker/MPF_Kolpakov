package sumdu.edu.ua.web.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * Sends letters through the Resend HTTP API (https://resend.com): POST https://api.resend.com/emails
 * with "Authorization: Bearer API_KEY". SMTP runs on Resend's side, the application needs only HTTPS (port 443),
 * which is why it works on Render where SMTP ports 465/587 are blocked.
 * Without an own verified domain Resend delivers only to the e-mail of the Resend account.
 */
public class ResendMailTransport implements MailTransport {

  public static final String API_URL = "https://api.resend.com/emails";

  private static final Logger log = LoggerFactory.getLogger(ResendMailTransport.class);

  private final RestClient client;
  private final String apiKey;
  private final String from;

  public ResendMailTransport(RestClient.Builder builder, String apiKey, String from) {
    this.client = builder.build();
    this.apiKey = apiKey;
    this.from = from;
  }

  @Override
  public String name() {
    return "resend";
  }

  @Override
  public boolean isConfigured() {
    return apiKey != null && !apiKey.isBlank();
  }

  @Override
  public void send(String to, String subject, String html) {
    if (!isConfigured()) {
      throw new IllegalStateException("Resend API key is not configured (RESEND_API_KEY)");
    }
    Map<String, Object> body = Map.of(
        "from", from,
        "to", List.of(to),
        "subject", subject,
        "html", html);
    try {
      String answer = client.post()
          .uri(API_URL)
          .headers(h -> h.setBearerAuth(apiKey))
          .contentType(MediaType.APPLICATION_JSON)
          .body(body)
          .retrieve()          // 4xx / 5xx -> RestClientResponseException
          .body(String.class);
      log.info("Email sent via Resend to {} with subject '{}': {}", to, subject, answer);
    } catch (RestClientException e) {
      log.error("Resend API error for {}: {}", to, e.getMessage());
      throw new IllegalStateException("Cannot send email via Resend: " + e.getMessage(), e);
    }
  }
}
