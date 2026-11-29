package app.db;

/**
 * One guest book entry. Jackson serializes it to
 * {"id":1,"author":"...","text":"...","createdAt":"2026-11-28T14:00:00Z"}.
 */
public record Comment(long id, String author, String text, String createdAt) {
}
