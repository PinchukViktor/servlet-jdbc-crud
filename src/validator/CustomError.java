package validator;

import lombok.Value;

@Value(staticConstructor = "of")
public class CustomError {
    String code;
    String message;
}
