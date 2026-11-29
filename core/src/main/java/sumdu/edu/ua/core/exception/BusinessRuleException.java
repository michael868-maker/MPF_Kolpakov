package sumdu.edu.ua.core.exception;

/**
 * Operation conflicts with a business rule (e.g. comment older than 24 hours).
 * Web layer maps it to 409 Conflict.
 */
public class BusinessRuleException extends RuntimeException {

  public BusinessRuleException(String message) {
    super(message);
  }
}
