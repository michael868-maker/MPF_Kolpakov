package sumdu.edu.ua.web.mail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Resend HTTP API call without the network: MockRestServiceServer plays the role of api.resend.com.
 */
class ResendMailTransportTest {

  private MockRestServiceServer server;
  private ResendMailTransport transport;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder();
    server = MockRestServiceServer.bindTo(builder).build();
    transport = new ResendMailTransport(builder, "re_test_key", "Book App <onboarding@resend.dev>");
  }

  @Test
  void postsJsonWithBearerToken() {
    server.expect(requestTo(ResendMailTransport.API_URL))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header("Authorization", "Bearer re_test_key"))
        .andExpect(jsonPath("$.from").value("Book App <onboarding@resend.dev>"))
        .andExpect(jsonPath("$.to[0]").value("me@example.com"))
        .andExpect(jsonPath("$.subject").value("Нова книга в каталозі: Кобзар"))
        .andExpect(jsonPath("$.html").value("<p>Кобзар</p>"))
        .andRespond(withSuccess("{\"id\":\"4ef9a417\"}", MediaType.APPLICATION_JSON));

    transport.send("me@example.com", "Нова книга в каталозі: Кобзар", "<p>Кобзар</p>");

    server.verify();
  }

  @Test
  void apiErrorBecomesIllegalStateException() {
    // e.g. Resend without an own domain: only the account owner's address is allowed
    server.expect(requestTo(ResendMailTransport.API_URL))
        .andRespond(withStatus(HttpStatus.FORBIDDEN)
            .contentType(MediaType.APPLICATION_JSON)
            .body("{\"message\":\"You can only send testing emails to your own email address\"}"));

    assertThrows(IllegalStateException.class, () -> transport.send("other@example.com", "s", "<p>x</p>"));
  }

  @Test
  void configuredOnlyWithApiKey() {
    assertTrue(transport.isConfigured());
    assertFalse(new ResendMailTransport(RestClient.builder(), "", "x").isConfigured());
    assertThrows(IllegalStateException.class,
        () -> new ResendMailTransport(RestClient.builder(), " ", "x").send("a@b.c", "s", "h"));
  }
}
