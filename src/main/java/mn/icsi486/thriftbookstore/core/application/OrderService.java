package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookOrder;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;
import mn.icsi486.thriftbookstore.core.domain.NotFoundException;
import mn.icsi486.thriftbookstore.core.domain.ValidationException;
import mn.icsi486.thriftbookstore.core.ports.BookRepository;
import mn.icsi486.thriftbookstore.core.ports.OrderRepository;

import java.util.List;

/**
 * Use case / application service layer - Захиалга.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }

    public OrderDto createOrder(Long bookId, String buyerUsername) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Ном олдсонгүй. ID=" + bookId));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new ValidationException("Энэ ном одоогоор худалдаалагдах боломжгүй");
        }

        if (book.getSellerUsername().equals(buyerUsername)) {
            throw new ValidationException("Өөрийн номыг худалдаж авах боломжгүй");
        }

        book.markAsReserved();
        bookRepository.update(book);

        BookOrder order = BookOrder.create(bookId, buyerUsername, book.getSellerUsername(), book.getPrice());
        BookOrder saved = orderRepository.save(order);
        return OrderDto.from(saved);
    }

    public OrderDto confirmOrder(Long orderId) {
        BookOrder order = loadOrder(orderId);
        order.confirm();
        orderRepository.update(order);

        // Номыг зарагдсан болгох
        Book book = bookRepository.findById(order.getBookId())
                .orElseThrow(() -> new NotFoundException("Ном олдсонгүй"));
        book.markAsSold();
        bookRepository.update(book);

        return OrderDto.from(order);
    }

    public OrderDto cancelOrder(Long orderId) {
        BookOrder order = loadOrder(orderId);
        order.cancel();
        orderRepository.update(order);

        // Номыг дахин бэлэн болгох
        bookRepository.findById(order.getBookId()).ifPresent(book -> {
            if (book.getStatus() == BookStatus.RESERVED || book.getStatus() == BookStatus.SOLD) {
                book.markAsAvailable();
                bookRepository.update(book);
            }
        });

        return OrderDto.from(order);
    }

    public OrderDto completeOrder(Long orderId) {
        BookOrder order = loadOrder(orderId);
        order.complete();
        orderRepository.update(order);
        return OrderDto.from(order);
    }

    public OrderDto getOrderById(Long id) {
        return OrderDto.from(loadOrder(id));
    }

    public List<OrderDto> listByBuyer(String buyerUsername) {
        return orderRepository.findByBuyerUsername(buyerUsername).stream()
                .map(OrderDto::from)
                .toList();
    }

    public List<OrderDto> listBySeller(String sellerUsername) {
        return orderRepository.findBySellerUsername(sellerUsername).stream()
                .map(OrderDto::from)
                .toList();
    }

    public List<OrderDto> listAll() {
        return orderRepository.findAll().stream()
                .map(OrderDto::from)
                .toList();
    }

    private BookOrder loadOrder(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Захиалгын ID заавал бөглөнө");
        }
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Захиалга олдсонгүй. ID=" + id));
    }
}
