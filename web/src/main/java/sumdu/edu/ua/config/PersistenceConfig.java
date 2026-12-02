package sumdu.edu.ua.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * AppInit lives in sumdu.edu.ua.web, so by default Spring Boot looks for entities and
 * Spring Data repositories only there. Point it to the persistence module.
 * Package names are strings: web/config still has no compile-time dependency on persistence classes.
 */
@Configuration
@EnableJpaRepositories(basePackages = "sumdu.edu.ua.persistence.jpa.repository")
@EntityScan(basePackages = "sumdu.edu.ua.persistence.jpa.entity")
public class PersistenceConfig {
}
