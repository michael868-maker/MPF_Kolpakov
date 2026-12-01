package sumdu.edu.ua.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.error.ErrorFilter;
import sumdu.edu.ua.web.http.BooksApiServlet;
import sumdu.edu.ua.web.http.BooksServlet;
import sumdu.edu.ua.web.http.InfoServlet;
import sumdu.edu.ua.web.http.RootRedirectServlet;
import sumdu.edu.ua.web.service.AppInfoService;

/**
 * Replaces web.xml: servlets and the filter are registered as beans.
 * All their dependencies come from the Spring container through @Bean method parameters.
 */
@Configuration
public class ServletConfig {

  @Bean
  public ServletRegistrationBean<BooksServlet> booksServlet(BookService bookService,
                                                            CommentService commentService,
                                                            AppProperties props) {
    return new ServletRegistrationBean<>(new BooksServlet(bookService, commentService, props), "/books/*");
  }

  @Bean
  public ServletRegistrationBean<BooksApiServlet> booksApiServlet(BookService bookService,
                                                                  CommentService commentService,
                                                                  ObjectMapper objectMapper) {
    return new ServletRegistrationBean<>(
        new BooksApiServlet(bookService, commentService, objectMapper), "/api/books/*");
  }

  @Bean
  public ServletRegistrationBean<InfoServlet> infoServlet(AppInfoService infoService, ObjectMapper objectMapper) {
    return new ServletRegistrationBean<>(new InfoServlet(infoService, objectMapper), "/api/info");
  }

  /**
   * "" is the Servlet-spec mapping for the context root: http://localhost:8080/ -> /books.
   */
  @Bean
  public ServletRegistrationBean<RootRedirectServlet> rootRedirectServlet() {
    return new ServletRegistrationBean<>(new RootRedirectServlet(), "");
  }

  @Bean
  public FilterRegistrationBean<ErrorFilter> errorFilter(ObjectMapper objectMapper) {
    FilterRegistrationBean<ErrorFilter> registration = new FilterRegistrationBean<>(new ErrorFilter(objectMapper));
    registration.addUrlPatterns("/*");
    // right after Spring Boot's CharacterEncodingFilter
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
    return registration;
  }
}
