package sumdu.edu.ua.core.exception;

/**
 * The comment was created more than 24 hours ago and cannot be deleted.
 * Web layer: 400 Bad Request.
 */
public class CommentTooOldException extends BusinessRuleException {
  public CommentTooOldException(String message) {
    super(message);
  }
}
