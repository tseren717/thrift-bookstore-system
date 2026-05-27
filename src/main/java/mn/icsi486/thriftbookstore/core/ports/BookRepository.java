package mn.icsi486.thriftbookstore.core.ports;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;

import java.util.List;
import java.util.Optional;

/**
 * Output Port / Repository interface - Ном.
 */
public interface BookRepository {

    Book save(Book book);

    Book update(Book book);

    void deleteById(Long id);

    Optional<Book> findById(Long id);

    List<Book> findAll();

    List<Book> findBySellerUsername(String sellerUsername);

    List<Book> findByStatus(BookStatus status);

    List<Book> findByCategory(BookCategory category);
}
