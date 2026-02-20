package book.validator;

import book.dto.BookDto;
import validator.CustomError;
import validator.ValidationResult;
import validator.Validator;

public class CreateBookValidator implements Validator<BookDto> {
    private static final CreateBookValidator INSTANCE = new CreateBookValidator();
    @Override
    public ValidationResult isValid(BookDto object) {
        var validationResult = new ValidationResult();

        if (object.getName() == null || object.getName().isEmpty()) {
            validationResult.add(CustomError.of("invalid.name", "Name is required"));
        }
        if (object.getGenre() == null || object.getGenre().isEmpty()) {
            validationResult.add(CustomError.of("invalid.genre", "Genre is required"));
        }
        return validationResult;
    }

    public static CreateBookValidator getInstance() {
        return INSTANCE;
    }
}
