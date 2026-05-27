package mn.icsi486.thriftbookstore.adapter.primary.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.UserService;
import mn.icsi486.thriftbookstore.core.domain.User;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.userService = new UserService(RepositoryFactory.createUserRepository());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = trim(request.getParameter("username"));
        String password = trim(request.getParameter("password"));

        try {
            User user = userService.login(username, password);

            HttpSession session = request.getSession();
            session.setAttribute("loggedInUsername", user.getUsername());
            session.setAttribute("loggedInRole", user.getRole().name());

            response.sendRedirect(request.getContextPath() + "/books");
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath() + "/login?error=true");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
