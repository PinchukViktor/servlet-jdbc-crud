package book.mapper;

public interface Mapper<F, T> {
    T mapFrom(F object);
    F mapToDto(T object);
}
