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
import mn.icsi486.thriftbookstore.core.application.ReviewDto;
import mn.icsi486.thriftbookstore.core.application.ReviewService;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/book-detail")
public class BookDetailServlet extends HttpServlet {

    private BookService bookService;
    private ReviewService reviewService;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.bookService = new BookService(RepositoryFactory.createBookRepository());
        this.reviewService = new ReviewService(RepositoryFactory.createReviewRepository());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/books");
            return;
        }

        try {
            Long id = Long.parseLong(idStr);
            BookDto book = bookService.getBookById(id);
            List<ReviewDto> reviews = reviewService.listByBookId(id);

            request.setAttribute("book", book);
            request.setAttribute("reviews", reviews);
            request.setAttribute("categories", BookCategory.values());
            request.setAttribute("conditions", BookCondition.values());
            request.getRequestDispatcher("/WEB-INF/views/book-detail.jsp").forward(request, response);
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/books?error=" + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String idStr = request.getParameter("id");

        try {
            Long id = Long.parseLong(idStr);

            if ("edit".equals(action)) {
                String title = request.getParameter("title");
                String author = request.getParameter("author");
                String isbn = request.getParameter("isbn");
                double price = Double.parseDouble(request.getParameter("price")) * 1000;
                String description = request.getParameter("description");
                BookCondition condition = BookCondition.valueOf(request.getParameter("condition"));
                BookCategory category = BookCategory.valueOf(request.getParameter("category"));

                bookService.updateBook(id, title, author, isbn, price, description, condition, category);
            } else if ("review".equals(action)) {
                String reviewer = (String) session.getAttribute("loggedInUsername");
                int rating = Integer.parseInt(request.getParameter("rating"));
                String comment = request.getParameter("comment");
                reviewService.addReview(id, reviewer, rating, comment);
            }

            response.sendRedirect(request.getContextPath() + "/book-detail?id=" + id);
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/books?error=" + e.getMessage());
        }
    }
}
