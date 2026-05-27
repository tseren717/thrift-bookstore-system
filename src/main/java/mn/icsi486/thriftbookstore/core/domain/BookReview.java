package mn.icsi486.thriftbookstore.core.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core Entity - Сэтгэгдэл.
 */
public class BookReview {

    private Long id;
    private Long bookId;
    private String reviewerUsername;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    public BookReview(Long id, Long bookId, String reviewerUsername, int rating,
                      String comment, LocalDateTime createdAt) {
        this.id = id;
        this.bookId = Objects.requireNonNull(bookId, "Номын ID заавал бөглөнө");
        this.reviewerUsername = requireText(reviewerUsername, "Сэтгэгдэл бичигчийн нэр заавал бөглөнө");
        this.rating = validateRating(rating);
        this.comment = normalize(comment);
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public static BookReview create(Long bookId, String reviewerUsername, int rating, String comment) {
        return new BookReview(null, bookId, reviewerUsername, rating, comment, LocalDateTime.now());
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Энэ сэтгэгдэл өмнө нь ID авсан байна");
        }
        this.id = Objects.requireNonNull(id, "ID заавал бөглөнө");
    }

    // --- Getters ---

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public String getReviewerUsername() { return reviewerUsername; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // --- Validation helpers ---

    private static int validateRating(int rating) {
        if (rating < 1 || rating > 100) {
            throw new ValidationException("Үнэлгээ 1-100 хооронд байх ёстой");
        }
        return rating;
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
