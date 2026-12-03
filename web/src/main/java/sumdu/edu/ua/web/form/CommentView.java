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
  private final String createdAtIso;
  private final Long userId;

  public CommentView(Comment comment) {
    this.id = comment.getId();
    this.author = comment.getAuthor();
    this.text = comment.getText();
    this.createdAt = FORMAT.format(comment.getCreatedAt());
    this.createdAtIso = comment.getCreatedAt().toString();   // e.g. 2026-12-03T10:15:30Z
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
   * ISO-8601 instant for the hidden createdAt field of the delete form.
   */
  public String getCreatedAtIso() {
    return createdAtIso;
  }

  /**
   * Null when the comment is not linked to a registered user.
   */
  public Long getUserId() {
    return userId;
  }
}
