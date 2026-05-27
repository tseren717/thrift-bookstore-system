package mn.icsi486.thriftbookstore.infrastructure.repositories;

import mn.icsi486.thriftbookstore.core.domain.User;
import mn.icsi486.thriftbookstore.core.domain.UserRole;
import mn.icsi486.thriftbookstore.core.ports.UserRepository;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseConnection;

import java.sql.*;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    @Override
    public User save(User user) {
        String sql = "INSERT INTO app_users (username, password, role) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole().name());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.assignId(keys.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("Хэрэглэгч хадгалахад алдаа гарлаа", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM app_users WHERE username=?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            UserRole.valueOf(rs.getString("role"))
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Хэрэглэгч хайхад алдаа гарлаа", e);
        }
    }
}
