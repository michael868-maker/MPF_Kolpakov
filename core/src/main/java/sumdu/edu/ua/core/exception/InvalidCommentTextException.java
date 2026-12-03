package sumdu.edu.ua.core.exception;

/**
 * Comment text breaks a rule: empty, longer than allowed or contains forbidden words.
 * Web layer: 400 Bad Request (JSON) or an error message on the page (HTML).
 */
public class InvalidCommentTextException extends ValidationException {
  public InvalidCommentTextException(String message) {
    super(message);
  }
}
