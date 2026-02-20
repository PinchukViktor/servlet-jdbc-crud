package author.service;

import author.dao.AuthorDao;
import author.dto.AuthorDto;
import author.mapper.AuthorMapper;
import exception.ValidationException;
import author.validator.CreateAuthorValidator;
import validator.CustomError;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AuthorService {
    private static final AuthorService INSTANCE = new AuthorService();

    private final AuthorDao authorDao = AuthorDao.getInstance();
    private final CreateAuthorValidator createAuthorValidator = CreateAuthorValidator.getInstance();
    private final AuthorMapper authorMapper = AuthorMapper.getInstance();
    private AuthorService() {

    }

    public Integer create(AuthorDto authorDto) {
        var validationResult = createAuthorValidator.isValid(authorDto);
        if (!validationResult.isValid()) {
            throw new ValidationException(validationResult.getCustomErrors());
        }
        if (authorDao.existByEmail(authorDto.getEmail())) {
            throw new ValidationException(
                    List.of(CustomError.of("duplicate.email", "Email already exists"))
            );
        }
        if (authorDao.existByMobileNumber(authorDto.getMobileNumber())) {
            throw new ValidationException(
                    List.of(CustomError.of("duplicate.mobileNumber", "Mobile number already exists"))
            );
        }
        var authorEntity = authorMapper.mapFrom(authorDto);
        authorDao.save(authorEntity);
        return authorEntity.getId();
    }

    public List<AuthorDto> findAll() {
        return authorDao.findAll().stream().map(authorMapper::mapToDto).collect(Collectors.toList());
    }

    public Optional<AuthorDto> findById(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return authorDao.findById(id).map(authorMapper::mapToDto);
    }

    public static AuthorService getInstance() {
        return INSTANCE;
    }
}
