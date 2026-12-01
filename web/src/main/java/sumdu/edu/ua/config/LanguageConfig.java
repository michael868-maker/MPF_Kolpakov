package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;

/**
 * Interface language:
 *  1) ?lang=en / ?lang=uk / ?lang=fr switches the language and remembers it in the "lang" cookie;
 *  2) without the cookie the browser language (Accept-Language header) is used;
 *  3) a language without its own file falls back to messages.properties (Ukrainian).
 * Messages themselves (MessageSource) are auto-configured by Spring Boot from spring.messages.*.
 */
@Configuration
public class LanguageConfig implements WebMvcConfigurer {

  /**
   * Bean name must be "localeResolver" - DispatcherServlet looks it up by this name.
   */
  @Bean
  public LocaleResolver localeResolver() {
    CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
    resolver.setCookieMaxAge(Duration.ofDays(30));
    return resolver;
  }

  @Bean
  public LocaleChangeInterceptor localeChangeInterceptor() {
    LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
    interceptor.setParamName("lang");
    return interceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(localeChangeInterceptor());
  }
}
