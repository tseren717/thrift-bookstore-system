package mn.icsi486.thriftbookstore.core.ports;

import mn.icsi486.thriftbookstore.core.domain.BookOrder;

import java.util.List;
import java.util.Optional;

/**
 * Output Port / Repository interface - Захиалга.
 */
public interface OrderRepository {

    BookOrder save(BookOrder order);

    BookOrder update(BookOrder order);

    Optional<BookOrder> findById(Long id);

    List<BookOrder> findByBuyerUsername(String buyerUsername);

    List<BookOrder> findBySellerUsername(String sellerUsername);

    List<BookOrder> findAll();
}
