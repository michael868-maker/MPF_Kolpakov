package sumdu.edu.ua.web.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.service.BookService;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Information about the running application (GET /api/info).
 * Shows both kinds of injection and the bean lifecycle callbacks.
 */
@Service
public class AppInfoService {

  private static final Logger log = LoggerFactory.getLogger(AppInfoService.class);

  // --- constructor injection (recommended): required, final, easy to test ---
  private final AppProperties props;
  private final BookService bookService;
  private final String appName;

  // --- field injection: Spring sets the field via reflection after the constructor ---
  @Autowired
  private ApplicationContext context;

  private Instant startedAt;

  public AppInfoService(AppProperties props,
                        BookService bookService,
                        @Value("${spring.application.name}") String appName) {
    this.props = props;
    this.bookService = bookService;
    this.appName = appName;
  }

  /**
   * Lifecycle: called after the constructor and all injections (the field is already set).
   */
  @PostConstruct
  void init() {
    startedAt = Instant.now();
    log.info("AppInfoService initialized: app='{}', version={}, context id='{}'",
        appName, props.version(), context.getId());
  }

  /**
   * Lifecycle: called when the context is closed (Ctrl+C).
   */
  @PreDestroy
  void destroy() {
    log.info("AppInfoService destroyed: application is stopping");
  }

  public Map<String, Object> info() {
    Map<String, Object> info = new LinkedHashMap<>();
    info.put("name", appName);
    info.put("version", props.version());
    info.put("author", props.author());
    info.put("welcomeMessage", props.welcomeMessage());
    info.put("defaultPageSize", props.defaultPageSize());
    info.put("startedAt", startedAt.toString());
    info.put("booksInCatalog", bookService.search(null, 0, 1, null).getTotal());
    info.put("projectBeans", projectBeans());
    return info;
  }

  /**
   * Beans created by the container from our own code: bean name -> class.
   */
  public Map<String, String> projectBeans() {
    Map<String, String> beans = new TreeMap<>();
    for (String name : context.getBeanDefinitionNames()) {
      Class<?> type = context.getType(name);
      if (type != null) {
        Class<?> userClass = ClassUtils.getUserClass(type);
        if (userClass.getName().startsWith("sumdu.edu.ua")) {
          beans.put(name, userClass.getName());
        }
      }
    }
    return beans;
  }
}
