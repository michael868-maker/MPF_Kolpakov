package sumdu.edu.ua.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.persistence.jpa.adapter.JpaCatalogRepositoryAdapter;
import sumdu.edu.ua.persistence.jpa.adapter.JpaCommentRepositoryAdapter;
import sumdu.edu.ua.persistence.jpa.adapter.JpaUserRepositoryAdapter;
import sumdu.edu.ua.persistence.jpa.repository.CommentJpaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JPA slice: in-memory H2, Flyway migrations V1-V3, Hibernate, Spring Data repositories and our adapters.
 * Every test runs in a transaction that is rolled back at the end.
 */
@DataJpaTest
@Import({JpaCatalogRepositoryAdapter.class, JpaCommentRepositoryAdapter.class, JpaUserRepositoryAdapter.class})
class JpaAdaptersTest {

  @Autowired
  private Flyway flyway;

  @Autowired
  private JpaCatalogRepositoryAdapter books;

  @Autowired
  private JpaCommentRepositoryAdapter comments;

  @Autowired
  private JpaUserRepositoryAdapter users;

  @Autowired
  private CommentJpaRepository commentJpa;

  @Test
  void flywayAppliedAllMigrations() {
    assertEquals(4, flyway.info().applied().length, "V1__init, V2__users, V3__seed_data, V4__security");
  }

  @Test
  void searchWithFilterSortAndPaging() {
    Page<Book> page = books.search("robert", new PageRequest(0, 10, "pubYear", false));
    assertEquals(2, page.getTotal(), "Two books by Robert C. Martin");
    assertEquals("Clean Architecture", page.getItems().get(0).getTitle(), "Newest first");
  }

  @Test
  void bookCrud() {
    Book saved = books.add("Spring in Action", "Craig Walls", 2022);
    assertNotNull(books.findById(saved.getId()), "Created");
    assertEquals("Spring in Action, 6th ed.",
        books.update(saved.getId(), "Spring in Action, 6th ed.", "Craig Walls", 2022).getTitle(), "Updated");
    assertTrue(books.delete(saved.getId()), "Deleted");
    assertNull(books.findById(saved.getId()), "Gone");
  }

  @Test
  void deletingBookCascadesToComments() {
    Book kobzar = books.search("Кобзар", new PageRequest(0, 1, "id", true)).getItems().get(0);
    long before = commentJpa.count();
    int ofBook = (int) comments.list(kobzar.getId(), null, null, new PageRequest(0, 50, "createdAt", false)).getTotal();

    books.delete(kobzar.getId());

    assertEquals(before - ofBook, commentJpa.count(), "CascadeType.ALL removed the book's comments");
  }

  @Test
  void commentIsLinkedToUserByName() {
    User student = users.findByUsername("student");
    Comment c = comments.add(1, "student", "Linked comment");
    assertEquals(student.getId(), c.getUserId(), "author 'student' -> user_id of student");

    Comment guest = comments.add(1, "Guest", "Anonymous comment");
    assertNull(guest.getUserId(), "unknown name -> no user");
  }

  @Test
  void findCommentsOfUser() {
    User student = users.findByUsername("student");
    List<Comment> list = comments.findByUserId(student.getId());
    assertEquals(2, list.size(), "student has two seeded comments");
    assertTrue(list.get(0).getCreatedAt().isAfter(list.get(1).getCreatedAt()), "newest first");
  }

  @Test
  void deleteChecksBook() {
    assertFalse(comments.delete(999, 1), "comment 1 does not belong to book 999");
    assertTrue(comments.delete(1, 1), "comment 1 belongs to book 1");
    assertNull(comments.findById(1), "deleted");
  }

  @Test
  void accountLifecycle() {
    User created = users.create("newbie", "newbie@mail.com", "$2a$10$hash", "USER", false, "code-123");
    assertFalse(created.isEnabled(), "disabled until confirmed");
    assertEquals("newbie", users.findByVerificationToken("code-123").getUsername(), "found by code");
    assertEquals("newbie", users.findByEmail("NEWBIE@mail.com").getUsername(), "email lookup ignores case");

    assertTrue(users.activate(created.getId()), "activated");
    assertTrue(users.findById(created.getId()).isEnabled(), "enabled");
    assertNull(users.findByVerificationToken("code-123"), "code is cleared");
  }

  @Test
  void seededUsersGotEmailsAndPlainDemoPasswords() {
    User admin = users.findByUsername("admin");
    assertEquals("admin@bookapp.local", admin.getEmail(), "V4 fills e-mails");
    assertEquals("{noop}admin123", admin.getPasswordHash(), "re-hashed by the app on start");
    assertTrue(admin.isEnabled(), "existing users stay enabled");
  }

  @Test
  void usersAreSortedByName() {
    assertEquals(List.of("admin", "reader", "student"),
        users.findAll().stream().map(User::getUsername).toList(), "ordered by username");
  }
}
