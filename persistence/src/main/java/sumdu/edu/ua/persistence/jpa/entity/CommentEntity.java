package sumdu.edu.ua.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Table "comments". Many comments belong to one book and (optionally) to one user (Many-To-One).
 * This side owns both relations: it holds the foreign keys book_id and user_id.
 */
@Entity
@Table(name = "comments")
public class CommentEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_id", nullable = false)
  private BookEntity book;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private UserEntity user;

  @Column(nullable = false, length = 64)
  private String author;

  @Column(nullable = false, length = 1000)
  private String text;

  /**
   * Local server time, like current_timestamp in the migrations.
   */
  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  protected CommentEntity() {
    // required by JPA
  }

  public CommentEntity(UserEntity user, String author, String text) {
    this.user = user;
    this.author = author;
    this.text = text;
  }

  @PrePersist
  void onCreate() {
    if (createdAt == null) {
      createdAt = LocalDateTime.now();
    }
  }

  public Long getId() {
    return id;
  }

  public BookEntity getBook() {
    return book;
  }

  public void setBook(BookEntity book) {
    this.book = book;
  }

  public UserEntity getUser() {
    return user;
  }

  public String getAuthor() {
    return author;
  }

  public String getText() {
    return text;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
