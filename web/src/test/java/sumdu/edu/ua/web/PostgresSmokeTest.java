package sumdu.edu.ua.web;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs only when SPRING_DATASOURCE_URL points to PostgreSQL (GitHub Actions service container):
 * the same Flyway migrations and Hibernate validation as on Render, against a real PostgreSQL.
 * Locally (no variable) the test is skipped.
 */
@EnabledIfEnvironmentVariable(named = "SPRING_DATASOURCE_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest(properties = {
    // take the URL from the environment, not from src/test/resources/config/application.properties
    "spring.datasource.url=${SPRING_DATASOURCE_URL}"
})
@AutoConfigureMockMvc
class PostgresSmokeTest {

  @Autowired
  private DataSource dataSource;

  @Autowired
  private Flyway flyway;

  @Autowired
  private JdbcTemplate jdbc;

  @Autowired
  private MockMvc mvc;

  @Test
  void runsOnPostgresWithAllMigrations() throws Exception {
    try (Connection c = dataSource.getConnection()) {
      assertEquals("PostgreSQL", c.getMetaData().getDatabaseProductName());
    }
    assertEquals(4, flyway.info().applied().length, "V1..V4 applied, ddl-auto=validate passed");
    assertTrue(jdbc.queryForObject("select count(*) from books", Integer.class) >= 12, "seed data");
    assertEquals(3, jdbc.queryForObject(
        "select count(*) from users where password like '$2a$%'", Integer.class), "BCrypt after start");
  }

  @Test
  void healthIsUp() throws Exception {
    mvc.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"));
  }
}
