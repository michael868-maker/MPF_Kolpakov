package sumdu.edu.ua.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.servlet.http.HttpServlet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ControllerAdvice;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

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
  void controllersShouldResideInWebController() {
    classes()
        .that().areAnnotatedWith(RestController.class)
        .or().areAnnotatedWith(Controller.class)
        .or().haveSimpleNameEndingWith("Controller")
        .should().resideInAPackage("sumdu.edu.ua.web.controller..")
        .check(all);
  }

  @Test
  void noServletsAnymore() {
    noClasses()
        .should().beAssignableTo(HttpServlet.class)
        .because("HTTP requests are handled by Spring MVC controllers via DispatcherServlet")
        .check(all);
  }

  @Test
  void exceptionHandlersShouldResideInWebError() {
    classes()
        .that().areAnnotatedWith(ControllerAdvice.class)
        .should().resideInAPackage("sumdu.edu.ua.web.error..")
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

  /**
   * Lab 10: aspects are cross-cutting web infrastructure and live in web.aop.
   */
  @Test
  void aspectsLiveInAopPackage() {
    classes()
        .that().areAnnotatedWith(org.aspectj.lang.annotation.Aspect.class)
        .should().resideInAPackage("sumdu.edu.ua.web.aop..")
        .check(all);
  }
}
