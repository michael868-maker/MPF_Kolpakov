package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.time.Instant;
import java.util.List;

/**
 * Contract for comment storage. Implemented in the persistence module.
 */
public interface CommentRepositoryPort {

  /**
   * Saves a comment and returns it with generated id and creation time.
   */
  Comment add(long bookId, String author, String text);

  /**
   * Newest first; author (substring) and since are optional filters.
   */
  Page<Comment> list(long bookId, String author, Instant since, PageRequest request);

  /**
   * Returns the comment or null when it does not exist.
   */
  Comment findById(long commentId);

  /**
   * Returns true when a row was deleted.
   */
  boolean delete(long bookId, long commentId);

  /**
   * All comments of a registered user, newest first.
   */
  List<Comment> findByUserId(long userId);
}
