package sumdu.edu.ua.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import sumdu.edu.ua.web.interceptor.RequestLoggingInterceptor;

/**
 * Spring MVC customization.
 * Without @EnableWebMvc (used in Lab 5): Spring Boot's WebMvcAutoConfiguration stays active and
 * configures Thymeleaf view resolution, static resources and MessageSource; this class only adds to it.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

  private final RequestLoggingInterceptor loggingInterceptor;

  public WebConfig(RequestLoggingInterceptor loggingInterceptor) {
    this.loggingInterceptor = loggingInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(loggingInterceptor);
  }

  /**
   * http://localhost:8080/ -> /books
   */
  @Override
  public void addViewControllers(ViewControllerRegistry registry) {
    registry.addRedirectViewController("/", "/books");
  }
}
