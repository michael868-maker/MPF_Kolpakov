package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.List;

/**
 * Business rules for users: lookup with id validation and 404 for unknown users.
 */
public class UserService {

  private final UserRepositoryPort users;

  public UserService(UserRepositoryPort users) {
    this.users = users;
  }

  public User findById(long id) {
    if (id <= 0) {
      throw new ValidationException("user id must be a positive number");
    }
    User user = users.findById(id);
    if (user == null) {
      throw new NotFoundException("User " + id + " not found");
    }
    return user;
  }

  public List<User> findAll() {
    return users.findAll();
  }
}
