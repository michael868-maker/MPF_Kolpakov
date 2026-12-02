package sumdu.edu.ua.persistence.jpa.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Table "books". One book has many comments (One-To-Many, bidirectional).
 */
@Entity
@Table(name = "books")
public class BookEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 255)
  private String title;

  @Column(nullable = false, length = 255)
  private String author;

  @Column(name = "pub_year", nullable = false)
  private int pubYear;

  /**
   * Owner of the relation is CommentEntity.book (mappedBy).
   * CascadeType.ALL + orphanRemoval: comments are saved and deleted together with the book.
   * LAZY: comments are not loaded until they are accessed.
   */
  @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  @OrderBy("createdAt DESC")
  private List<CommentEntity> comments = new ArrayList<>();

  protected BookEntity() {
    // required by JPA
  }

  public BookEntity(String title, String author, int pubYear) {
    this.title = title;
    this.author = author;
    this.pubYear = pubYear;
  }

  /**
   * Keeps both sides of the bidirectional relation in sync.
   */
  public void addComment(CommentEntity comment) {
    comments.add(comment);
    comment.setBook(this);
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public int getPubYear() {
    return pubYear;
  }

  public void setPubYear(int pubYear) {
    this.pubYear = pubYear;
  }

  public List<CommentEntity> getComments() {
    return comments;
  }
}
