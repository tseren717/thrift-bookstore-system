package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/delete-book")
public class DeleteBookServlet extends HttpServlet {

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

        String role = (String) session.getAttribute("loggedInRole");
        String bookIdStr = request.getParameter("bookId");

        try {
            Long bookId = Long.parseLong(bookIdStr);

            if ("ADMIN".equals(role)) {
                bookService.markAsRemoved(bookId);
            } else {
                bookService.deleteBook(bookId);
            }

            response.sendRedirect(request.getContextPath() + "/books?deleted=true");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/books?error=" + e.getMessage());
        }
    }
}
