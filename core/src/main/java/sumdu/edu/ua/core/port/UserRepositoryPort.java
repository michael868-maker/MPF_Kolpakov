package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;

import java.util.List;

/**
 * Contract for user storage. Implemented in the persistence module.
 * Methods returning User return null when nothing is found.
 */
public interface UserRepositoryPort {

  User findById(long id);

  User findByUsername(String username);

  User findByEmail(String email);

  User findByVerificationToken(String token);

  /**
   * All users ordered by username.
   */
  List<User> findAll();

  User create(String username, String email, String passwordHash, String role, boolean enabled,
              String verificationToken);

  /**
   * Enables the account and clears its verification token. Returns false for an unknown id.
   */
  boolean activate(long id);

  void updatePassword(long id, String passwordHash);
}
