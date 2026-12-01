package sumdu.edu.ua.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServlet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * Where each kind of class / bean is allowed to live.
 */
class ControllerLocationTest {

  private static JavaClasses all;

  @BeforeAll
  static void importClasses() {
    all = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("sumdu.edu.ua");
  }

  @Test
  void servletsShouldResideOnlyInWeb() {
    classes()
        .that().haveSimpleNameEndingWith("Servlet")
        .or().areAssignableTo(HttpServlet.class)
        .should().resideInAPackage("sumdu.edu.ua.web..")
        .check(all);
  }

  @Test
  void filtersShouldResideOnlyInWeb() {
    classes()
        .that().implement(Filter.class)
        .should().resideInAPackage("sumdu.edu.ua.web..")
        .check(all);
  }

  @Test
  void repositoriesShouldResideOnlyInPersistence() {
    classes()
        .that().haveSimpleNameEndingWith("Repository")
        .or().areAnnotatedWith(Repository.class)
        .should().resideInAPackage("sumdu.edu.ua.persistence..")
        .check(all);
  }

  @Test
  void configurationClassesShouldResideInConfig() {
    classes()
        .that().areAnnotatedWith(Configuration.class)
        .should().resideInAPackage("sumdu.edu.ua.config..")
        .check(all);
  }

  @Test
  void servicesAnnotatedWithServiceShouldResideInWeb() {
    classes()
        .that().areAnnotatedWith(Service.class)
        .should().resideInAPackage("sumdu.edu.ua.web..")
        .because("core services are plain classes registered with @Bean")
        .check(all);
  }
}
