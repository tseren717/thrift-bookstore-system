package mn.icsi486.thriftbookstore.infrastructure.repositories;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;
import mn.icsi486.thriftbookstore.core.ports.BookRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Book save(Book book) {
        Long id = sequence.getAndIncrement();
        book.assignId(id);
        store.put(id, book);
        return book;
    }

    @Override
    public Book update(Book book) {
        store.put(book.getId(), book);
        return book;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Book> findBySellerUsername(String sellerUsername) {
        return store.values().stream()
                .filter(b -> b.getSellerUsername().equals(sellerUsername))
                .toList();
    }

    @Override
    public List<Book> findByStatus(BookStatus status) {
        return store.values().stream()
                .filter(b -> b.getStatus() == status)
                .toList();
    }

    @Override
    public List<Book> findByCategory(BookCategory category) {
        return store.values().stream()
                .filter(b -> b.getCategory() == category)
                .toList();
    }
}
