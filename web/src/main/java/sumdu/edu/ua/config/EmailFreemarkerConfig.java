package sumdu.edu.ua.config;

import freemarker.core.HTMLOutputFormat;
import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.context.annotation.Bean;

import java.util.Locale;

/**
 * Separate FreeMarker configuration for e-mail templates (classpath:/mail-templates/).
 * Web pages are rendered by Thymeleaf from templates/, so the two engines do not mix.
 */
@org.springframework.context.annotation.Configuration
public class EmailFreemarkerConfig {

  @Bean(name = "emailFreemarkerConfiguration")
  public Configuration emailFreemarkerConfiguration() {
    Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);
    cfg.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "/mail-templates/");
    cfg.setDefaultEncoding("UTF-8");
    // escape ${...} values as HTML (a book title like <script> is shown as text)
    cfg.setOutputFormat(HTMLOutputFormat.INSTANCE);
    cfg.setLocale(Locale.forLanguageTag("uk"));
    // fail loudly on template errors instead of printing debug output into the letter
    cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    cfg.setLogTemplateExceptions(false);
    return cfg;
  }
}
