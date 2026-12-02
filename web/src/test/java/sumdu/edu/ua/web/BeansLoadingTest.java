package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.service.BookService;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starts the whole Spring context (in-memory H2) and checks MVC, Thymeleaf and i18n beans.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab6beans;DB_CLOSE_DELAY=-1")
class BeansLoadingTest {

  @Autowired
  private ApplicationContext context;

  @Autowired
  private BookService bookService;

  @Autowired
  private AppProperties props;

  @Autowired
  private MessageSource messageSource;

  @Test
  void dispatcherServletAndThymeleafViewResolverAreRegistered() {
    assertTrue(context.getBean("dispatcherServlet") instanceof DispatcherServlet, "DispatcherServlet");
    assertNotNull(context.getBean(ThymeleafViewResolver.class), "Thymeleaf is the View engine");
  }

  @Test
  void freemarkerIsConfiguredOnlyForEmails() {
    assertTrue(context.containsBean("emailFreemarkerConfiguration"), "EmailFreemarkerConfig bean");
    assertTrue(context.getBeansOfType(org.springframework.web.servlet.view.freemarker.FreeMarkerViewResolver.class)
        .isEmpty(), "spring.freemarker.enabled=false: pages are rendered by Thymeleaf only");
    assertNotNull(context.getBean(org.springframework.mail.javamail.JavaMailSender.class),
        "JavaMailSender is auto-configured from spring.mail.*");
  }

  @Test
  void localeResolverIsCookieBased() {
    assertTrue(context.getBean("localeResolver", LocaleResolver.class) instanceof CookieLocaleResolver,
        "LanguageConfig.localeResolver replaces the default one");
  }

  @Test
  void messagesAreLocalized() {
    assertEquals("Каталог книг", messageSource.getMessage("title.books", null, Locale.forLanguageTag("uk")),
        "uk -> messages.properties");
    assertEquals("Books catalog", messageSource.getMessage("title.books", null, Locale.ENGLISH),
        "en -> messages_en.properties");
    assertEquals("Catalogue des livres", messageSource.getMessage("title.books", null, Locale.FRENCH),
        "fr -> messages_fr.properties");
    assertEquals("Каталог книг", messageSource.getMessage("title.books", null, Locale.GERMAN),
        "unknown language -> default (Ukrainian) bundle");
  }

  @Test
  void repositoriesAndSchemaAreLoaded() {
    Object bookRepo = context.getBean(CatalogRepositoryPort.class);
    assertEquals("JpaCatalogRepositoryAdapter", AopUtils.getTargetClass(bookRepo).getSimpleName(),
        "JPA adapter implements CatalogRepositoryPort");
    assertEquals(12, bookService.search(null, 0, 20, null).getTotal(), "Flyway V3 inserts 12 demo books");
    assertEquals(3, context.getBean(org.flywaydb.core.Flyway.class).info().applied().length,
        "Flyway applied V1, V2, V3");
    assertEquals(10, props.defaultPageSize(), "app.default-page-size from application.properties");
  }
}
