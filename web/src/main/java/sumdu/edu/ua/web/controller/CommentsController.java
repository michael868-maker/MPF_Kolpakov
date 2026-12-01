package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.CommentRequest;

import java.time.Instant;

/**
 * Comments (replaces the comment part of BooksServlet / BooksApiServlet).
 */
@RestController
@RequestMapping("/comments")
public class CommentsController {

  private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

  private final CommentService commentService;

  public CommentsController(CommentService commentService) {
    this.commentService = commentService;
  }

  /**
   * GET /comments?bookId=1&author=&since=2026-12-01T00:00:00Z&page=&size=
   */
  @GetMapping
  public Page<Comment> getComments(@RequestParam long bookId,
                                   @RequestParam(required = false) String author,
                                   @RequestParam(required = false) Instant since,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size) {
    return commentService.list(bookId, author, since, page, size);
  }

  /**
   * POST /comments - add a comment, 201 Created + the saved comment.
   */
  @PostMapping
  public ResponseEntity<Comment> addComment(@RequestBody CommentRequest request) {
    if (request.bookId() == null) {
      throw new ValidationException("bookId is required");
    }
    Comment c = commentService.add(request.bookId(), request.author(), request.text());
    log.info("Comment created: id={}, bookId={}, author='{}', length={}",
        c.getId(), c.getBookId(), c.getAuthor(), c.getText().length());
    return ResponseEntity.status(HttpStatus.CREATED).body(c);
  }

  /**
   * DELETE /comments/{commentId}?bookId=1 - 204; 404 not found; 409 older than 24 hours.
   */
  @DeleteMapping("/{commentId}")
  public ResponseEntity<Void> deleteComment(@PathVariable long commentId, @RequestParam long bookId) {
    Comment c = commentService.delete(bookId, commentId);
    log.info("Comment deleted: id={}, bookId={}, author='{}'", c.getId(), c.getBookId(), c.getAuthor());
    return ResponseEntity.noContent().build();
  }
}
