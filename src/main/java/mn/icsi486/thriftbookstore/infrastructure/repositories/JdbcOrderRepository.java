package mn.icsi486.thriftbookstore.infrastructure.repositories;

import mn.icsi486.thriftbookstore.core.domain.BookOrder;
import mn.icsi486.thriftbookstore.core.domain.OrderStatus;
import mn.icsi486.thriftbookstore.core.ports.OrderRepository;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {

    @Override
    public BookOrder save(BookOrder order) {
        String sql = """
                INSERT INTO book_orders (book_id, buyer_username, seller_username, price, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, order.getBookId());
            ps.setString(2, order.getBuyerUsername());
            ps.setString(3, order.getSellerUsername());
            ps.setDouble(4, order.getPrice());
            ps.setString(5, order.getStatus().name());
            ps.setTimestamp(6, Timestamp.valueOf(order.getCreatedAt()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.assignId(keys.getLong(1));
                }
            }
            return order;
        } catch (SQLException e) {
            throw new IllegalStateException("Захиалга хадгалахад алдаа гарлаа", e);
        }
    }

    @Override
    public BookOrder update(BookOrder order) {
        String sql = "UPDATE book_orders SET status=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, order.getStatus().name());
            ps.setLong(2, order.getId());

            ps.executeUpdate();
            return order;
        } catch (SQLException e) {
            throw new IllegalStateException("Захиалга шинэчлэхэд алдаа гарлаа", e);
        }
    }

    @Override
    public Optional<BookOrder> findById(Long id) {
        String sql = "SELECT * FROM book_orders WHERE id=?";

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
            throw new IllegalStateException("Захиалга хайхад алдаа гарлаа", e);
        }
    }

    @Override
    public List<BookOrder> findByBuyerUsername(String buyerUsername) {
        String sql = "SELECT * FROM book_orders WHERE buyer_username=? ORDER BY created_at DESC";
        return findByField(sql, buyerUsername);
    }

    @Override
    public List<BookOrder> findBySellerUsername(String sellerUsername) {
        String sql = "SELECT * FROM book_orders WHERE seller_username=? ORDER BY created_at DESC";
        return findByField(sql, sellerUsername);
    }

    @Override
    public List<BookOrder> findAll() {
        String sql = "SELECT * FROM book_orders ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Захиалга хайхад алдаа гарлаа", e);
        }
    }

    private List<BookOrder> findByField(String sql, String value) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            return extractList(ps);
        } catch (SQLException e) {
            throw new IllegalStateException("Захиалга хайхад алдаа гарлаа", e);
        }
    }

    private List<BookOrder> extractList(PreparedStatement ps) throws SQLException {
        List<BookOrder> orders = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        }
        return orders;
    }

    private BookOrder mapRow(ResultSet rs) throws SQLException {
        return new BookOrder(
                rs.getLong("id"),
                rs.getLong("book_id"),
                rs.getString("buyer_username"),
                rs.getString("seller_username"),
                rs.getDouble("price"),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
