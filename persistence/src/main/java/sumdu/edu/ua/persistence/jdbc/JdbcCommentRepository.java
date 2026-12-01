package sumdu.edu.ua.persistence.jdbc;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CommentRepositoryPort.
 * Spring bean (@Repository): found by component scan, DataSource is injected via constructor.
 */
@Repository
public class JdbcCommentRepository implements CommentRepositoryPort {

  private static final String COLUMNS = "id, book_id, author, text, created_at";

  private final DataSource dataSource;

  public JdbcCommentRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public Comment add(long bookId, String author, String text) {
    long id;
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "insert into comments(book_id, author, text) values (?, ?, ?)",
             Statement.RETURN_GENERATED_KEYS)) {
      ps.setLong(1, bookId);
      ps.setString(2, author);
      ps.setString(3, text);
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          id = keys.getLong(1);
        } else {
          throw new IllegalStateException("Insert succeeded but no id was generated");
        }
      }
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while adding comment", e);
    }
    // re-read to get created_at assigned by the database
    return findById(id);
  }

  @Override
  public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
    StringBuilder where = new StringBuilder(" where book_id = ?");
    if (author != null) {
      where.append(" and lower(author) like ?");
    }
    if (since != null) {
      where.append(" and created_at >= ?");
    }
    String sql = "select " + COLUMNS + " from comments" + where
        + " order by created_at desc, id desc limit ? offset ?";

    try (Connection c = dataSource.getConnection()) {
      List<Comment> items = new ArrayList<>();
      try (PreparedStatement ps = c.prepareStatement(sql)) {
        int i = bindFilters(ps, bookId, author, since);
        ps.setInt(i++, request.getSize());
        ps.setInt(i, request.getOffset());
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            items.add(map(rs));
          }
        }
      }

      long total = 0;
      try (PreparedStatement ps = c.prepareStatement("select count(*) from comments" + where)) {
        bindFilters(ps, bookId, author, since);
        try (ResultSet rs = ps.executeQuery()) {
          if (rs.next()) {
            total = rs.getLong(1);
          }
        }
      }
      return new Page<>(items, request, total);
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while listing comments", e);
    }
  }

  @Override
  public Comment findById(long commentId) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "select " + COLUMNS + " from comments where id = ?")) {
      ps.setLong(1, commentId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return map(rs);
        }
        return null;
      }
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while loading comment " + commentId, e);
    }
  }

  @Override
  public boolean delete(long bookId, long commentId) {
    try (Connection c = dataSource.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "delete from comments where id = ? and book_id = ?")) {
      ps.setLong(1, commentId);
      ps.setLong(2, bookId);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      throw new IllegalStateException("DB error while deleting comment " + commentId, e);
    }
  }

  private int bindFilters(PreparedStatement ps, long bookId, String author, Instant since)
      throws SQLException {
    int i = 1;
    ps.setLong(i++, bookId);
    if (author != null) {
      ps.setString(i++, "%" + author.toLowerCase() + "%");
    }
    if (since != null) {
      ps.setTimestamp(i++, Timestamp.from(since));
    }
    return i;
  }

  private Comment map(ResultSet rs) throws SQLException {
    return new Comment(
        rs.getLong("id"),
        rs.getLong("book_id"),
        rs.getString("author"),
        rs.getString("text"),
        rs.getTimestamp("created_at").toInstant()
    );
  }
}
