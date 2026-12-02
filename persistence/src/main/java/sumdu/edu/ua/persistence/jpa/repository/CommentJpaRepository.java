package sumdu.edu.ua.persistence.jpa.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sumdu.edu.ua.persistence.jpa.entity.CommentEntity;

import java.util.List;

public interface CommentJpaRepository extends JpaRepository<CommentEntity, Long>, JpaSpecificationExecutor<CommentEntity> {

  /**
   * Derived query by the "user.id" path: ... where c.user.id = ?1 order by c.createdAt desc.
   * @EntityGraph fetches book and user in the same SELECT (no N+1 for the LAZY relations).
   */
  @EntityGraph(attributePaths = {"book", "user"})
  List<CommentEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
