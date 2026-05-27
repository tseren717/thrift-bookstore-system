package mn.icsi486.thriftbookstore.core.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core Entity - Ном.
 * Swing, JDBC зэрэг техникийн давхаргын импорт энд байхгүй.
 */
public class Book {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private double price;
    private String description;
    private BookCondition condition;
    private BookCategory category;
    private BookStatus status;
    private String imagePath;
    private String sellerUsername;
    private LocalDateTime createdAt;

    public Book(Long id, String title, String author, String isbn, double price,
                String description, BookCondition condition, BookCategory category,
                BookStatus status, String imagePath, String sellerUsername, LocalDateTime createdAt) {
        this.id = id;
        this.title = requireText(title, "Номын нэр заавал бөглөнө");
        this.author = requireText(author, "Зохиолчийн нэр заавал бөглөнө");
        this.isbn = normalize(isbn);
        this.price = requirePositivePrice(price);
        this.description = normalize(description);
        this.condition = Objects.requireNonNull(condition, "Номын нөхцөл заавал бөглөнө");
        this.category = Objects.requireNonNull(category, "Ангилал заавал бөглөнө");
        this.status = Objects.requireNonNull(status, "Төлөв заавал бөглөнө");
        this.imagePath = normalize(imagePath);
        this.sellerUsername = requireText(sellerUsername, "Худалдагчийн нэр заавал бөглөнө");
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public static Book newListing(String title, String author, String isbn, double price,
                                  String description, BookCondition condition,
                                  BookCategory category, String sellerUsername) {
        return new Book(null, title, author, isbn, price, description,
                condition, category, BookStatus.AVAILABLE, null, sellerUsername, LocalDateTime.now());
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Энэ ном өмнө нь ID авсан байна");
        }
        this.id = Objects.requireNonNull(id, "ID заавал бөглөнө");
    }

    public void updateDetails(String title, String author, String isbn, double price,
                              String description, BookCondition condition, BookCategory category) {
        this.title = requireText(title, "Номын нэр заавал бөглөнө");
        this.author = requireText(author, "Зохиолчийн нэр заавал бөглөнө");
        this.isbn = normalize(isbn);
        this.price = requirePositivePrice(price);
        this.description = normalize(description);
        this.condition = Objects.requireNonNull(condition, "Номын нөхцөл заавал бөглөнө");
        this.category = Objects.requireNonNull(category, "Ангилал заавал бөглөнө");
    }

    public void markAsSold() {
        if (status != BookStatus.AVAILABLE && status != BookStatus.RESERVED) {
            throw new ValidationException("Зөвхөн бэлэн эсвэл захиалсан номыг зарагдсан болгож болно");
        }
        this.status = BookStatus.SOLD;
    }

    public void markAsReserved() {
        if (status != BookStatus.AVAILABLE) {
            throw new ValidationException("Зөвхөн бэлэн номыг захиалж болно");
        }
        this.status = BookStatus.RESERVED;
    }

    public void markAsRemoved() {
        this.status = BookStatus.REMOVED;
    }

    public void markAsAvailable() {
        if (status == BookStatus.SOLD) {
            throw new ValidationException("Зарагдсан номыг дахин бэлэн болгох боломжгүй");
        }
        this.status = BookStatus.AVAILABLE;
    }

    public void updateImagePath(String imagePath) {
        this.imagePath = normalize(imagePath);
    }

    // --- Getters ---

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public BookCondition getCondition() { return condition; }
    public BookCategory getCategory() { return category; }
    public BookStatus getStatus() { return status; }
    public String getImagePath() { return imagePath; }
    public String getSellerUsername() { return sellerUsername; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // --- Validation helpers ---

    private static double requirePositivePrice(double price) {
        if (price <= 0 || price > 200000) {
            throw new ValidationException("Үнэ 1-200,000₮ хооронд байх ёстой");
        }
        return price;
    }

    private static String requireText(String value, String message) {
        String normalized = normalize(value);
        if (normalized == null || normalized.isBlank()) {
            throw new ValidationException(message);
        }
        return normalized;
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
