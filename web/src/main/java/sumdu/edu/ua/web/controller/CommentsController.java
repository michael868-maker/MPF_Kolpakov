package sumdu.edu.ua.web.controller;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.CommentRequest;
import sumdu.edu.ua.web.dto.CommentResponse;
import sumdu.edu.ua.web.dto.PageResponse;

/**
 * Comment routes:
 *   GET    /api/books/{id}/comments?author=&since=&page=&size=  - 200 / 404
 *   POST   /api/comments                                        - 201, {"bookId","author","text"}
 *   DELETE /api/books/{bookId}/comments/{commentId}             - 204 / 404 / 409 (older than 24h)
 */
public class CommentsController {

  private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

  private final CommentService commentService;

  public CommentsController(CommentService commentService) {
    this.commentService = commentService;
  }

  public void registerRoutes(Javalin app) {
    app.get("/api/books/{id}/comments", this::getComments);
    app.post("/api/comments", this::addComment);
    app.delete("/api/books/{bookId}/comments/{commentId}", this::deleteComment);
  }

  private void getComments(Context ctx) {
    var page = commentService.list(
        Params.pathLong(ctx, "id"),
        ctx.queryParam("author"),
        Params.queryInstant(ctx, "since"),
        Params.queryInt(ctx, "page", 0),
        Params.queryInt(ctx, "size", 20));
    ctx.json(PageResponse.from(page, CommentResponse::from));
  }

  private void addComment(Context ctx) {
    CommentRequest body = Params.body(ctx, CommentRequest.class);
    if (body.bookId() == null) {
      throw new ValidationException("bookId is required");
    }
    Comment c = commentService.add(body.bookId(), body.author(), body.text());
    log.info("Comment created: id={}, bookId={}, author='{}', length={}",
        c.getId(), c.getBookId(), c.getAuthor(), c.getText().length());
    ctx.status(201).json(CommentResponse.from(c));
  }

  private void deleteComment(Context ctx) {
    long bookId = Params.pathLong(ctx, "bookId");
    long commentId = Params.pathLong(ctx, "commentId");
    Comment c = commentService.delete(bookId, commentId);
    log.info("Comment deleted: id={}, bookId={}, author='{}'", c.getId(), c.getBookId(), c.getAuthor());
    ctx.status(204);
  }
}
