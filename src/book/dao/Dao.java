package book.dao;

import java.util.List;
import java.util.Optional;

public interface Dao <K,T> {

    T save(T entity);

    int update(T entity);

    boolean delete(K id);

    List<T> find(String name);

    Optional<T> findById(K id);
}
