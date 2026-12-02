package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;

import java.util.List;

/**
 * Contract for user storage. Implemented in the persistence module.
 */
public interface UserRepositoryPort {

  /**
   * Returns the user or null when it does not exist.
   */
  User findById(long id);

  /**
   * Returns the user or null when it does not exist.
   */
  User findByUsername(String username);

  /**
   * All users ordered by username.
   */
  List<User> findAll();
}
