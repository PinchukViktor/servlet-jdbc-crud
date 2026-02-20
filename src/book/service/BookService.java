package book.service;

import exception.ValidationException;
import book.validator.CreateBookValidator;
import validator.CustomError;
import book.dao.BookDao;
import book.dto.BookDto;
import book.mapper.BookMapper;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BookService {
    private static final BookService INSTANCE = new BookService();

    private final BookDao bookDao = BookDao.getInstance();
    private final BookMapper bookMapper = BookMapper.getInstance();
    private final CreateBookValidator createBookValidator = CreateBookValidator.getInstance();
    private BookService() {

    }

    public Integer create(BookDto bookDto) {
        var validationResult = createBookValidator.isValid(bookDto);
        if (!validationResult.isValid()) {
            throw new ValidationException(validationResult.getCustomErrors());
        }

        if (bookDao.existsByNameAndAuthor(bookDto.getName(), bookDto.getAuthorId())) {
            throw new ValidationException(List.of(CustomError.of("duplicate.book",
                    "Book already exists for this author")));
        }
        var bookEntity = bookMapper.mapFrom(bookDto);
        bookDao.save(bookEntity);
        return bookEntity.getId();
    }

    public Optional<BookDto> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return bookDao.findById(id).map(bookMapper::mapToDto);
    }

    public List<BookDto> findByName(String name) {
        return bookDao.find(name).stream().map(bookMapper::mapToDto).collect(Collectors.toList());
    }

    public boolean update(BookDto bookDto) {
        if (bookDto.getId() == null) {
            return false;
        }
        var bookEntity = bookMapper.mapFrom(bookDto);
        int updateRows = bookDao.update(bookEntity);
        return updateRows > 0;
    }

    public boolean delete(Integer id) {
        if (id == null) {
            return false;
        }
        return bookDao.delete(id);

    }

    public static BookService getInstance() {
        return INSTANCE;
    }
}
