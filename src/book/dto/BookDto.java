package book.dto;

import lombok.*;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {
    Integer id;
    String name;
    Integer year;
    String genre;
    Integer authorId;
}
