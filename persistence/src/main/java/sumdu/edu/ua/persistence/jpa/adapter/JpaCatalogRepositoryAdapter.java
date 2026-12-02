package sumdu.edu.ua.persistence.jpa.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.persistence.jpa.entity.BookEntity;
import sumdu.edu.ua.persistence.jpa.repository.BookJpaRepository;

/**
 * Implements the core port with Spring Data JPA: no SQL here, Hibernate generates it.
 * Class-level @Transactional(readOnly = true): every method runs in a transaction;
 * writing methods override it with @Transactional.
 */
@Repository
@Transactional(readOnly = true)
public class JpaCatalogRepositoryAdapter implements CatalogRepositoryPort {

  private final BookJpaRepository repo;

  public JpaCatalogRepositoryAdapter(BookJpaRepository repo) {
    this.repo = repo;
  }

  @Override
  public Page<Book> search(String query, PageRequest request) {
    Specification<BookEntity> spec = Specification.where(null);
    if (query != null) {
      String pattern = "%" + query.toLowerCase() + "%";
      spec = (root, cq, cb) -> cb.or(
          cb.like(cb.lower(root.<String>get("title")), pattern),
          cb.like(cb.lower(root.<String>get("author")), pattern));
    }
    var pageable = org.springframework.data.domain.PageRequest.of(
        request.getPage(), request.getSize(), sort(request));
    var page = repo.findAll(spec, pageable);
    return new Page<>(page.getContent().stream().map(JpaCatalogRepositoryAdapter::toDomain).toList(),
        request, page.getTotalElements());
  }

  @Override
  public Book findById(long id) {
    return repo.findById(id).map(JpaCatalogRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  @Transactional
  public Book add(String title, String author, int pubYear) {
    return toDomain(repo.save(new BookEntity(title, author, pubYear)));
  }

  /**
   * Dirty checking: changes of a managed entity are flushed to the DB at commit, no explicit save().
   */
  @Override
  @Transactional
  public Book update(long id, String title, String author, int pubYear) {
    BookEntity entity = repo.findById(id).orElse(null);
    if (entity == null) {
      return null;
    }
    entity.setTitle(title);
    entity.setAuthor(author);
    entity.setPubYear(pubYear);
    return toDomain(entity);
  }

  /**
   * CascadeType.ALL / orphanRemoval on BookEntity.comments removes the book's comments too.
   */
  @Override
  @Transactional
  public boolean delete(long id) {
    BookEntity entity = repo.findById(id).orElse(null);
    if (entity == null) {
      return false;
    }
    repo.delete(entity);
    return true;
  }

  /**
   * Validated sort field (core) -> entity property; string fields are sorted case-insensitively.
   */
  private Sort sort(PageRequest request) {
    String property = "id";
    boolean ignoreCase = false;
    if ("title".equals(request.getSortField())) {
      property = "title";
      ignoreCase = true;
    } else if ("author".equals(request.getSortField())) {
      property = "author";
      ignoreCase = true;
    } else if ("pubYear".equals(request.getSortField())) {
      property = "pubYear";
    }
    Sort.Direction direction = Sort.Direction.DESC;
    if (request.isAscending()) {
      direction = Sort.Direction.ASC;
    }
    Sort.Order order = new Sort.Order(direction, property);
    if (ignoreCase) {
      order = order.ignoreCase();
    }
    return Sort.by(order, Sort.Order.asc("id"));
  }

  static Book toDomain(BookEntity e) {
    return new Book(e.getId(), e.getTitle(), e.getAuthor(), e.getPubYear());
  }
}
