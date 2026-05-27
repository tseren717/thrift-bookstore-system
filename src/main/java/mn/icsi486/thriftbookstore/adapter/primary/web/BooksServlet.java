package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.BookDto;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/books")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class BooksServlet extends HttpServlet {

    private BookService bookService;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.bookService = new BookService(RepositoryFactory.createBookRepository());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String search = request.getParameter("search");
        String categoryFilter = request.getParameter("category");
        String conditionFilter = request.getParameter("condition");
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");

        Double minPrice = parseDouble(minPriceStr);
        Double maxPrice = parseDouble(maxPriceStr);

        List<BookDto> books = bookService.searchAndFilter(search, categoryFilter, conditionFilter, minPrice, maxPrice);

        request.setAttribute("books", books);
        request.setAttribute("categories", BookCategory.values());
        request.setAttribute("conditions", BookCondition.values());
        request.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String sellerUsername = (String) session.getAttribute("loggedInUsername");
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String isbn = request.getParameter("isbn");
        String priceStr = request.getParameter("price");
        String description = request.getParameter("description");
        String conditionStr = request.getParameter("condition");
        String categoryStr = request.getParameter("category");

        try {
            double price = Double.parseDouble(priceStr) * 1000;
            BookCondition condition = BookCondition.valueOf(conditionStr);
            BookCategory category = BookCategory.valueOf(categoryStr);

            BookDto created = bookService.createBook(title, author, isbn, price, description, condition, category, sellerUsername);

            // Handle image upload
            Part filePart = request.getPart("image");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = getFileName(filePart);
                String extension = getFileExtension(fileName);

                if (isAllowedExtension(extension)) {
                    String uniqueName = created.id() + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
                    String uploadDir = getServletContext().getRealPath("/book-images");
                    File uploadFolder = new File(uploadDir);
                    if (!uploadFolder.exists()) {
                        uploadFolder.mkdirs();
                    }

                    Path targetPath = Path.of(uploadDir, uniqueName);
                    try (InputStream input = filePart.getInputStream()) {
                        Files.copy(input, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    }

                    bookService.updateImagePath(created.id(), "book-images/" + uniqueName);
                }
            }

            response.sendRedirect(request.getContextPath() + "/books?success=true");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/books?error=" + e.getMessage());
        }
    }

    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        for (String token : contentDisposition.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "unknown";
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(dotIndex + 1).toLowerCase();
        }
        return "";
    }

    private boolean isAllowedExtension(String extension) {
        return extension.equals("jpg") || extension.equals("jpeg")
                || extension.equals("png") || extension.equals("gif")
                || extension.equals("webp");
    }

    private Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
