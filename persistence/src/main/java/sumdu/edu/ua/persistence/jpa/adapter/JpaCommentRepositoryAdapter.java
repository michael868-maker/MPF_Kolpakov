package sumdu.edu.ua.persistence.jpa.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.persistence.jpa.entity.BookEntity;
import sumdu.edu.ua.persistence.jpa.entity.CommentEntity;
import sumdu.edu.ua.persistence.jpa.entity.UserEntity;
import sumdu.edu.ua.persistence.jpa.repository.BookJpaRepository;
import sumdu.edu.ua.persistence.jpa.repository.CommentJpaRepository;
import sumdu.edu.ua.persistence.jpa.repository.UserJpaRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Implements the comment port with Spring Data JPA.
 */
@Repository
@Transactional(readOnly = true)
public class JpaCommentRepositoryAdapter implements CommentRepositoryPort {

  private final CommentJpaRepository comments;
  private final BookJpaRepository books;
  private final UserJpaRepository users;

  public JpaCommentRepositoryAdapter(CommentJpaRepository comments, BookJpaRepository books, UserJpaRepository users) {
    this.comments = comments;
    this.books = books;
    this.users = users;
  }

  /**
   * If the author name matches a registered user, the comment is linked to that user.
   */
  @Override
  @Transactional
  public Comment add(long bookId, String author, String text) {
    BookEntity book = books.getReferenceById(bookId);
    UserEntity user = users.findByUsername(author).orElse(null);
    CommentEntity entity = new CommentEntity(user, author, text);
    book.addComment(entity);
    return toDomain(comments.save(entity));
  }

  @Override
  public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
    Specification<CommentEntity> spec = (root, q, cb) -> cb.equal(root.get("book").get("id"), bookId);
    if (author != null) {
      String pattern = "%" + author.toLowerCase() + "%";
      spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.<String>get("author")), pattern));
    }
    if (since != null) {
      LocalDateTime from = LocalDateTime.ofInstant(since, ZoneId.systemDefault());
      spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"), from));
    }
    var pageable = org.springframework.data.domain.PageRequest.of(request.getPage(), request.getSize(),
        Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    var page = comments.findAll(spec, pageable);
    return new Page<>(page.getContent().stream().map(JpaCommentRepositoryAdapter::toDomain).toList(),
        request, page.getTotalElements());
  }

  @Override
  public Comment findById(long commentId) {
    return comments.findById(commentId).map(JpaCommentRepositoryAdapter::toDomain).orElse(null);
  }

  @Override
  @Transactional
  public boolean delete(long bookId, long commentId) {
    CommentEntity entity = comments.findById(commentId).orElse(null);
    if (entity == null || entity.getBook().getId() != bookId) {
      return false;
    }
    // remove from the collection too, otherwise the cascade would keep it
    entity.getBook().getComments().remove(entity);
    comments.delete(entity);
    return true;
  }

  @Override
  public List<Comment> findByUserId(long userId) {
    return comments.findByUserIdOrderByCreatedAtDesc(userId).stream()
        .map(JpaCommentRepositoryAdapter::toDomain)
        .toList();
  }

  static Comment toDomain(CommentEntity e) {
    Long userId = null;
    if (e.getUser() != null) {
      userId = e.getUser().getId();
    }
    return new Comment(e.getId(), e.getBook().getId(), e.getAuthor(), e.getText(),
        e.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant(), userId);
  }
}
