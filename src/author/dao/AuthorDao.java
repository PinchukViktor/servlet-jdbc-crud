package author.dao;

import author.entity.Author;
import lombok.SneakyThrows;
import util.ConnectionManager;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDao implements Dao<Integer, Author> {
    private static final AuthorDao INSTANCE = new AuthorDao();

    private static final String SAVE_SQL = """
            INSERT INTO authors (name, last_name, mobile_number, email) 
            VALUES (?, ?, ?, ?)
            """;

    public static final String FIND_ALL = """
            SELECT * 
            FROM authors;
            """;

    public static final String FIND_BY_ID = """
            SELECT *
            FROM authors 
            WHERE id = ?;
            """;

    @Override
    @SneakyThrows
    public Author save(Author entity) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(SAVE_SQL, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setObject(1, entity.getName());
        preparedStatement.setObject(2, entity.getLastName());
        preparedStatement.setObject(3, entity.getMobileNumber());
        preparedStatement.setObject(4, entity.getEmail());

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
        generatedKeys.next();
        entity.setId(generatedKeys.getObject("id", Integer.class));

        return entity;
    }

    @Override
    @SneakyThrows
    public List<Author> findAll() {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(FIND_ALL);
        var resultSet = preparedStatement.executeQuery();
        List<Author> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(buildAuthor(resultSet));
        }
        return list;
    }

    @SneakyThrows
    private Author buildAuthor(ResultSet resultSet) {
        return new Author(
                resultSet.getObject("id", Integer.class),
                resultSet.getObject("name", String.class),
                resultSet.getObject("last_Name", String.class),
                resultSet.getObject("mobile_Number", String.class),
                resultSet.getObject("email", String.class)
        );
    }

    @Override
    @SneakyThrows
    public Optional<Author> findById(Integer id) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(FIND_BY_ID);
        preparedStatement.setObject(1, id);
        var resultSet = preparedStatement.executeQuery();
        Author author = null;
        if (resultSet.next()) {
            author = buildAuthor(resultSet);
        }
        return Optional.ofNullable(author);
    }

    @SneakyThrows
    public boolean existByEmail(String email) {
        String sql = """
                SELECT 1 FROM authors WHERE email = ?
                """;
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(sql);
        preparedStatement.setString(1, email);
        var resultSet = preparedStatement.executeQuery();
        return resultSet.next();
    }

    @SneakyThrows
    public boolean existByMobileNumber(String mobileNumber) {
        String sql = """
                 SELECT 1 FROM authors WHERE mobile_number = ?
                """;
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(sql);
        preparedStatement.setString(1, mobileNumber);
        var resultSet = preparedStatement.executeQuery();
        return resultSet.next();
    }

    public static AuthorDao getInstance() {
        return INSTANCE;
    }
}

