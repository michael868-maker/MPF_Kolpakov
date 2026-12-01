package sumdu.edu.ua.web.dto;

/**
 * JSON body for POST /books and PUT /books/{id}: {"title":"...","author":"...","pubYear":2024}.
 */
public record BookRequest(String title, String author, Integer pubYear) {
}
