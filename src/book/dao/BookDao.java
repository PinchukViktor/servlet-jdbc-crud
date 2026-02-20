package book.dao;

import author.entity.Author;
import book.entity.Book;
import lombok.SneakyThrows;
import util.ConnectionManager;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDao implements Dao<Integer, Book> {
    private static final BookDao INSTANCE = new BookDao();

    private static final String SAVE_SQL = """
            INSERT INTO books(name, year, genre, author_id) 
            VALUES (?, ?, ?, ?)
            """;

    private static final String FIND_BY_ID = """
            SELECT * 
            FROM books
            WHERE id = ?;
            """;

    private static final String FIND_BY_NAME = """
            SELECT *
            FROM books
            WHERE name = ?;
            """;

    private static final String UPDATE = """
            UPDATE books
            SET name = ?,
                year = ?,
                genre = ?,
                author_id = ?
            WHERE id = ?;
            """;

    private static final String DELETE = """
            DELETE FROM books
            WHERE id = ?
            """;
    @Override
    @SneakyThrows
    public Book save(Book entity) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(SAVE_SQL, Statement.RETURN_GENERATED_KEYS);
        preparedStatement.setObject(1, entity.getName());
        preparedStatement.setObject(2, entity.getYear());
        preparedStatement.setObject(3, entity.getGenre());
        preparedStatement.setObject(4, entity.getAuthor().getId());

        preparedStatement.executeUpdate();

        ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
        generatedKeys.next();
        entity.setId(generatedKeys.getObject("id", Integer.class));

        return entity;
    }

    @Override
    @SneakyThrows
    public int update(Book entity) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(UPDATE);
        preparedStatement.setString(1, entity.getName());
        preparedStatement.setInt(2, entity.getYear());
        preparedStatement.setString(3, entity.getGenre());
        preparedStatement.setInt(4, entity.getAuthor().getId());
        preparedStatement.setInt(5, entity.getId());

        return preparedStatement.executeUpdate();
    }

    @Override
    @SneakyThrows
    public boolean delete(Integer id) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(DELETE);
        preparedStatement.setInt(1, id);
        return preparedStatement.executeUpdate() > 0;
    }

    @Override
    @SneakyThrows
    public List<Book> find(String name) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(FIND_BY_NAME);
        preparedStatement.setString(1, name);
        ResultSet resultSet = preparedStatement.executeQuery();
        List<Book> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(buildBook(resultSet));
        }
        return list;
    }

    @Override
    @SneakyThrows
    public Optional<Book> findById(Integer id) {
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(FIND_BY_ID);
        preparedStatement.setObject(1, id);
        var resultSet = preparedStatement.executeQuery();
        Book book = null;
        if (resultSet.next()) {
            book = buildBook(resultSet);
        }
        return Optional.ofNullable(book);
    }

    @SneakyThrows
    private Book buildBook(ResultSet resultSet) {
        Author author = Author.builder()
                .id(resultSet.getObject("author_id", Integer.class))
                .build();
        return Book.builder()
                        .id(resultSet.getObject("id", Integer.class))
                .name(resultSet.getObject("name", String.class))
                .year(resultSet.getObject("year", Integer.class))
                .genre(resultSet.getObject("genre", String.class))
                .author(author)
                .build();

    }

    @SneakyThrows
    public boolean existsByNameAndAuthor(String name, Integer authorId) {
        String sql = """
                SELECT 1 FROM books WHERE  name = ? 
                AND author_id = ?
                LIMIT 1
                """;
        var connection = ConnectionManager.get();
        var preparedStatement = connection.prepareStatement(sql);

        preparedStatement.setString(1, name);
        preparedStatement.setInt(2, authorId);

        var resultSet = preparedStatement.executeQuery();
        return resultSet.next();
    }

    public static BookDao getInstance() {
        return INSTANCE;
    }
}
