package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.service.BookService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.form.UserCommentView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Users and their comments. Works only through core services: no SQL, no JPA here.
 */
@Controller
public class UserController {

  private final UserService userService;
  private final CommentService commentService;
  private final BookService bookService;

  public UserController(UserService userService, CommentService commentService, BookService bookService) {
    this.userService = userService;
    this.commentService = commentService;
    this.bookService = bookService;
  }

  /**
   * GET /users -> users.html
   */
  @GetMapping("/users")
  public String users(Model model) {
    model.addAttribute("users", userService.findAll());
    return "users";
  }

  /**
   * GET /users/{id}/comments -> user-comments.html
   */
  @GetMapping("/users/{id}/comments")
  public String userComments(@PathVariable long id, Model model) {
    User user = userService.findById(id);
    List<Comment> comments = commentService.getCommentsByUser(id);

    // book titles for the links (each book is loaded once)
    Map<Long, String> titles = new HashMap<>();
    List<UserCommentView> views = comments.stream()
        .map(c -> new UserCommentView(c,
            titles.computeIfAbsent(c.getBookId(), bookId -> bookService.getById(bookId).getTitle())))
        .toList();

    model.addAttribute("user", user);
    model.addAttribute("username", user.getUsername());
    model.addAttribute("comments", views);
    return "user-comments";
  }
}
