package sumdu.edu.ua.web.http;

/**
 * JSON body for POST /api/books/{id}/comments.
 */
public class CommentRequest {
  public String author;
  public String text;
}
