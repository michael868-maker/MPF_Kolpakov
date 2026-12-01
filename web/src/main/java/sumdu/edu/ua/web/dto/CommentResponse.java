package sumdu.edu.ua.web.dto;

import sumdu.edu.ua.core.domain.Comment;

/**
 * Comment as JSON; createdAt is an ISO-8601 string.
 */
public record CommentResponse(long id, long bookId, String author, String text, String createdAt) {

  public static CommentResponse from(Comment c) {
    return new CommentResponse(c.getId(), c.getBookId(), c.getAuthor(), c.getText(),
        c.getCreatedAt().toString());
  }
}
