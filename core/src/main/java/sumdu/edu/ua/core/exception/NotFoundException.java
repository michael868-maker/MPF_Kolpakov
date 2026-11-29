package sumdu.edu.ua.core.exception;

/**
 * Requested entity does not exist. Web layer maps it to 404 Not Found.
 */
public class NotFoundException extends RuntimeException {

  public NotFoundException(String message) {
    super(message);
  }
}
