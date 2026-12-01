package sumdu.edu.ua.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point. @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan.
 * scanBasePackages covers all modules: beans from persistence (@Repository) and config/web are found.
 */
@SpringBootApplication(scanBasePackages = "sumdu.edu.ua")
@ConfigurationPropertiesScan("sumdu.edu.ua.config")
public class AppInit {

  public static void main(String[] args) {
    SpringApplication.run(AppInit.class, args);
  }
}
