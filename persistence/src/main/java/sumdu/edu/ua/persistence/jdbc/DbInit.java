package sumdu.edu.ua.persistence.jdbc;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Creates the schema and demo data from schema.sql (idempotent, data survives restarts).
 */
public final class DbInit {

  private DbInit() {
  }

  public static void init() {
    try (Connection c = Db.get(); Statement st = c.createStatement()) {
      for (String sql : readStatements()) {
        st.execute(sql);
      }
    } catch (Exception e) {
      throw new IllegalStateException("DB schema init failed", e);
    }
  }

  private static String[] readStatements() throws Exception {
    try (InputStream in = DbInit.class.getClassLoader().getResourceAsStream("schema.sql")) {
      if (in == null) {
        throw new IllegalStateException("schema.sql not found in resources");
      }
      String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      // drop "--" comment lines, then split into separate statements
      StringBuilder clean = new StringBuilder();
      for (String line : script.split("\\R")) {
        if (!line.trim().startsWith("--")) {
          clean.append(line).append('\n');
        }
      }
      return java.util.Arrays.stream(clean.toString().split(";"))
          .map(String::trim)
          .filter(s -> !s.isEmpty())
          .toArray(String[]::new);
    }
  }
}
