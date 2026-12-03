package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;

/**
 * Registers the core CommentService as a Spring bean.
 * Because it is a Spring bean, the AOP aspects (web.aop) can wrap it in a proxy.
 */
@Configuration
public class ServiceConfig {

  @Bean
  public CommentService commentService(CommentRepositoryPort commentRepositoryPort,
                                       CatalogRepositoryPort catalogRepositoryPort,
                                       Clock clock) {
    return new CommentService(commentRepositoryPort, catalogRepositoryPort, clock);
  }
}
