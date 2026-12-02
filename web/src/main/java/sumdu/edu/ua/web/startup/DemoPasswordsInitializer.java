package sumdu.edu.ua.web.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.core.service.UserService;

/**
 * Flyway seeds demo users with "{noop}plain" passwords; on start they are replaced by BCrypt hashes,
 * so the database never keeps plain passwords after the first run.
 */
@Component
public class DemoPasswordsInitializer implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(DemoPasswordsInitializer.class);

  private final UserService userService;

  public DemoPasswordsInitializer(UserService userService) {
    this.userService = userService;
  }

  @Override
  public void run(ApplicationArguments args) {
    int count = userService.rehashPlainPasswords();
    if (count > 0) {
      log.info("Demo passwords re-hashed with BCrypt: {}", count);
    }
  }
}
