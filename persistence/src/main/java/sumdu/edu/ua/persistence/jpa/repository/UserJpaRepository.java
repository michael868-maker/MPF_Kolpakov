package sumdu.edu.ua.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sumdu.edu.ua.persistence.jpa.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

  // derived query: select u from UserEntity u where u.username = ?1
  Optional<UserEntity> findByUsername(String username);

  Optional<UserEntity> findByEmailIgnoreCase(String email);

  Optional<UserEntity> findByVerificationToken(String verificationToken);

  List<UserEntity> findAllByOrderByUsernameAsc();
}
