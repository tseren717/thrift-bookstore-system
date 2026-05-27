package mn.icsi486.thriftbookstore.bootstrap;

import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.core.ports.BookRepository;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;
import mn.icsi486.thriftbookstore.ui.BookstoreFrame;

import javax.swing.SwingUtilities;

/**
 * Composition root.
 * Main дээр бизнес логик агуулахгүй, dependency wiring л хийнэ.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        DatabaseInitializer.initialize();

        BookRepository bookRepository = RepositoryFactory.createBookRepository();
        BookService bookService = new BookService(bookRepository);

        SwingUtilities.invokeLater(() -> new BookstoreFrame(bookService).setVisible(true));
    }
}
