package author.dto;

import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorDto {
    Integer id;
    String name;
    String lastName;
    String mobileNumber;
    String email;
}
