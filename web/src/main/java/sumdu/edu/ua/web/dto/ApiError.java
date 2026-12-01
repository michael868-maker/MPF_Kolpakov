package sumdu.edu.ua.web.dto;

/**
 * Unified error body: {"timestamp","status","error","message","path"}.
 */
public record ApiError(String timestamp, int status, String error, String message, String path) {
}
