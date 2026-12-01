package sumdu.edu.ua.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Controllers and everything that uses Javalin live only in the web layer;
 * DAO/repositories live only in persistence.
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
  void controllersShouldResideOnlyInWeb() {
    classes()
        .that().haveSimpleNameEndingWith("Controller")
        .or().haveSimpleNameEndingWith("Servlet")
        .should().resideInAPackage("sumdu.edu.ua.web..")
        .check(all);
  }

  @Test
  void onlyWebShouldUseJavalin() {
    noClasses()
        .that().resideOutsideOfPackage("sumdu.edu.ua.web..")
        .should().dependOnClassesThat().resideInAPackage("io.javalin..")
        .because("core and persistence must not know which HTTP framework is used")
        .check(all);
  }

  @Test
  void repositoriesShouldResideOnlyInPersistence() {
    classes()
        .that().haveSimpleNameEndingWith("Repository")
        .or().haveSimpleNameEndingWith("Dao")
        .should().resideInAPackage("sumdu.edu.ua.persistence..")
        .check(all);
  }
}
