package sumdu.edu.ua.core.domain;

/**
 * Registered user. passwordHash is a BCrypt hash (never a plain password);
 * enabled = false until the e-mail address is confirmed.
 */
public class User {

  private final long id;
  private final String username;
  private final String email;
  private final String role;
  private final String passwordHash;
  private final boolean enabled;

  public User(long id, String username, String role) {
    this(id, username, null, role, null, true);
  }

  public User(long id, String username, String email, String role, String passwordHash, boolean enabled) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.role = role;
    this.passwordHash = passwordHash;
    this.enabled = enabled;
  }

  public long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public String getRole() {
    return role;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public boolean isEnabled() {
    return enabled;
  }
}
