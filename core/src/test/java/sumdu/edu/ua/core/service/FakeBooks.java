package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * In-memory catalog for BookServiceTest (a hand-written fake instead of a mock).
 */
class FakeBooks implements CatalogRepositoryPort {

    private final Map<Long, Book> data = new HashMap<>();

    void save(Book b) {
        data.put(b.getId(), b);
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        return new Page<>(new ArrayList<>(data.values()), request, data.size());
    }

    @Override
    public Book findById(long id) {
        return data.get(id);
    }

    @Override
    public Book add(String title, String author, int pubYear) {
        Book b = new Book(data.size() + 1, title, author, pubYear);
        save(b);
        return b;
    }

    @Override
    public Book update(long id, String title, String author, int pubYear) {
        if (!data.containsKey(id)) {
            return null;
        }
        Book b = new Book(id, title, author, pubYear);
        save(b);
        return b;
    }

    @Override
    public boolean delete(long id) {
        return data.remove(id) != null;
    }
}