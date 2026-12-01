package sumdu.edu.ua.web.dto;

/**
 * JSON body for POST /api/books.
 */
public record BookRequest(String title, String author, Integer pubYear) {
}
