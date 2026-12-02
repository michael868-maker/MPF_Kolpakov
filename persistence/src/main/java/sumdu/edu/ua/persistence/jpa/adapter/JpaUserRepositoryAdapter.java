package sumdu.edu.ua.persistence.jpa.adapter;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.persistence.jpa.entity.UserEntity;
import sumdu.edu.ua.persistence.jpa.repository.UserJpaRepository;

import java.util.List;

/**
 * Implements the user port with Spring Data JPA. The password is not copied into the domain model.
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
  public List<User> findAll() {
    return repo.findAllByOrderByUsernameAsc().stream().map(JpaUserRepositoryAdapter::toDomain).toList();
  }

  static User toDomain(UserEntity e) {
    return new User(e.getId(), e.getUsername(), e.getRole());
  }
}
