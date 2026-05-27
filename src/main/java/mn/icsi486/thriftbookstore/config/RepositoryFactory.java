package mn.icsi486.thriftbookstore.config;

import mn.icsi486.thriftbookstore.core.ports.BookRepository;
import mn.icsi486.thriftbookstore.core.ports.OrderRepository;
import mn.icsi486.thriftbookstore.core.ports.ReviewRepository;
import mn.icsi486.thriftbookstore.core.ports.UserRepository;
import mn.icsi486.thriftbookstore.infrastructure.repositories.InMemoryBookRepository;
import mn.icsi486.thriftbookstore.infrastructure.repositories.JdbcBookRepository;
import mn.icsi486.thriftbookstore.infrastructure.repositories.JdbcOrderRepository;
import mn.icsi486.thriftbookstore.infrastructure.repositories.JdbcReviewRepository;
import mn.icsi486.thriftbookstore.infrastructure.repositories.JdbcUserRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class RepositoryFactory {
    private RepositoryFactory() {
    }

    public static BookRepository createBookRepository() {
        String mode = loadPersistenceMode();
        if (mode != null && mode.equalsIgnoreCase("MEM")) {
            return new InMemoryBookRepository();
        }
        return new JdbcBookRepository();
    }

    public static UserRepository createUserRepository() {
        return new JdbcUserRepository();
    }

    public static OrderRepository createOrderRepository() {
        return new JdbcOrderRepository();
    }

    public static ReviewRepository createReviewRepository() {
        return new JdbcReviewRepository();
    }

    private static String loadPersistenceMode() {
        Properties properties = new Properties();
        try (InputStream inputStream = RepositoryFactory.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (inputStream == null) {
                return "DB";
            }
            properties.load(inputStream);
            return properties.getProperty("app.persistence.mode", "DB");
        } catch (IOException e) {
            return "DB";
        }
    }
}
