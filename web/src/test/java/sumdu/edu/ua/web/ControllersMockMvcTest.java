package sumdu.edu.ua.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HTTP requests through DispatcherServlet -> controllers -> core services -> JDBC repositories.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab5mvc;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ControllersMockMvcTest {

  @Autowired
  private MockMvc mvc;

  @Test
  void booksReturnsJsonPage() throws Exception {
    mvc.perform(get("/books").param("q", "Кобзар"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.total").value(1))
        .andExpect(jsonPath("$.items[0].title").value("Кобзар"))
        .andExpect(jsonPath("$.items[0].pubYear").value(1840));
  }

  @Test
  void bookByIdReturnsBookWithComments() throws Exception {
    mvc.perform(get("/books/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.book.title").value("Кобзар"))
        .andExpect(jsonPath("$.comments.items[*].author", hasItem("Архів")))
        .andExpect(jsonPath("$.comments.items[0].createdAt", notNullValue()));
  }

  @Test
  void postCommentAddsComment() throws Exception {
    mvc.perform(post("/comments")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"bookId\":2,\"author\":\"Student\",\"text\":\"Interesting book\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id", notNullValue()))
        .andExpect(jsonPath("$.bookId").value(2))
        .andExpect(jsonPath("$.author").value("Student"));

    mvc.perform(get("/comments").param("bookId", "2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[*].text", hasItem("Interesting book")));
  }

  @Test
  void bookCrud() throws Exception {
    String created = mvc.perform(post("/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"Spring in Action\",\"author\":\"Craig Walls\",\"pubYear\":2022}"))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andReturn().getResponse().getContentAsString();
    long id = ((Number) JsonPath.read(created, "$.id")).longValue();

    mvc.perform(put("/books/" + id)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"Spring in Action, 6th ed.\",\"author\":\"Craig Walls\",\"pubYear\":2022}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Spring in Action, 6th ed."));

    mvc.perform(delete("/books/" + id))
        .andExpect(status().isNoContent());

    mvc.perform(get("/books/" + id))
        .andExpect(status().isNotFound());
  }

  @Test
  void errorsHaveStatusAndJsonBody() throws Exception {
    mvc.perform(get("/books/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("Book 999 not found"));

    mvc.perform(get("/books/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));

    mvc.perform(get("/books/0"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("book id must be a positive number"));

    mvc.perform(post("/comments")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"bookId\":1,\"author\":\"\",\"text\":\"No author\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("author is required"));

    // seeded comment is 2 days old -> 24-hour rule
    mvc.perform(delete("/comments/1").param("bookId", "1"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("Conflict"));
  }
}
