package mn.icsi486.thriftbookstore.infrastructure.repositories;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;
import mn.icsi486.thriftbookstore.core.ports.BookRepository;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookRepository implements BookRepository {

    @Override
    public Book save(Book book) {
        String sql = """
                INSERT INTO books (title, author, isbn, price, description, book_condition,
                    category, status, image_path, seller_username, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setDouble(4, book.getPrice());
            ps.setString(5, book.getDescription());
            ps.setString(6, book.getCondition().name());
            ps.setString(7, book.getCategory().name());
            ps.setString(8, book.getStatus().name());
            ps.setString(9, book.getImagePath());
            ps.setString(10, book.getSellerUsername());
            ps.setTimestamp(11, Timestamp.valueOf(book.getCreatedAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.assignId(keys.getLong(1));
                }
            }
            return book;
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хадгалахад алдаа гарлаа", e);
        }
    }

    @Override
    public Book update(Book book) {
        String sql = """
                UPDATE books SET title=?, author=?, isbn=?, price=?, description=?,
                    book_condition=?, category=?, status=?, image_path=?, seller_username=?
                WHERE id=?
                """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setDouble(4, book.getPrice());
            ps.setString(5, book.getDescription());
            ps.setString(6, book.getCondition().name());
            ps.setString(7, book.getCategory().name());
            ps.setString(8, book.getStatus().name());
            ps.setString(9, book.getImagePath());
            ps.setString(10, book.getSellerUsername());
            ps.setLong(11, book.getId());

            ps.executeUpdate();
            return book;
        } catch (SQLException e) {
            throw new IllegalStateException("Ном шинэчлэхэд алдаа гарлаа", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ном устгахад алдаа гарлаа", e);
        }
    }

    @Override
    public Optional<Book> findById(Long id) {
        String sql = "SELECT * FROM books WHERE id=?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хайхад алдаа гарлаа", e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT * FROM books ORDER BY created_at DESC";
        return executeQuery(sql);
    }

    @Override
    public List<Book> findBySellerUsername(String sellerUsername) {
        String sql = "SELECT * FROM books WHERE seller_username=? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerUsername);
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хайхад алдаа гарлаа", e);
        }
    }

    @Override
    public List<Book> findByStatus(BookStatus status) {
        String sql = "SELECT * FROM books WHERE status=? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хайхад алдаа гарлаа", e);
        }
    }

    @Override
    public List<Book> findByCategory(BookCategory category) {
        String sql = "SELECT * FROM books WHERE category=? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.name());
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хайхад алдаа гарлаа", e);
        }
    }

    private List<Book> executeQuery(String sql) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Ном хайхад алдаа гарлаа", e);
        }
    }

    private List<Book> extractList(PreparedStatement ps) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        }
        return books;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getDouble("price"),
                rs.getString("description"),
                BookCondition.valueOf(rs.getString("book_condition")),
                BookCategory.valueOf(rs.getString("category")),
                BookStatus.valueOf(rs.getString("status")),
                rs.getString("image_path"),
                rs.getString("seller_username"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
