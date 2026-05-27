package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.OrderService;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/buy-book")
public class BuyBookServlet extends HttpServlet {

    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.orderService = new OrderService(
                RepositoryFactory.createOrderRepository(),
                RepositoryFactory.createBookRepository()
        );
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUsername") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String buyerUsername = (String) session.getAttribute("loggedInUsername");
        String bookIdStr = request.getParameter("bookId");

        try {
            Long bookId = Long.parseLong(bookIdStr);
            orderService.createOrder(bookId, buyerUsername);
            response.sendRedirect(request.getContextPath() + "/my-orders?success=true");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/books?error=" + e.getMessage());
        }
    }
}
