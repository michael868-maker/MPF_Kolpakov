package app.web;

import app.db.Comment;
import app.db.CommentDao;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * GET  /comments - JSON list of comments (newest first).
 * POST /comments - adds a comment, responds 204 without a body.
 */
public class CommentsServlet extends HttpServlet {

  private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);

  private static final int AUTHOR_MAX = 64;
  private static final int TEXT_MAX = 1000;

  private final CommentDao dao = new CommentDao();
  private final ObjectMapper om = new ObjectMapper();

  /**
   * 200 OK + JSON array of comments; DB error: 500 + "DB error".
   */
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json; charset=UTF-8");
    try {
      List<Comment> comments = dao.list();
      om.writeValue(resp.getWriter(), comments);
    } catch (SQLException e) {
      log.error("Failed to load comments", e);
      resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "DB error");
    }
  }

  /**
   * 204 No Content on success; validation error: 400; DB error: 500 + "DB error".
   */
  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    // Must be set BEFORE the first getParameter() call, otherwise Cyrillic is broken
    req.setCharacterEncoding("UTF-8");

    String author = req.getParameter("author");
    String text = req.getParameter("text");

    String error = validate(author, text);
    if (error != null) {
      resp.sendError(HttpServletResponse.SC_BAD_REQUEST, error);
      return;
    }

    String cleanAuthor = author.trim();
    String cleanText = text.trim();

    try {
      long id = dao.add(cleanAuthor, cleanText);
      log.info("New comment: id={}, author='{}', length={}", id, cleanAuthor, cleanText.length());
      resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    } catch (SQLException e) {
      log.error("Failed to save comment from '{}'", cleanAuthor, e);
      resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "DB error");
    }
  }

  /**
   * Returns an error message, or null when the input is valid.
   */
  private String validate(String author, String text) {
    if (author == null || author.isBlank()) {
      return "author is required";
    }
    if (author.trim().length() > AUTHOR_MAX) {
      return "author must be at most " + AUTHOR_MAX + " characters";
    }
    if (text == null || text.isBlank()) {
      return "text is required";
    }
    if (text.trim().length() > TEXT_MAX) {
      return "text must be at most " + TEXT_MAX + " characters";
    }
    return null;
  }
}
