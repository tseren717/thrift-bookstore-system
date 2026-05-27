package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/upload-image")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 5 * 1024 * 1024,         // 5 MB
        maxRequestSize = 10 * 1024 * 1024      // 10 MB
)
public class UploadImageServlet extends HttpServlet {

    private BookService bookService;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.bookService = new BookService(RepositoryFactory.createBookRepository());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String bookIdStr = request.getParameter("bookId");
        if (bookIdStr == null || bookIdStr.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/books?error=Book ID required");
            return;
        }

        try {
            Long bookId = Long.parseLong(bookIdStr);
            Part filePart = request.getPart("image");

            if (filePart == null || filePart.getSize() == 0) {
                response.sendRedirect(request.getContextPath() + "/book-detail?id=" + bookId + "&error=no-file");
                return;
            }

            String fileName = getFileName(filePart);
            String extension = getFileExtension(fileName);

            if (!isAllowedExtension(extension)) {
                response.sendRedirect(request.getContextPath() + "/book-detail?id=" + bookId + "&error=invalid-type");
                return;
            }

            // Generate unique filename
            String uniqueName = bookId + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;

            // Save to webapp/book-images directory
            String uploadDir = getServletContext().getRealPath("/book-images");
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) {
                uploadFolder.mkdirs();
            }

            Path targetPath = Path.of(uploadDir, uniqueName);
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            // Update book's image path in database
            String imagePath = "book-images/" + uniqueName;
            bookService.updateImagePath(bookId, imagePath);

            response.sendRedirect(request.getContextPath() + "/book-detail?id=" + bookId);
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
}
