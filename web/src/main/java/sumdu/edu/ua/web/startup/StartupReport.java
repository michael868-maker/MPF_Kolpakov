package sumdu.edu.ua.web.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.web.service.AppInfoService;

import java.util.Map;

/**
 * @Component that runs once after the context has started:
 * prints our beans to the console to check that everything is loaded and wired.
 */
@Component
public class StartupReport implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(StartupReport.class);

  private final AppInfoService infoService;
  private final int port;

  public StartupReport(AppInfoService infoService, @Value("${server.port}") int port) {
    this.infoService = infoService;
    this.port = port;
  }

  @Override
  public void run(ApplicationArguments args) {
    Map<String, String> beans = infoService.projectBeans();
    log.info("Project beans in the Spring context: {}", beans.size());
    for (Map.Entry<String, String> bean : beans.entrySet()) {
      log.info("  {} -> {}", bean.getKey(), bean.getValue());
    }
    log.info("Started at http://localhost:{}/books", port);
  }
}
