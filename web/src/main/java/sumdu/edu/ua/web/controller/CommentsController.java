package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CommentService;

import java.security.Principal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Comments: adding from the book page and deleting through CommentService.delete(bookId, commentId, createdAt).
 * The controller contains no business rules: it passes the request data to the service.
 * Exceptions of delete(..) are not caught here - GlobalApiExceptionHandler turns them into 400/404 + JSON.
 */
@Controller
public class CommentsController {

  private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

  private final CommentService commentService;

  public CommentsController(CommentService commentService) {
    this.commentService = commentService;
  }

  /**
   * POST /books/{bookId}/comments (text). The author is the logged-in user (Principal).
   * Text errors (InvalidCommentTextException: empty, too long, forbidden words) are shown on the book page.
   */
  @PostMapping("/books/{bookId}/comments")
  public String add(@PathVariable long bookId,
                    @RequestParam(defaultValue = "") String text,
                    Principal principal,
                    RedirectAttributes redirect) {
    try {
      Comment c = commentService.add(bookId, principal.getName(), text);
      log.info("Comment created: id={}, bookId={}, author='{}', length={}",
          c.getId(), c.getBookId(), c.getAuthor(), c.getText().length());
      redirect.addFlashAttribute("flashKey", "flash.commentAdded");
    } catch (ValidationException e) {
      log.info("Comment for book {} rejected: {}", bookId, e.getMessage());
      redirect.addFlashAttribute("errorKey", "error.commentInvalid");
      redirect.addFlashAttribute("errorDetail", e.getMessage());
    }
    return "redirect:/books/" + bookId;
  }

  /**
   * POST /comments/delete (bookId, commentId, createdAt) - form on the book page.
   * Success: redirect to the book with a flash message; rule violation: 400 + JSON {"error": "..."}.
   * createdAt is an ISO-8601 instant, e.g. 2024-01-01T00:00:00Z.
   */
  @PostMapping("/comments/delete")
  public String delete(@RequestParam(defaultValue = "0") long bookId,
                       @RequestParam(defaultValue = "0") long commentId,
                       @RequestParam(required = false) Instant createdAt,
                       RedirectAttributes redirect) {
    commentService.delete(bookId, commentId, createdAt);
    log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
    redirect.addFlashAttribute("flashKey", "flash.commentDeleted");
    return "redirect:/books/" + bookId;
  }

  /**
   * POST /api/comments/delete - the same operation for Postman / curl (HTTP Basic, ADMIN), JSON answer.
   */
  @PostMapping("/api/comments/delete")
  @ResponseBody
  public Map<String, Object> deleteApi(@RequestParam(defaultValue = "0") long bookId,
                                       @RequestParam(defaultValue = "0") long commentId,
                                       @RequestParam(required = false) Instant createdAt) {
    commentService.delete(bookId, commentId, createdAt);
    log.info("Comment deleted via API: id={}, bookId={}", commentId, bookId);
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("message", "Коментар видалено");
    body.put("bookId", bookId);
    body.put("commentId", commentId);
    return body;
  }
}
