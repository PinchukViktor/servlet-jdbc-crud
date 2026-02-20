package book.servlet;

import exception.ValidationException;
import book.dto.BookDto;
import book.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/books/*")
public class BookServlet extends HttpServlet {

    private final BookService bookService = BookService.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");


        objectMapper.registerModule(new Jdk8Module());

        String idParam = req.getParameter("id");
        if (idParam == null) {
            String bookName = req.getParameter("name");
            if (bookName != null && !bookName.isEmpty()) {
                List<BookDto> books = bookService.findByName(bookName);
                if (!books.isEmpty()) {
                    String json = objectMapper.writeValueAsString(books);
                    resp.getWriter().write(json);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                }
                }
            } else {
            Integer id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("Invalid id format");
                return;
            }

            Optional<BookDto> books = bookService.findById(id);
            if (books.isPresent()) {
                String json = objectMapper.writeValueAsString(books.get());
                resp.getWriter().write(json);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String authorIdParam = req.getParameter("author_id");
        Integer authorId;

        if (authorIdParam != null && !authorIdParam.isEmpty()) {
            authorId = Integer.parseInt(authorIdParam);
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Author ID is required");
            return;
        }
        String name = req.getParameter("name");
        String genre = req.getParameter("genre");

        int year;
        try {
            year = Integer.parseInt(req.getParameter("year"));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Invalid year format");
            return;
        }
        
        var bookDto = BookDto.builder()
                .name(name)
                .year(year)
                .genre(genre)
                .authorId(authorId)
                .build();

        try {
            bookService.create(bookDto);
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } catch (ValidationException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), e.getCustomErrors());
        }

    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var inputStream = req.getInputStream();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            var bookDto = objectMapper.readValue(inputStream, BookDto.class);
            if (bookDto.getId() == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("Book ID is required");
                return;
            }
            boolean updated = bookService.update(bookDto);
            if (updated) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("true");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("false");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Invalid JSON format");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");

        if (idParam == null || idParam.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Book ID is required");
            return;
        }

        Integer id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("Invalid ID format");
            return;
        }

        boolean success = bookService.delete(id);
        if (success) {
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("true");
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("false");
        }
    }
}
