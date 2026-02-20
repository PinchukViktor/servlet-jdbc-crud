package author.servlet;

import author.dto.AuthorDto;
import author.service.AuthorService;
import exception.ValidationException;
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

@WebServlet("/authors/*")
public class AuthorServlet extends HttpServlet {
    private final AuthorService authorService = AuthorService.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        objectMapper.registerModule(new Jdk8Module());

        String idParam = req.getParameter("id");
        if (idParam == null) {
            List<AuthorDto> authors = authorService.findAll();
            String json = objectMapper.writeValueAsString(authors);
            resp.getWriter().write(json);
        } else {
            Integer id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("Invalid id format");
                return;
            }

            Optional<AuthorDto> authors = authorService.findById(id);
            if (authors.isPresent()) {
                String json = objectMapper.writeValueAsString(authors.get());
                resp.getWriter().write(json);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String lastName = req.getParameter("last_Name");
        String mobileNumber = req.getParameter("mobile_Number");
        String email = req.getParameter("email");

        var authorDto = AuthorDto.builder()
                .name(name)
                .lastName(lastName)
                .mobileNumber(mobileNumber)
                .email(email)
                .build();

        try {
            authorService.create(authorDto);
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } catch (ValidationException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), e.getCustomErrors());
        }
    }
}
