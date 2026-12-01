package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.service.AppInfoService;

import java.time.Clock;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts the whole Spring context (in-memory H2 instead of the file DB)
 * and checks that beans are created, injected and configured from properties.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab4test;DB_CLOSE_DELAY=-1")
class BeansLoadingTest {

  @Autowired
  private ApplicationContext context;

  @Autowired
  private BookService bookService;

  @Autowired
  private CommentService commentService;

  @Autowired
  private AppProperties props;

  @Autowired
  private AppInfoService infoService;

  /**
   * @Repository beans are wrapped by Spring in a CGLIB proxy (JdbcBookRepository$$SpringCGLIB$$0)
   * that translates SQL exceptions, so the real class is taken with AopUtils.getTargetClass().
   */
  @Test
  void repositoriesAreFoundByComponentScan() {
    Object bookRepo = context.getBean(CatalogRepositoryPort.class);
    Object commentRepo = context.getBean(CommentRepositoryPort.class);
    assertEquals("JdbcBookRepository", AopUtils.getTargetClass(bookRepo).getSimpleName(),
            "@Repository bean must implement CatalogRepositoryPort");
    assertEquals("JdbcCommentRepository", AopUtils.getTargetClass(commentRepo).getSimpleName(),
            "@Repository bean must implement CommentRepositoryPort");
    assertTrue(AopUtils.isCglibProxy(bookRepo), "@Repository beans are proxied by Spring");
  }

  @Test
  void coreServicesAreBeansAndWorkWithTheDatabase() {
    assertNotNull(commentService, "CommentService must be created by @Bean");
    assertEquals(12, bookService.search(null, 0, 20, null).getTotal(),
        "schema.sql must be executed by spring.sql.init and insert 12 demo books");
  }

  @Test
  void beansAreSingletons() {
    assertSame(bookService, context.getBean(BookService.class), "Default scope is singleton");
    assertNotNull(context.getBean(Clock.class), "Custom @Bean Clock must exist");
  }

  @Test
  void propertiesAreBound() {
    assertEquals(10, props.defaultPageSize(), "app.default-page-size from application.properties");
    assertEquals("4.0", props.version(), "app.version from application.properties");
  }

  @Test
  void fieldAndConstructorInjectionWork() {
    Map<String, Object> info = infoService.info();
    assertEquals("MPF_Kolpakov Book Catalog", info.get("name"), "@Value constructor parameter");
    @SuppressWarnings("unchecked")
    Map<String, String> beans = (Map<String, String>) info.get("projectBeans");
    assertTrue(beans.containsKey("bookService"), "Field-injected ApplicationContext lists beans");
    assertTrue(beans.containsKey("appInfoService"), "@Service bean is registered");
  }

  @Test
  void servletsAreRegisteredAsBeans() {
    for (String name : new String[] {"booksServlet", "booksApiServlet", "infoServlet", "rootRedirectServlet"}) {
      assertTrue(context.getBean(name) instanceof ServletRegistrationBean,
          name + " must be registered by ServletConfig");
    }
    assertTrue(context.containsBean("errorFilter"), "ErrorFilter registration bean");
  }
}
