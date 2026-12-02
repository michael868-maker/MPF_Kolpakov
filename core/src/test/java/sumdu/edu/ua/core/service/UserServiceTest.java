package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Lookup rules for users.
 */
class UserServiceTest {

  private final UserService service = new UserService(new FakeUsers());

  @Test
  void findsExistingUser() {
    assertEquals("student", service.findById(2).getUsername(), "User 2 is student");
  }

  @Test
  void unknownUserIsNotFound() {
    assertThrows(NotFoundException.class, () -> service.findById(99), "User 99 does not exist");
  }

  @Test
  void rejectsNonPositiveId() {
    assertThrows(ValidationException.class, () -> service.findById(0), "id 0 is invalid");
  }

  @Test
  void listsAllUsers() {
    assertEquals(2, service.findAll().size(), "Two users in the fake storage");
  }

  /** In-memory user storage. */
  static class FakeUsers implements UserRepositoryPort {
    private final List<User> data = List.of(new User(1, "admin", "ADMIN"), new User(2, "student", "USER"));

    @Override
    public User findById(long id) {
      for (User u : data) {
        if (u.getId() == id) {
          return u;
        }
      }
      return null;
    }

    @Override
    public User findByUsername(String username) {
      for (User u : data) {
        if (u.getUsername().equals(username)) {
          return u;
        }
      }
      return null;
    }

    @Override
    public List<User> findAll() {
      return data;
    }
  }
}
