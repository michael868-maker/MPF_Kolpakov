package sumdu.edu.ua.core.exception;

/**
 * Input data breaks a validation rule. Web layer maps it to 400 Bad Request.
 */
public class ValidationException extends RuntimeException {

  public ValidationException(String message) {
    super(message);
  }
}
