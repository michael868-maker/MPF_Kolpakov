package sumdu.edu.ua.web.form;

import sumdu.edu.ua.core.domain.Comment;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Comment prepared for book.html: creation time formatted in the server time zone.
 */
public class CommentView {

  private static final DateTimeFormatter FORMAT =
      DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

  private final long id;
  private final String author;
  private final String text;
  private final String createdAt;
  private final Long userId;

  public CommentView(Comment comment) {
    this.id = comment.getId();
    this.author = comment.getAuthor();
    this.text = comment.getText();
    this.createdAt = FORMAT.format(comment.getCreatedAt());
    this.userId = comment.getUserId();
  }

  public long getId() {
    return id;
  }

  public String getAuthor() {
    return author;
  }

  public String getText() {
    return text;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  /**
   * Null when the comment is not linked to a registered user.
   */
  public Long getUserId() {
    return userId;
  }
}
