package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Business rules for comments: validation and "delete only within 24 hours".
 */
public class CommentService {

  public static final int AUTHOR_MAX = 64;
  public static final int TEXT_MAX = 1000;
  public static final Duration DELETE_WINDOW = Duration.ofHours(24);

  private final CommentRepositoryPort comments;
  private final CatalogRepositoryPort books;
  private final Clock clock;

  public CommentService(CommentRepositoryPort comments, CatalogRepositoryPort books) {
    this(comments, books, Clock.systemUTC());
  }

  /**
   * Clock is injectable so the 24-hour rule can be tested without waiting.
   */
  public CommentService(CommentRepositoryPort comments, CatalogRepositoryPort books, Clock clock) {
    this.comments = comments;
    this.books = books;
    this.clock = clock;
  }

  public Comment add(long bookId, String author, String text) {
    requireBook(bookId);
    String cleanAuthor = requireText(author, "author", AUTHOR_MAX);
    String cleanText = requireText(text, "text", TEXT_MAX);
    return comments.add(bookId, cleanAuthor, cleanText);
  }

  public Page<Comment> list(long bookId, String author, Instant since, int page, int size) {
    requireBook(bookId);
    String authorFilter = null;
    if (author != null && !author.isBlank()) {
      authorFilter = author.trim();
    }
    return comments.list(bookId, authorFilter, since, new PageRequest(page, size, "createdAt", false));
  }

  /**
   * Deletes a comment if it belongs to the book and is not older than 24 hours.
   * Returns the deleted comment (for logging).
   */
  public Comment delete(long bookId, long commentId) {
    Comment comment = comments.findById(commentId);
    if (comment == null || comment.getBookId() != bookId) {
      throw new NotFoundException("Comment " + commentId + " not found for book " + bookId);
    }
    Duration age = Duration.between(comment.getCreatedAt(), clock.instant());
    if (age.compareTo(DELETE_WINDOW) > 0) {
      throw new BusinessRuleException("Comment can be deleted only within 24 hours after creation");
    }
    comments.delete(bookId, commentId);
    return comment;
  }

  private void requireBook(long bookId) {
    if (books.findById(bookId) == null) {
      throw new NotFoundException("Book " + bookId + " not found");
    }
  }

  private String requireText(String value, String name, int max) {
    if (value == null || value.isBlank()) {
      throw new ValidationException(name + " is required");
    }
    String clean = value.trim();
    if (clean.length() > max) {
      throw new ValidationException(name + " must be at most " + max + " characters");
    }
    return clean;
  }
}
