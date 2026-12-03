package sumdu.edu.ua.core;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Architecture rules for the domain layer.
 */
class CoreArchitectureTest {

  private static JavaClasses core;

  @BeforeAll
  static void importClasses() {
    core = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("sumdu.edu.ua.core");
  }

  @Test
  void coreShouldNotDependOnServletOrJdbc() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.core..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "jakarta.servlet..", "java.sql..", "javax.sql..", "org.h2..")
        .because("domain layer must not know about HTTP or the database")
        .check(core);
  }

  @Test
  void coreShouldNotDependOnOuterModules() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.core..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "sumdu.edu.ua.persistence..", "sumdu.edu.ua.web..", "sumdu.edu.ua.config..")
        .because("dependencies point inwards: web -> core <- persistence")
        .check(core);
  }

  @Test
  void coreShouldNotDependOnSpring() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.core..")
        .should().dependOnClassesThat().resideInAPackage("org.springframework..")
        .because("core services become beans via @Bean in web config, core itself stays framework-free")
        .check(core);
  }

  @Test
  void portsShouldBeInterfaces() {
    classes()
        .that().resideInAPackage("..core.port..")
        .should().beInterfaces()
        .check(core);
  }

  @Test
  void coreClassesShouldHavePublicConstructors() {
    constructors()
        .that().areDeclaredInClassesThat().resideInAPackage("sumdu.edu.ua.core..")
        .should().bePublic()
        .check(core);
  }

  /**
   * Lab 10: own business exceptions live in core.exception and are unchecked (no throws clauses).
   */
  @Test
  void exceptionsAreUncheckedAndLiveInExceptionPackage() {
    classes()
        .that().haveSimpleNameEndingWith("Exception")
        .should().resideInAPackage("sumdu.edu.ua.core.exception..")
        .andShould().beAssignableTo(RuntimeException.class)
        .check(core);
  }
}
