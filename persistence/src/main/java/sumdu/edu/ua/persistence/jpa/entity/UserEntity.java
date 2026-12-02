package sumdu.edu.ua.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Table "users". One user writes many comments (One-To-Many, bidirectional).
 * password is a BCrypt hash; enabled = false until the e-mail is confirmed.
 */
@Entity
@Table(name = "users")
public class UserEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 64)
  private String username;

  @Column(nullable = false, length = 255)
  private String password;

  @Column(nullable = false, unique = true, length = 128)
  private String email;

  @Column(nullable = false, length = 32)
  private String role;

  @Column(nullable = false)
  private boolean enabled;

  @Column(name = "verification_token", length = 64)
  private String verificationToken;

  /**
   * No cascade: deleting a user must not delete comments (DB sets user_id to NULL).
   */
  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
  private List<CommentEntity> comments = new ArrayList<>();

  protected UserEntity() {
    // required by JPA
  }

  public UserEntity(String username, String email, String password, String role,
                    boolean enabled, String verificationToken) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.role = role;
    this.enabled = enabled;
    this.verificationToken = verificationToken;
  }

  public Long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getEmail() {
    return email;
  }

  public String getRole() {
    return role;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getVerificationToken() {
    return verificationToken;
  }

  public void setVerificationToken(String verificationToken) {
    this.verificationToken = verificationToken;
  }

  public List<CommentEntity> getComments() {
    return comments;
  }
}
