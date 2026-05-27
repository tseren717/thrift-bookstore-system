package mn.icsi486.thriftbookstore.infrastructure.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton + external configuration.
 * Double-checked locking ашигласан.
 */
public final class DatabaseConnection {
    private static volatile DatabaseConnection instance;

    private final Properties config;
    private Connection connection;

    private DatabaseConnection() {
        this.config = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (inputStream == null) {
                throw new IllegalStateException("database.properties файл classpath дээр олдсонгүй");
            }
            config.load(inputStream);
            Class.forName(config.getProperty("db.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Өгөгдлийн сангийн тохиргоог уншиж чадсангүй", e);
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(
                    config.getProperty("db.url"),
                    config.getProperty("db.user"),
                    config.getProperty("db.password")
            );
        }
        return connection;
    }

    public String getConfigProperty(String key) {
        return config.getProperty(key);
    }
}
