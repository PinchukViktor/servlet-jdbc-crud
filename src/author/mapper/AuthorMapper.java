package author.mapper;

import author.dto.AuthorDto;
import author.entity.Author;

public class AuthorMapper implements Mapper<AuthorDto, Author> {
    private static final AuthorMapper INSTANCE = new AuthorMapper();

    @Override
    public Author mapFrom(AuthorDto object) {
        return Author.builder()
                .name(object.getName())
                .lastName(object.getLastName())
                .mobileNumber(object.getMobileNumber())
                .email(object.getEmail())
                .build();
    }

    @Override
    public AuthorDto mapToDto(Author object) {
        return AuthorDto.builder()
                .id(object.getId())
                .name(object.getName())
                .lastName(object.getLastName())
                .mobileNumber(object.getMobileNumber())
                .email(object.getEmail())
                .build();
    }

    public static AuthorMapper getInstance() {
        return INSTANCE;
    }
}
