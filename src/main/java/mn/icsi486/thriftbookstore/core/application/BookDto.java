package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;

import java.time.LocalDateTime;

public record BookDto(
        Long id,
        String title,
        String author,
        String isbn,
        double price,
        String description,
        BookCondition condition,
        BookCategory category,
        BookStatus status,
        String imagePath,
        String sellerUsername,
        LocalDateTime createdAt
) {
    public static BookDto from(Book book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPrice(),
                book.getDescription(),
                book.getCondition(),
                book.getCategory(),
                book.getStatus(),
                book.getImagePath(),
                book.getSellerUsername(),
                book.getCreatedAt()
        );
    }
}
