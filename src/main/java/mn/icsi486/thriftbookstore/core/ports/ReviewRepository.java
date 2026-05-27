package mn.icsi486.thriftbookstore.core.ports;

import mn.icsi486.thriftbookstore.core.domain.BookReview;

import java.util.List;

/**
 * Output Port / Repository interface - Сэтгэгдэл.
 */
public interface ReviewRepository {

    BookReview save(BookReview review);

    List<BookReview> findByBookId(Long bookId);

    List<BookReview> findAll();
}
