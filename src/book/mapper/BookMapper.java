package book.mapper;

import book.dto.BookDto;
import author.entity.Author;
import book.entity.Book;

public class BookMapper implements Mapper<BookDto, Book> {
    private static final BookMapper INSTANCE = new BookMapper();

    @Override
    public Book mapFrom(BookDto object) {
        return Book.builder()
                .name(object.getName())
                .year(object.getYear())
                .genre(object.getGenre())
                .author(object.getAuthorId() != null
                        ? Author.builder().id(object.getAuthorId()).build()
                        : null)
                .build();

    }

    @Override
    public BookDto mapToDto(Book object) {
        return BookDto.builder()
                .id(object.getId())
                .name(object.getName())
                .year(object.getYear())
                .genre(object.getGenre())
                .authorId((object.getAuthor() != null) ? object.getAuthor().getId() : null)
                .build();
    }

    public static BookMapper getInstance() {
        return INSTANCE;
    }
}
