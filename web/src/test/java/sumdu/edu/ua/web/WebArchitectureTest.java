package sumdu.edu.ua.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Dependency direction rules checked on the whole application (all three modules).
 */
class WebArchitectureTest {

  private static JavaClasses all;

  @BeforeAll
  static void importClasses() {
    all = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("sumdu.edu.ua");
  }

  @Test
  void webAndConfigShouldNotDependOnPersistence() {
    // with Spring DI even the configuration needs only port interfaces:
    // @Repository beans are found by component scan
    noClasses()
        .that().resideInAnyPackage("sumdu.edu.ua.web..", "sumdu.edu.ua.config..")
        .should().dependOnClassesThat().resideInAPackage("sumdu.edu.ua.persistence..")
        .check(all);
  }

  @Test
  void webShouldNotUseJdbcDirectly() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.web..")
        .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..", "org.h2..")
        .check(all);
  }

  @Test
  void noJdbcInAnyModule() {
    noClasses()
        .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..")
        .because("all data access goes through JPA repositories")
        .check(all);
  }

  @Test
  void coreShouldNotDependOnServletJdbcOrSpring() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.core..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "jakarta.servlet..", "java.sql..", "javax.sql..", "org.h2..", "org.springframework..",
            "jakarta.persistence..", "org.hibernate..")
        .check(all);
  }
}
