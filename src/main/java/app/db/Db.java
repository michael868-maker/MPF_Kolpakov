package app.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections to the H2 file database.
 */
public final class Db {

  private static final String URL = "jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE";
  private static final String USER = "sa";
  private static final String PASSWORD = "";

  static {
    try {
      Class.forName("org.h2.Driver");
    } catch (ClassNotFoundException e) {
      throw new RuntimeException("H2 driver not found", e);
    }
  }

  private Db() {
  }

  public static Connection get() throws SQLException {
    return DriverManager.getConnection(URL, USER, PASSWORD);
  }
}
