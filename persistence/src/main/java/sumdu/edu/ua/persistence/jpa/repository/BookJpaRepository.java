package sumdu.edu.ua.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sumdu.edu.ua.persistence.jpa.entity.BookEntity;

/**
 * Spring Data generates the implementation: findAll, findById, save, deleteById, count...
 * JpaSpecificationExecutor adds findAll(Specification, Pageable) for the optional search filter.
 */
public interface BookJpaRepository extends JpaRepository<BookEntity, Long>, JpaSpecificationExecutor<BookEntity> {
}
