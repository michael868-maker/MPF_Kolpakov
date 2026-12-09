package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring Boot Actuator: public health/info for the platform health check, metrics only for ADMIN.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab11actuator;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ActuatorTest {

  @Autowired
  private MockMvc mvc;

  @Test
  void healthIsPublicAndUp() throws Exception {
    mvc.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.components").doesNotExist());   // show-details=never
  }

  @Test
  void infoShowsApplicationVersion() throws Exception {
    mvc.perform(get("/actuator/info"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.app.version").value("11.0"));
  }

  @Test
  void metricsAreNotPublic() throws Exception {
    mvc.perform(get("/actuator/metrics"))
        .andExpect(status().is3xxRedirection());              // guest -> login page
  }

  @Test
  @WithMockUser(username = "student", roles = "USER")
  void metricsAreForbiddenForUser() throws Exception {
    mvc.perform(get("/actuator/metrics")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  void adminSeesMetrics() throws Exception {
    mvc.perform(get("/actuator/metrics"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.names").isArray());
    mvc.perform(get("/actuator/metrics/jvm.memory.used"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("jvm.memory.used"));
  }
}
