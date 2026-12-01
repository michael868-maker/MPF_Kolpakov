package sumdu.edu.ua.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Custom settings from application.properties (prefix "app"), bound by Spring Boot:
 *   app.version=4.0
 *   app.author=...
 *   app.default-page-size=10
 *   app.welcome-message=...
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(String version, String author, int defaultPageSize, String welcomeMessage) {
}
