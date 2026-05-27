package mn.icsi486.thriftbookstore.infrastructure.repositories;

import mn.icsi486.thriftbookstore.core.domain.BookReview;
import mn.icsi486.thriftbookstore.core.ports.ReviewRepository;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcReviewRepository implements ReviewRepository {

    @Override
    public BookReview save(BookReview review) {
        String sql = """
                INSERT INTO book_reviews (book_id, reviewer_username, rating, comment, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, review.getBookId());
            ps.setString(2, review.getReviewerUsername());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.setTimestamp(5, Timestamp.valueOf(review.getCreatedAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    review.assignId(keys.getLong(1));
                }
            }
            return review;
        } catch (SQLException e) {
            throw new IllegalStateException("Сэтгэгдэл хадгалахад алдаа гарлаа", e);
        }
    }

    @Override
    public List<BookReview> findByBookId(Long bookId) {
        String sql = "SELECT * FROM book_reviews WHERE book_id=? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Сэтгэгдэл хайхад алдаа гарлаа", e);
        }
    }

    @Override
    public List<BookReview> findAll() {
        String sql = "SELECT * FROM book_reviews ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Сэтгэгдэл хайхад алдаа гарлаа", e);
        }
    }

    private List<BookReview> extractList(PreparedStatement ps) throws SQLException {
        List<BookReview> reviews = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reviews.add(mapRow(rs));
            }
        }
        return reviews;
    }

    private BookReview mapRow(ResultSet rs) throws SQLException {
        return new BookReview(
                rs.getLong("id"),
                rs.getLong("book_id"),
                rs.getString("reviewer_username"),
                rs.getInt("rating"),
                rs.getString("comment"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
