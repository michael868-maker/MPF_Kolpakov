package sumdu.edu.ua.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * E-mail settings (prefix "app.mail"):
 *   admin          - who receives "new book" letters
 *   baseUrl        - link to the application inside the letter
 *   logoUrl        - logo image (raw GitHub URL, e-mail clients load it from the internet)
 *   rareBeforeYear - books published before this year are marked as rare editions
 */
@ConfigurationProperties(prefix = "app.mail")
public record AppMailProperties(String admin, String baseUrl, String logoUrl, int rareBeforeYear) {
}
