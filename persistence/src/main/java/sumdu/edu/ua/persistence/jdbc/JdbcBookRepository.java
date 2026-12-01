package sumdu.edu.ua.persistence.jdbc;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CatalogRepositoryPort.
 * Spring bean (@Repository): found by component scan, DataSource is injected via constructor.
 */
@Repository
public class JdbcBookRepository implements CatalogRepositoryPort {

  private final DataSource dataSource;

  public JdbcBookRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public Page<Book> search(String query, PageRequest request) {
    String where = "";
    if (query != null) {
      where = " where lower(title) like ? or lower(author) like ?";
    }
    String sql = "select id, title, author, pub_year from books" + where
        + " order by " + column(request.getSortField()) + (request.isAscending() ? " asc" : " desc")
        + ", id asc limit ? offset ?";

    try (Connection c = dataSource.getConnection()) {
      List<Book> items = new ArrayList<>();
      try (PreparedStatement ps = c.prepareStatement(sql)) {
        int i = bindQuery(ps, query);
        ps.setInt(i++, request.getSize());
        ps.setInt(i, request.getOffset());
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            items.add(map(rs));
          }
        }
      }

      long total = 0;
      try (PreparedStatement ps = c.prepareStatement("select count(*) from books" + where)) {
        bindQuery(ps, query);
        try (ResultSet rs = ps.executeQuery()) {
          if (rs.next()) {
            total = rs.getLong(1);
          }
        }
      }
      return new Page<>(items, request, total);
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while searching books", e);
    }
  }

  @Override
  public Book findById(long id) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "select id, title, author, pub_year from books where id = ?")) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return map(rs);
        }
        return null;
      }
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while loading book " + id, e);
    }
  }

  @Override
  public Book add(String title, String author, int pubYear) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "insert into books(title, author, pub_year) values (?, ?, ?)",
             Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, title);
      ps.setString(2, author);
      ps.setInt(3, pubYear);
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          return new Book(keys.getLong(1), title, author, pubYear);
        }
        throw new IllegalStateException("Insert succeeded but no id was generated");
      }
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while adding book", e);
    }
  }

  @Override
  public Book update(long id, String title, String author, int pubYear) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "update books set title = ?, author = ?, pub_year = ? where id = ?")) {
      ps.setString(1, title);
      ps.setString(2, author);
      ps.setInt(3, pubYear);
      ps.setLong(4, id);
      if (ps.executeUpdate() == 0) {
        return null;
      }
      return new Book(id, title, author, pubYear);
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while updating book " + id, e);
    }
  }

  @Override
  public boolean delete(long id) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement("delete from books where id = ?")) {
      ps.setLong(1, id);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while deleting book " + id, e);
    }
  }

  /**
   * Maps a validated sort field to a column name (whitelist, never raw user input in SQL).
   */
  private String column(String sortField) {
    if ("title".equals(sortField)) {
      return "lower(title)";
    } else if ("author".equals(sortField)) {
      return "lower(author)";
    } else if ("pubYear".equals(sortField)) {
      return "pub_year";
    } else {
      return "id";
    }
  }

  private int bindQuery(PreparedStatement ps, String query) throws SQLException {
    int i = 1;
    if (query != null) {
      String pattern = "%" + query.toLowerCase() + "%";
      ps.setString(i++, pattern);
      ps.setString(i++, pattern);
    }
    return i;
  }

  private Book map(ResultSet rs) throws SQLException {
    return new Book(
        rs.getLong("id"),
        rs.getString("title"),
        rs.getString("author"),
        rs.getInt("pub_year")
    );
  }
}
