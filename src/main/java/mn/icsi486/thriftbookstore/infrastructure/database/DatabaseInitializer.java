package mn.icsi486.thriftbookstore.infrastructure.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() {
        String booksSql = """
                CREATE TABLE IF NOT EXISTS books (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(255) NOT NULL,
                    author VARCHAR(255) NOT NULL,
                    isbn VARCHAR(20),
                    price DOUBLE NOT NULL,
                    description VARCHAR(1000),
                    book_condition VARCHAR(30) NOT NULL,
                    category VARCHAR(30) NOT NULL,
                    status VARCHAR(30) NOT NULL,
                    image_path VARCHAR(500),
                    seller_username VARCHAR(100) NOT NULL,
                    created_at TIMESTAMP NOT NULL
                )
                """;

        String usersSql = """
                CREATE TABLE IF NOT EXISTS app_users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    role VARCHAR(30) NOT NULL
                )
                """;

        String seedAdminSql = """
                MERGE INTO app_users (username, password, role)
                KEY (username)
                VALUES ('admin', 'password123', 'ADMIN')
                """;

        String ordersSql = """
                CREATE TABLE IF NOT EXISTS book_orders (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    book_id BIGINT NOT NULL,
                    buyer_username VARCHAR(100) NOT NULL,
                    seller_username VARCHAR(100) NOT NULL,
                    price DOUBLE NOT NULL,
                    status VARCHAR(30) NOT NULL,
                    created_at TIMESTAMP NOT NULL
                )
                """;

        String reviewsSql = """
                CREATE TABLE IF NOT EXISTS book_reviews (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    book_id BIGINT NOT NULL,
                    reviewer_username VARCHAR(100) NOT NULL,
                    rating INT NOT NULL,
                    comment VARCHAR(1000),
                    created_at TIMESTAMP NOT NULL
                )
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(booksSql);
            statement.execute(usersSql);
            statement.execute(seedAdminSql);
            statement.execute(ordersSql);
            statement.execute(reviewsSql);

        } catch (SQLException e) {
            throw new IllegalStateException("Өгөгдлийн сангийн хүснэгтүүдийг үүсгэж чадсангүй", e);
        }
    }
}
