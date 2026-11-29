package app.web;

import app.db.CommentDao;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs once when Jetty deploys the web application: creates the table if it does not exist.
 */
public class AppInit implements ServletContextListener {

  private static final Logger log = LoggerFactory.getLogger(AppInit.class);

  @Override
  public void contextInitialized(ServletContextEvent e) {
    try {
      new CommentDao().init();
      log.info("Database schema is ready (jdbc:h2:file:./data/guest)");
    } catch (Exception ex) {
      log.error("Failed to initialize database schema", ex);
      throw new RuntimeException(ex);
    }
  }

  @Override
  public void contextDestroyed(ServletContextEvent e) {
    log.info("Application stopped");
  }
}
