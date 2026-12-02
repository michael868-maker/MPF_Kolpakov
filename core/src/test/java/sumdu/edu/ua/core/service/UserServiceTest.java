package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.RegistrationResult;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lookup, registration, confirmation and password re-hashing rules.
 */
class UserServiceTest {

  private FakeUsers users;
  private boolean mailWorks;
  private String lastCode;
  private UserService service;

  @BeforeEach
  void setUp() {
    users = new FakeUsers();
    users.create("admin", "admin@bookapp.local", "{noop}admin123", "ADMIN", true, null);
    users.create("student", "student@bookapp.local", "{noop}student123", "USER", true, null);
    mailWorks = true;
    // fake hasher: "hash(x)"; fake mail: remembers the code
    service = new UserService(users, raw -> "hash(" + raw + ")", (user, code) -> {
      lastCode = code;
      return mailWorks;
    });
  }

  @Test
  void findsExistingUser() {
    assertEquals("student", service.findById(2).getUsername(), "User 2 is student");
    assertEquals(2, service.findByUsername("student").getId(), "lookup by name");
  }

  @Test
  void unknownUserIsNotFound() {
    assertThrows(NotFoundException.class, () -> service.findById(99), "User 99 does not exist");
    assertThrows(NotFoundException.class, () -> service.findByUsername("ghost"), "ghost does not exist");
  }

  @Test
  void rejectsNonPositiveId() {
    assertThrows(ValidationException.class, () -> service.findById(0), "id 0 is invalid");
  }

  @Test
  void registrationCreatesDisabledUserAndSendsCode() {
    RegistrationResult r = service.register("newbie", "New@Mail.com", "secret123");

    assertTrue(r.isConfirmationSent(), "letter sent");
    assertFalse(r.getUser().isEnabled(), "disabled until confirmed");
    assertEquals("USER", r.getUser().getRole(), "default role");
    assertEquals("hash(secret123)", r.getUser().getPasswordHash(), "password is hashed");
    assertEquals("new@mail.com", r.getUser().getEmail(), "email normalized");

    assertTrue(service.confirm(lastCode), "code from the letter confirms the account");
    assertTrue(users.findByUsername("newbie").isEnabled(), "enabled after confirmation");
    assertFalse(service.confirm(lastCode), "code works only once");
  }

  @Test
  void withoutMailAccountIsActivatedImmediately() {
    mailWorks = false;
    RegistrationResult r = service.register("offline", "offline@mail.com", "secret123");
    assertFalse(r.isConfirmationSent(), "no letter");
    assertTrue(r.getUser().isEnabled(), "activated at once");
  }

  @Test
  void registrationValidation() {
    assertThrows(ValidationException.class, () -> service.register("student", "x@mail.com", "secret123"),
        "username taken");
    assertThrows(ValidationException.class, () -> service.register("other", "STUDENT@bookapp.local", "secret123"),
        "email taken (case-insensitive)");
    assertThrows(ValidationException.class, () -> service.register("ab", "a@mail.com", "secret123"),
        "username too short");
    assertThrows(ValidationException.class, () -> service.register("valid", "not-an-email", "secret123"),
        "bad email");
    assertThrows(ValidationException.class, () -> service.register("valid", "v@mail.com", "123"),
        "password too short");
  }

  @Test
  void unknownCodeIsRejected() {
    assertFalse(service.confirm("nope"), "unknown code");
    assertFalse(service.confirm(" "), "blank code");
  }

  @Test
  void plainDemoPasswordsAreRehashed() {
    assertEquals(2, service.rehashPlainPasswords(), "two {noop} passwords");
    assertEquals("hash(admin123)", users.findByUsername("admin").getPasswordHash(), "re-hashed");
    assertEquals(0, service.rehashPlainPasswords(), "second run changes nothing");
  }

  /** In-memory user storage. */
  static class FakeUsers implements UserRepositoryPort {
    private final List<User> data = new ArrayList<>();
    private final List<String> tokens = new ArrayList<>();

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
    public User findByEmail(String email) {
      for (User u : data) {
        if (u.getEmail().equalsIgnoreCase(email)) {
          return u;
        }
      }
      return null;
    }

    @Override
    public User findByVerificationToken(String token) {
      int i = tokens.indexOf(token);
      if (i < 0) {
        return null;
      }
      return data.get(i);
    }

    @Override
    public List<User> findAll() {
      return data;
    }

    @Override
    public User create(String username, String email, String passwordHash, String role, boolean enabled,
                       String verificationToken) {
      User u = new User(data.size() + 1, username, email, role, passwordHash, enabled);
      data.add(u);
      tokens.add(verificationToken);
      return u;
    }

    @Override
    public boolean activate(long id) {
      User u = findById(id);
      if (u == null) {
        return false;
      }
      int i = data.indexOf(u);
      data.set(i, new User(u.getId(), u.getUsername(), u.getEmail(), u.getRole(), u.getPasswordHash(), true));
      tokens.set(i, null);
      return true;
    }

    @Override
    public void updatePassword(long id, String passwordHash) {
      User u = findById(id);
      int i = data.indexOf(u);
      data.set(i, new User(u.getId(), u.getUsername(), u.getEmail(), u.getRole(), passwordHash, u.isEnabled()));
    }
  }
}
