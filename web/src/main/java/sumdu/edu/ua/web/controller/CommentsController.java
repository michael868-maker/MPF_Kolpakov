package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.BusinessRuleException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CommentService;

/**
 * Comment forms on book.html. After each action -> redirect back to the book page
 * with a flash message (shown once after the redirect).
 */
@Controller
@RequestMapping("/books/{bookId}/comments")
public class CommentsController {

  private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

  private final CommentService commentService;

  public CommentsController(CommentService commentService) {
    this.commentService = commentService;
  }

  /**
   * POST /books/{bookId}/comments (text). The author is the logged-in user (Principal),
   * so the comment is linked to their account.
   */
  @PostMapping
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
      redirect.addFlashAttribute("errorKey", "error.commentInvalid");
      redirect.addFlashAttribute("errorDetail", e.getMessage());
    }
    return "redirect:/books/" + bookId;
  }

  /**
   * POST /books/{bookId}/comments/{commentId}/delete - HTML forms have only GET/POST
   */
  @PostMapping("/{commentId}/delete")
  public String delete(@PathVariable long bookId, @PathVariable long commentId, RedirectAttributes redirect) {
    try {
      Comment c = commentService.delete(bookId, commentId);
      log.info("Comment deleted: id={}, bookId={}", c.getId(), c.getBookId());
      redirect.addFlashAttribute("flashKey", "flash.commentDeleted");
    } catch (BusinessRuleException e) {
      log.warn("Comment {} of book {} not deleted: {}", commentId, bookId, e.getMessage());
      redirect.addFlashAttribute("errorKey", "error.commentTooOld");
    }
    return "redirect:/books/" + bookId;
  }
}
