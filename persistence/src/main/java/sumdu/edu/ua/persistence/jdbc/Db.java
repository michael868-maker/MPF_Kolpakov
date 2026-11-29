package sumdu.edu.ua.persistence.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections to the H2 file database (./data/library relative to the working dir).
 */
public final class Db {

  // New file: the Lab 1 "guest" DB has a different comments table
  private static final String URL = "jdbc:h2:file:./data/library;AUTO_SERVER=TRUE";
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
