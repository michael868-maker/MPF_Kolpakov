package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.config.WebConfig;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.web.controller.BooksController;
import sumdu.edu.ua.web.controller.CommentsController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts the whole Spring context (in-memory H2) and checks beans and MVC infrastructure.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab5beans;DB_CLOSE_DELAY=-1")
class BeansLoadingTest {

  @Autowired
  private ApplicationContext context;

  @Autowired
  private BookService bookService;

  @Autowired
  private AppProperties props;

  @Test
  void dispatcherServletIsRegisteredAutomatically() {
    assertTrue(context.getBean("dispatcherServlet") instanceof DispatcherServlet,
        "Spring Boot creates DispatcherServlet without web.xml or ServletRegistrationBean");
  }

  @Test
  void enableWebMvcReplacesBootMvcAutoConfiguration() {
    assertNotNull(context.getBean(WebConfig.class), "WebConfig with @EnableWebMvc is loaded");
    assertEquals(0, context.getBeanNamesForType(WebMvcAutoConfiguration.class).length,
        "With @EnableWebMvc Spring Boot's WebMvcAutoConfiguration backs off");
  }

  @Test
  void controllersAreBeans() {
    assertNotNull(context.getBean(BooksController.class), "BooksController bean");
    assertNotNull(context.getBean(CommentsController.class), "CommentsController bean");
  }

  /**
   * @Repository beans are wrapped by Spring in a CGLIB proxy that translates SQL exceptions,
   * so the real class is taken with AopUtils.getTargetClass().
   */
  @Test
  void repositoriesAreFoundByComponentScan() {
    Object bookRepo = context.getBean(CatalogRepositoryPort.class);
    Object commentRepo = context.getBean(CommentRepositoryPort.class);
    assertEquals("JdbcBookRepository", AopUtils.getTargetClass(bookRepo).getSimpleName(),
        "@Repository bean must implement CatalogRepositoryPort");
    assertEquals("JdbcCommentRepository", AopUtils.getTargetClass(commentRepo).getSimpleName(),
        "@Repository bean must implement CommentRepositoryPort");
  }

  @Test
  void schemaIsLoadedAndPropertiesAreBound() {
    assertEquals(12, bookService.search(null, 0, 20, null).getTotal(),
        "schema.sql must insert 12 demo books");
    assertEquals(10, props.defaultPageSize(), "app.default-page-size from application.properties");
  }
}
