package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.InvalidCommentTextException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Business rules for comments. All checks happen here, before the repository port is called:
 *  - delete: positive ids, creation date present, not older than 24 hours;
 *  - add: book exists, text is not empty, not longer than 1000 characters, no forbidden words.
 * Rule violations are reported with own exceptions; the web layer turns them into HTTP answers.
 */
public class CommentService {

  public static final int AUTHOR_MAX = 64;
  public static final int TEXT_MAX = 1000;
  public static final Duration DELETE_WINDOW = Duration.ofHours(24);
  /** Allowed clock difference between the browser/client and the server. */
  public static final Duration CLOCK_SKEW = Duration.ofMinutes(5);
  public static final Set<String> FORBIDDEN_WORDS = Set.of("спам", "реклама", "казино", "spam", "casino");

  public static final String MSG_INVALID_IDS = "Некоректний ідентифікатор книги або коментаря";
  public static final String MSG_NO_CREATED_AT = "Не вказано дату створення коментаря";
  public static final String MSG_FUTURE_CREATED_AT = "Дата створення коментаря не може бути в майбутньому";
  public static final String MSG_TOO_OLD = "Коментар створено більше ніж 24 години тому і не може бути видалений";

  private final CommentRepositoryPort repo;
  private final CatalogRepositoryPort books;
  private final Clock clock;

  /**
   * Only the comment port (as in the lab example); the existence of the book is not checked in add().
   */
  public CommentService(CommentRepositoryPort repo) {
    this(repo, null, Clock.systemUTC());
  }

  public CommentService(CommentRepositoryPort repo, CatalogRepositoryPort books) {
    this(repo, books, Clock.systemUTC());
  }

  /**
   * Clock is injectable so the 24-hour rule can be tested without waiting.
   */
  public CommentService(CommentRepositoryPort repo, CatalogRepositoryPort books, Clock clock) {
    this.repo = repo;
    this.books = books;
    this.clock = clock;
  }

  // ---------------------------------------------------------------- delete

  /**
   * Deletes a comment. First all checks, then (only if they pass) the repository call.
   *
   * @throws InvalidCommentDeleteException ids are not positive, createdAt is missing or in the future
   * @throws CommentTooOldException        the comment is older than 24 hours
   * @throws CommentNotFoundException      no such comment in this book
   */
  public void delete(long bookId, long commentId, Instant createdAt) {
    if (bookId <= 0 || commentId <= 0) {
      throw new InvalidCommentDeleteException(MSG_INVALID_IDS);
    }
    if (createdAt == null) {
      throw new InvalidCommentDeleteException(MSG_NO_CREATED_AT);
    }
    Instant now = clock.instant();
    if (createdAt.isAfter(now.plus(CLOCK_SKEW))) {
      throw new InvalidCommentDeleteException(MSG_FUTURE_CREATED_AT);
    }
    if (Duration.between(createdAt, now).compareTo(DELETE_WINDOW) > 0) {
      throw new CommentTooOldException(MSG_TOO_OLD);
    }
    if (!repo.delete(bookId, commentId)) {
      throw new CommentNotFoundException(bookId, commentId);
    }
  }

  // ---------------------------------------------------------------- add

  /**
   * Adds a comment (+20%: text rules with an own exception).
   *
   * @throws BookNotFoundException       the book does not exist
   * @throws InvalidCommentTextException empty / too long text or forbidden words
   */
  public Comment add(long bookId, String author, String text) {
    requireBook(bookId);
    String cleanAuthor = requireAuthor(author);
    String cleanText = validateText(text);
    return repo.add(bookId, cleanAuthor, cleanText);
  }

  /**
   * Text rules, public so that forms can check the text before saving.
   */
  public String validateText(String text) {
    if (text == null || text.isBlank()) {
      throw new InvalidCommentTextException("Текст коментаря не може бути порожнім");
    }
    String clean = text.trim();
    if (clean.length() > TEXT_MAX) {
      throw new InvalidCommentTextException(
          "Текст коментаря довший за " + TEXT_MAX + " символів (" + clean.length() + ")");
    }
    String lower = clean.toLowerCase(Locale.ROOT);
    for (String word : FORBIDDEN_WORDS) {
      if (Pattern.compile("(?U)\\b" + Pattern.quote(word) + "\\b").matcher(lower).find()) {
        throw new InvalidCommentTextException("Коментар містить заборонене слово: " + word);
      }
    }
    return clean;
  }

  // ---------------------------------------------------------------- read

  public Page<Comment> list(long bookId, String author, Instant since, int page, int size) {
    requireBook(bookId);
    String authorFilter = null;
    if (author != null && !author.isBlank()) {
      authorFilter = author.trim();
    }
    return repo.list(bookId, authorFilter, since, new PageRequest(page, size, "createdAt", false));
  }

  /**
   * Comments written by a registered user (for the user's page).
   */
  public List<Comment> getCommentsByUser(long userId) {
    if (userId <= 0) {
      throw new ValidationException("user id must be a positive number");
    }
    return repo.findByUserId(userId);
  }

  private void requireBook(long bookId) {
    if (bookId <= 0) {
      throw new ValidationException("book id must be a positive number");
    }
    if (books != null && books.findById(bookId) == null) {
      throw new BookNotFoundException(bookId);
    }
  }

  private String requireAuthor(String author) {
    if (author == null || author.isBlank()) {
      throw new ValidationException("author is required");
    }
    String clean = author.trim();
    if (clean.length() > AUTHOR_MAX) {
      throw new ValidationException("author must be at most " + AUTHOR_MAX + " characters");
    }
    return clean;
  }
}
