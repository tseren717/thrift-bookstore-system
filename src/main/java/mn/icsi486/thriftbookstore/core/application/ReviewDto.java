package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.BookReview;

import java.time.LocalDateTime;

public record ReviewDto(
        Long id,
        Long bookId,
        String reviewerUsername,
        int rating,
        String comment,
        LocalDateTime createdAt
) {
    public static ReviewDto from(BookReview review) {
        return new ReviewDto(
                review.getId(),
                review.getBookId(),
                review.getReviewerUsername(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
