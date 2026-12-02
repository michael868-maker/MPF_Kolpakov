package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.PasswordHasher;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.port.VerificationMailPort;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.time.Clock;

/**
 * Registers core services as Spring beans with @Bean.
 * The core module itself stays free of Spring annotations: the container builds its objects here.
 * Method parameters are resolved by Spring (DI): ports are implemented by @Repository beans.
 */
@Configuration
public class CoreConfig {

  /**
   * Custom bean: system clock in UTC. Injected into CommentService for the 24-hour rule;
   * a test can replace it with Clock.fixed(...).
   */
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public BookService bookService(CatalogRepositoryPort bookRepo) {
    return new BookService(bookRepo);
  }

  @Bean
  public CommentService commentService(CommentRepositoryPort commentRepo,
                                       CatalogRepositoryPort bookRepo,
                                       Clock clock) {
    return new CommentService(commentRepo, bookRepo, clock);
  }

  /**
   * PasswordHasher (BCrypt) and VerificationMailPort (MailService) are implemented in the web module.
   */
  @Bean
  public UserService userService(UserRepositoryPort userRepo, PasswordHasher hasher, VerificationMailPort mail) {
    return new UserService(userRepo, hasher, mail);
  }
}
