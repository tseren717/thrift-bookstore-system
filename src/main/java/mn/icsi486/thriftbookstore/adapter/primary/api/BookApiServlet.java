package mn.icsi486.thriftbookstore.adapter.primary.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mn.icsi486.thriftbookstore.config.RepositoryFactory;
import mn.icsi486.thriftbookstore.core.application.BookDto;
import mn.icsi486.thriftbookstore.core.application.BookService;
import mn.icsi486.thriftbookstore.core.domain.BookCategory;
import mn.icsi486.thriftbookstore.core.domain.BookCondition;
import mn.icsi486.thriftbookstore.core.domain.NotFoundException;
import mn.icsi486.thriftbookstore.infrastructure.database.DatabaseInitializer;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/books/*")
public class BookApiServlet extends HttpServlet {

    private BookService bookService;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        DatabaseInitializer.initialize();
        this.bookService = new BookService(RepositoryFactory.createBookRepository());
        this.objectMapper = new ObjectMapper();
        this.objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        prepareJsonResponse(response);

        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                List<BookDto> books = bookService.listAvailableBooks();
                response.setStatus(HttpServletResponse.SC_OK);
                objectMapper.writeValue(response.getWriter(), books);
                return;
            }

            Long id = parseId(pathInfo);
            BookDto book = bookService.getBookById(id);

            response.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(response.getWriter(), book);

        } catch (NumberFormatException e) {
            writeError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Bad Request", "ID буруу форматтай байна.");
        } catch (NotFoundException e) {
            writeError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "Not Found", e.getMessage());
        } catch (Exception e) {
            writeError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal Server Error", "Сервер дотор алдаа гарлаа.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        prepareJsonResponse(response);

        if (!isAuthenticated(request)) {
            writeError(request, response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized", "Энэ үйлдлийг хийхийн тулд эхлээд нэвтэрнэ үү.");
            return;
        }

        try {
            CreateBookRequest createRequest =
                    objectMapper.readValue(request.getInputStream(), CreateBookRequest.class);

            if (createRequest.getPrice() == null) {
                throw new IllegalArgumentException("Үнэ заавал бөглөнө.");
            }

            String sellerUsername = getUsername(request);
            BookCondition condition = BookCondition.valueOf(createRequest.getCondition());
            BookCategory category = BookCategory.valueOf(createRequest.getCategory());

            BookDto createdBook = bookService.createBook(
                    createRequest.getTitle(),
                    createRequest.getAuthor(),
                    createRequest.getIsbn(),
                    createRequest.getPrice(),
                    createRequest.getDescription(),
                    condition,
                    category,
                    sellerUsername
            );

            response.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(response.getWriter(), createdBook);

        } catch (JsonProcessingException e) {
            writeError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Bad Request", "JSON бүтэц буруу байна.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            writeError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Bad Request", e.getMessage());
        } catch (Exception e) {
            writeError(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal Server Error", "Сервер дотор алдаа гарлаа.");
        }
    }

    private void prepareJsonResponse(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    private Long parseId(String pathInfo) {
        String idText = pathInfo.substring(1);
        return Long.parseLong(idText);
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("loggedInUsername") != null;
    }

    private String getUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (String) session.getAttribute("loggedInUsername");
    }

    private void writeError(HttpServletRequest request, HttpServletResponse response,
                            int status, String error, String message) throws IOException {
        response.setStatus(status);
        ApiErrorResponse errorResponse = new ApiErrorResponse(status, error, message, request.getRequestURI());
        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
