package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.BookReview;
import mn.icsi486.thriftbookstore.core.ports.ReviewRepository;

import java.util.List;

/**
 * Use case / application service layer - Сэтгэгдэл.
 */
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public ReviewDto addReview(Long bookId, String reviewerUsername, int rating, String comment) {
        BookReview review = BookReview.create(bookId, reviewerUsername, rating, comment);
        BookReview saved = reviewRepository.save(review);
        return ReviewDto.from(saved);
    }

    public List<ReviewDto> listByBookId(Long bookId) {
        return reviewRepository.findByBookId(bookId).stream()
                .map(ReviewDto::from)
                .toList();
    }

    public List<ReviewDto> listAll() {
        return reviewRepository.findAll().stream()
                .map(ReviewDto::from)
                .toList();
    }
}
