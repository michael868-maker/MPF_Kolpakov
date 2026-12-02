package sumdu.edu.ua.persistence;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Architecture rules for the data access layer (JPA).
 */
class PersistenceArchitectureTest {

  private static JavaClasses classes;

  @BeforeAll
  static void importClasses() {
    // core classes come from the core jar on the classpath
    classes = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("sumdu.edu.ua");
  }

  @Test
  void noJdbcAnywhere() {
    noClasses()
        .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..")
        .because("data access goes through JPA/Hibernate, not through JDBC")
        .check(classes);
  }

  @Test
  void entitiesResideInPersistence() {
    classes()
        .that().areAnnotatedWith(Entity.class)
        .should().resideInAPackage("sumdu.edu.ua.persistence.jpa.entity..")
        .check(classes);
  }

  @Test
  void springDataRepositoriesResideInPersistence() {
    classes()
        .that().areAssignableTo(Repository.class)
        .should().resideInAPackage("sumdu.edu.ua.persistence.jpa.repository..")
        .check(classes);
  }

  @Test
  void repositoriesShouldResideOnlyInPersistence() {
    classes()
        .that().haveSimpleNameEndingWith("Repository")
        .or().haveSimpleNameEndingWith("Dao")
        .should().resideInAPackage("sumdu.edu.ua.persistence..")
        .check(classes);
  }

  @Test
  void portImplementationsShouldResideInPersistence() {
    classes()
        .that().implement(CatalogRepositoryPort.class)
        .or().implement(CommentRepositoryPort.class)
        .or().implement(UserRepositoryPort.class)
        .should().resideInAPackage("sumdu.edu.ua.persistence..")
        .check(classes);
  }

  @Test
  void persistenceShouldNotDependOnWeb() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.persistence..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "jakarta.servlet..", "sumdu.edu.ua.web..", "sumdu.edu.ua.config..")
        .check(classes);
  }

  @Test
  void coreShouldNotDependOnJpa() {
    noClasses()
        .that().resideInAPackage("sumdu.edu.ua.core..")
        .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.hibernate..",
            "org.springframework..")
        .because("JPA entities live in persistence; core keeps plain domain classes")
        .check(classes);
  }
}
