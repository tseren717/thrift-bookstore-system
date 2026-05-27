package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.BookDto;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/my-listings")
public class MyListingsServlet extends HttpServlet {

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

        String username = (String) session.getAttribute("loggedInUsername");
        List<BookDto> listings = bookService.listBySellerUsername(username);

        request.setAttribute("listings", listings);
        request.getRequestDispatcher("/WEB-INF/views/my-listings.jsp").forward(request, response);
    }
}
