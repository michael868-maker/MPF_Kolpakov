package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.RegistrationResult;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.PasswordHasher;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.port.VerificationMailPort;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Business rules for users: lookup, registration, e-mail confirmation, password storage.
 */
public class UserService {

  public static final String ROLE_USER = "USER";
  public static final String ROLE_ADMIN = "ADMIN";
  public static final int PASSWORD_MIN = 6;

  /** Demo passwords from the Flyway seed are stored as {noop}plain and re-hashed on start. */
  public static final String PLAIN_PREFIX = "{noop}";

  private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_.-]{3,64}");
  private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

  private final UserRepositoryPort users;
  private final PasswordHasher hasher;
  private final VerificationMailPort mail;

  public UserService(UserRepositoryPort users, PasswordHasher hasher, VerificationMailPort mail) {
    this.users = users;
    this.hasher = hasher;
    this.mail = mail;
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

  public User findByUsername(String username) {
    User user = null;
    if (username != null) {
      user = users.findByUsername(username.trim());
    }
    if (user == null) {
      throw new NotFoundException("User '" + username + "' not found");
    }
    return user;
  }

  public List<User> findAll() {
    return users.findAll();
  }

  /**
   * New account: role USER, BCrypt password, disabled until the e-mail is confirmed.
   * If the confirmation letter cannot be sent, the account is activated at once.
   */
  public RegistrationResult register(String username, String email, String password) {
    String cleanUsername = require(username, "username").trim();
    String cleanEmail = require(email, "email").trim().toLowerCase();
    if (!USERNAME.matcher(cleanUsername).matches()) {
      throw new ValidationException("username: 3-64 characters, letters, digits, '.', '_' or '-'");
    }
    if (cleanEmail.length() > 128 || !EMAIL.matcher(cleanEmail).matches()) {
      throw new ValidationException("email is not valid");
    }
    if (password == null || password.length() < PASSWORD_MIN || password.length() > 100) {
      throw new ValidationException("password must be " + PASSWORD_MIN + "-100 characters long");
    }
    if (users.findByUsername(cleanUsername) != null) {
      throw new ValidationException("username is already taken");
    }
    if (users.findByEmail(cleanEmail) != null) {
      throw new ValidationException("email is already registered");
    }

    String code = UUID.randomUUID().toString();
    User created = users.create(cleanUsername, cleanEmail, hasher.hash(password), ROLE_USER, false, code);

    boolean sent = mail.sendVerification(created, code);
    if (!sent) {
      users.activate(created.getId());
      created = users.findById(created.getId());
    }
    return new RegistrationResult(created, sent);
  }

  /**
   * /confirm?code=... - enables the account with this verification code.
   */
  public boolean confirm(String code) {
    if (code == null || code.isBlank()) {
      return false;
    }
    User user = users.findByVerificationToken(code.trim());
    if (user == null) {
      return false;
    }
    return users.activate(user.getId());
  }

  /**
   * Replaces "{noop}plain" demo passwords with BCrypt hashes. Returns how many were re-hashed.
   */
  public int rehashPlainPasswords() {
    int count = 0;
    for (User u : users.findAll()) {
      String stored = u.getPasswordHash();
      if (stored != null && stored.startsWith(PLAIN_PREFIX)) {
        users.updatePassword(u.getId(), hasher.hash(stored.substring(PLAIN_PREFIX.length())));
        count++;
      }
    }
    return count;
  }

  private String require(String value, String name) {
    if (value == null || value.isBlank()) {
      throw new ValidationException(name + " is required");
    }
    return value;
  }
}
