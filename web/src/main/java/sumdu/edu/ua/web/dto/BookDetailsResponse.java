package sumdu.edu.ua.web.dto;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;

/**
 * GET /books/{id}: the book together with its comments.
 */
public record BookDetailsResponse(Book book, Page<Comment> comments) {
}
