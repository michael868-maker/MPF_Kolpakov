package sumdu.edu.ua.persistence.jpa.adapter;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.persistence.jpa.entity.UserEntity;
import sumdu.edu.ua.persistence.jpa.repository.UserJpaRepository;

import java.util.List;

/**
 * Implements the user port with Spring Data JPA.
 */
@Repository
@Transactional(readOnly = true)
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

  private final UserJpaRepository repo;

  public JpaUserRepositoryAdapter(UserJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public User findById(long id) {
    return repo.findById(id).map(JpaUserRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  public User findByUsername(String username) {
    return repo.findByUsername(username).map(JpaUserRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  public User findByEmail(String email) {
    return repo.findByEmailIgnoreCase(email).map(JpaUserRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  public User findByVerificationToken(String token) {
    return repo.findByVerificationToken(token).map(JpaUserRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  public List<User> findAll() {
    return repo.findAllByOrderByUsernameAsc().stream().map(JpaUserRepositoryAdapter::toDomain).toList();
  }

  @Override
  @Transactional
  public User create(String username, String email, String passwordHash, String role, boolean enabled,
                     String verificationToken) {
    return toDomain(repo.save(new UserEntity(username, email, passwordHash, role, enabled, verificationToken)));
  }

  /**
   * Dirty checking: the changed fields are written at commit.
   */
  @Override
  @Transactional
  public boolean activate(long id) {
    UserEntity entity = repo.findById(id).orElse(null);
    if (entity == null) {
      return false;
    }
    entity.setEnabled(true);
    entity.setVerificationToken(null);
    return true;
  }

  @Override
  @Transactional
  public void updatePassword(long id, String passwordHash) {
    repo.findById(id).ifPresent(entity -> entity.setPassword(passwordHash));
  }

  static User toDomain(UserEntity e) {
    return new User(e.getId(), e.getUsername(), e.getEmail(), e.getRole(), e.getPassword(), e.isEnabled());
  }
}
