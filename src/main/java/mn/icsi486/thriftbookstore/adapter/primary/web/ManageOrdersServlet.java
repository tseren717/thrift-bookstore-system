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
import mn.icsi486.thriftbookstore.core.application.OrderDto;
import mn.icsi486.thriftbookstore.core.application.OrderService;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/manage-orders")
public class ManageOrdersServlet extends HttpServlet {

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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("loggedInRole"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<OrderDto> orders = orderService.listAll();
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("/WEB-INF/views/manage-orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("loggedInRole"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String orderIdStr = request.getParameter("orderId");

        try {
            Long orderId = Long.parseLong(orderIdStr);

            switch (action) {
                case "confirm" -> orderService.confirmOrder(orderId);
                case "cancel" -> orderService.cancelOrder(orderId);
                case "complete" -> orderService.completeOrder(orderId);
            }

            response.sendRedirect(request.getContextPath() + "/manage-orders?success=true");
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/manage-orders?error=" + e.getMessage());
        }
    }
}
