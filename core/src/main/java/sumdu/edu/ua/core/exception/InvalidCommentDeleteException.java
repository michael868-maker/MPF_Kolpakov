package sumdu.edu.ua.core.exception;

/**
 * Invalid data for deleting a comment: non-positive ids, missing or future creation date.
 * Web layer: 400 Bad Request.
 */
public class InvalidCommentDeleteException extends ValidationException {
  public InvalidCommentDeleteException(String message) {
    super(message);
  }
}
