package sumdu.edu.ua.web.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletRegistrationBean;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import sumdu.edu.ua.web.service.AppInfoService;

import java.util.Map;
import java.util.TreeMap;

/**
 * Runs once after start: shows that DispatcherServlet was registered automatically,
 * which routes it knows (from @RequestMapping) and which project beans exist.
 */
@Component
public class StartupReport implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(StartupReport.class);

  private final AppInfoService infoService;
  private final RequestMappingHandlerMapping handlerMapping;
  private final ObjectProvider<DispatcherServletRegistrationBean> dispatcherRegistration;
  private final int port;

  public StartupReport(AppInfoService infoService,
                       @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping,
                       ObjectProvider<DispatcherServletRegistrationBean> dispatcherRegistration,
                       @Value("${server.port}") int port) {
    this.infoService = infoService;
    this.handlerMapping = handlerMapping;
    this.dispatcherRegistration = dispatcherRegistration;
    this.port = port;
  }

  @Override
  public void run(ApplicationArguments args) {
    DispatcherServletRegistrationBean registration = dispatcherRegistration.getIfAvailable();
    if (registration != null) {
      log.info("DispatcherServlet registered automatically by Spring Boot: name='{}', mappings={}",
          registration.getServletName(), registration.getUrlMappings());
    }

    Map<String, String> routes = new TreeMap<>();
    for (Map.Entry<RequestMappingInfo, HandlerMethod> e : handlerMapping.getHandlerMethods().entrySet()) {
      HandlerMethod m = e.getValue();
      routes.put(e.getKey().toString(), m.getBeanType().getSimpleName() + "#" + m.getMethod().getName());
    }
    log.info("Routes mapped by DispatcherServlet: {}", routes.size());
    routes.forEach((route, handler) -> log.info("  {} -> {}", route, handler));

    Map<String, String> beans = infoService.projectBeans();
    log.info("Project beans in the Spring context: {}", beans.size());
    beans.forEach((name, type) -> log.info("  {} -> {}", name, type));

    log.info("Started at http://localhost:{}/books", port);
  }
}
