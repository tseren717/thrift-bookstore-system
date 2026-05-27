package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.Book;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.core.domain.BookStatus;
import mn.icsi486.thriftbookstore.core.domain.NotFoundException;
import mn.icsi486.thriftbookstore.core.ports.BookRepository;

import java.util.List;

/**
 * Use case / application service layer - Ном.
 */
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public BookDto getBookById(Long id) {
        return BookDto.from(loadBook(id));
    }

    public BookDto createBook(String title, String author, String isbn, double price,
                              String description, BookCondition condition,
                              BookCategory category, String sellerUsername) {
        Book book = Book.newListing(title, author, isbn, price, description,
                condition, category, sellerUsername);
        Book saved = bookRepository.save(book);
        return BookDto.from(saved);
    }

    public BookDto updateBook(Long id, String title, String author, String isbn, double price,
                              String description, BookCondition condition, BookCategory category) {
        Book book = loadBook(id);
        book.updateDetails(title, author, isbn, price, description, condition, category);
        return BookDto.from(bookRepository.update(book));
    }

    public void deleteBook(Long id) {
        requireId(id);
        bookRepository.deleteById(id);
    }

    public List<BookDto> listAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDto::from)
                .toList();
    }

    public List<BookDto> listAvailableBooks() {
        return bookRepository.findByStatus(BookStatus.AVAILABLE).stream()
                .map(BookDto::from)
                .toList();
    }

    public List<BookDto> listBySellerUsername(String sellerUsername) {
        return bookRepository.findBySellerUsername(sellerUsername).stream()
                .map(BookDto::from)
                .toList();
    }

    public List<BookDto> searchAndFilter(String searchTerm, String categoryFilter,
                                         String conditionFilter, Double minPrice, Double maxPrice) {
        return bookRepository.findByStatus(BookStatus.AVAILABLE).stream()
                .filter(book -> matchesSearch(book, searchTerm))
                .filter(book -> matchesCategory(book, categoryFilter))
                .filter(book -> matchesCondition(book, conditionFilter))
                .filter(book -> matchesPriceRange(book, minPrice, maxPrice))
                .map(BookDto::from)
                .toList();
    }

    public BookDto markAsSold(Long id) {
        Book book = loadBook(id);
        book.markAsSold();
        return BookDto.from(bookRepository.update(book));
    }

    public BookDto markAsRemoved(Long id) {
        Book book = loadBook(id);
        book.markAsRemoved();
        return BookDto.from(bookRepository.update(book));
    }

    public BookDto updateImagePath(Long id, String imagePath) {
        Book book = loadBook(id);
        book.updateImagePath(imagePath);
        return BookDto.from(bookRepository.update(book));
    }

    // --- Private helpers ---

    private Book loadBook(Long id) {
        requireId(id);
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ном олдсонгүй. ID=" + id));
    }

    private void requireId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Номын ID заавал бөглөнө");
        }
    }

    private boolean matchesSearch(Book book, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return true;
        }
        String term = searchTerm.toLowerCase().trim();
        return book.getTitle().toLowerCase().contains(term)
                || book.getAuthor().toLowerCase().contains(term)
                || (book.getIsbn() != null && book.getIsbn().toLowerCase().contains(term));
    }

    private boolean matchesCategory(Book book, String categoryFilter) {
        if (categoryFilter == null || categoryFilter.trim().isEmpty() || "ALL".equals(categoryFilter)) {
            return true;
        }
        return book.getCategory().name().equals(categoryFilter);
    }

    private boolean matchesCondition(Book book, String conditionFilter) {
        if (conditionFilter == null || conditionFilter.trim().isEmpty() || "ALL".equals(conditionFilter)) {
            return true;
        }
        return book.getCondition().name().equals(conditionFilter);
    }

    private boolean matchesPriceRange(Book book, Double minPrice, Double maxPrice) {
        if (minPrice != null && book.getPrice() < minPrice) {
            return false;
        }
        if (maxPrice != null && book.getPrice() > maxPrice) {
            return false;
        }
        return true;
    }
}
