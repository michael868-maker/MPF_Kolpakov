package sumdu.edu.ua.web.dto;

/**
 * JSON body for POST /comments: {"bookId":1,"author":"Student","text":"Interesting book"}.
 */
public record CommentRequest(Long bookId, String author, String text) {
}
