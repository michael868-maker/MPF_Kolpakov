package sumdu.edu.ua.web.dto;

import sumdu.edu.ua.core.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Page of results as JSON.
 */
public record PageResponse<T>(List<T> items, int page, int size, long total, int totalPages) {

  public static <S, T> PageResponse<T> from(Page<S> page, Function<S, T> mapper) {
    return new PageResponse<>(
        page.getItems().stream().map(mapper).toList(),
        page.getPage(),
        page.getSize(),
        page.getTotal(),
        page.getTotalPages());
  }
}
