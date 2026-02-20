package validator;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ValidationResult {
    List<CustomError> customErrors = new ArrayList<>();

    public void add(CustomError customError) {
        this.customErrors.add(customError);
    }

    public boolean isValid() {
        return customErrors.isEmpty();
    }
}
