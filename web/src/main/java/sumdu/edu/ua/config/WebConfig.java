package sumdu.edu.ua.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import sumdu.edu.ua.web.interceptor.RequestLoggingInterceptor;

import java.util.List;

/**
 * Spring MVC configuration.
 * @EnableWebMvc imports the annotation-driven MVC setup (handler mappings, @RequestMapping,
 * message converters). Spring Boot still creates and registers DispatcherServlet itself.
 * WebMvcConfigurer callbacks customize that setup.
 */
@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

  private final ObjectMapper objectMapper;
  private final RequestLoggingInterceptor loggingInterceptor;

  public WebConfig(ObjectMapper objectMapper, RequestLoggingInterceptor loggingInterceptor) {
    this.objectMapper = objectMapper;
    this.loggingInterceptor = loggingInterceptor;
  }

  /**
   * Logs every request handled by DispatcherServlet.
   */
  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(loggingInterceptor);
  }

  /**
   * http://localhost:8080/ -> /books (no controller class needed).
   */
  @Override
  public void addViewControllers(ViewControllerRegistry registry) {
    registry.addRedirectViewController("/", "/books");
  }

  /**
   * @EnableWebMvc builds its own JSON converter; use the ObjectMapper configured by Spring Boot
   * instead, so that Instant (createdAt) is written as an ISO string, not a number.
   */
  @Override
  public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
    for (HttpMessageConverter<?> converter : converters) {
      if (converter instanceof MappingJackson2HttpMessageConverter jackson) {
        jackson.setObjectMapper(objectMapper);
      }
    }
  }
}
