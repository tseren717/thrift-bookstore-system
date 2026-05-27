package mn.icsi486.thriftbookstore.core.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core Entity - Захиалга.
 */
public class BookOrder {

    private Long id;
    private Long bookId;
    private String buyerUsername;
    private String sellerUsername;
    private double price;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public BookOrder(Long id, Long bookId, String buyerUsername, String sellerUsername,
                     double price, OrderStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.bookId = Objects.requireNonNull(bookId, "Номын ID заавал бөглөнө");
        this.buyerUsername = requireText(buyerUsername, "Худалдан авагчийн нэр заавал бөглөнө");
        this.sellerUsername = requireText(sellerUsername, "Худалдагчийн нэр заавал бөглөнө");
        this.price = requirePositivePrice(price);
        this.status = Objects.requireNonNull(status, "Захиалгын төлөв заавал бөглөнө");
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public static BookOrder create(Long bookId, String buyerUsername, String sellerUsername, double price) {
        return new BookOrder(null, bookId, buyerUsername, sellerUsername, price,
                OrderStatus.PENDING, LocalDateTime.now());
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Энэ захиалга өмнө нь ID авсан байна");
        }
        this.id = Objects.requireNonNull(id, "ID заавал бөглөнө");
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new ValidationException("Зөвхөн хүлээгдэж буй захиалгыг баталгаажуулж болно");
        }
        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new ValidationException("Дууссан захиалгыг цуцлах боломжгүй");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public void complete() {
        if (status != OrderStatus.CONFIRMED) {
            throw new ValidationException("Зөвхөн баталгаажсан захиалгыг дуусгаж болно");
        }
        this.status = OrderStatus.COMPLETED;
    }

    // --- Getters ---

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public String getBuyerUsername() { return buyerUsername; }
    public String getSellerUsername() { return sellerUsername; }
    public double getPrice() { return price; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // --- Validation helpers ---

    private static double requirePositivePrice(double price) {
        if (price <= 0) {
            throw new ValidationException("Үнэ 0-ээс их байх ёстой");
        }
        return price;
    }

    private static String requireText(String value, String message) {
        String normalized = value == null ? null : value.trim();
        if (normalized == null || normalized.isBlank()) {
            throw new ValidationException(message);
        }
        return normalized;
    }
}
