package exception;

import validator.CustomError;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<CustomError> customErrors;

    public ValidationException(List<CustomError> customErrors){
        this.customErrors = customErrors;
    }
}
