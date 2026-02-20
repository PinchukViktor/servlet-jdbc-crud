package author.validator;

import author.dto.AuthorDto;
import validator.CustomError;
import validator.ValidationResult;
import validator.Validator;

import java.util.regex.Pattern;

public class CreateAuthorValidator implements Validator<AuthorDto> {
private static final CreateAuthorValidator INSTANCE = new CreateAuthorValidator();
private static final Pattern emailRegex = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
private static final Pattern mobileNumberRegex = Pattern.compile("^[\\+]?[(]?[0-9]{3}[)]?[-\\s\\.]?[0-9]{3}[-\\s\\.]?[0-9]{4,6}$");

    @Override
    public ValidationResult isValid(AuthorDto object) {
        var validationResult = new ValidationResult();

        if (object.getName() == null || object.getName().isEmpty()) {
            validationResult.add(CustomError.of("invalid.name", "Name is required"));
        }
        if (object.getLastName() == null || object.getLastName().isEmpty()) {
            validationResult.add(CustomError.of("invalid.lastName", "Last name is required"));
        }
        if (object.getMobileNumber() == null || object.getMobileNumber().isEmpty()) {
            validationResult.add(CustomError.of("invalid.mobileNumber", "Mobile number is required"));
        } else if (!mobileNumberRegex.matcher(object.getMobileNumber()).matches()) {
            validationResult.add(CustomError.of("invalid.mobileNumber", "Mobile number is invalid"));
        }
        if (object.getEmail() == null || object.getEmail().isEmpty()) {
            validationResult.add(CustomError.of("invalid.email", "Email is required"));
        } else if (!emailRegex.matcher(object.getEmail()).matches()) {
            validationResult.add(CustomError.of("invalid.email", "Email is invalid"));
        }
        return validationResult;
    }

    public static CreateAuthorValidator getInstance() {
        return INSTANCE;
    }
}
