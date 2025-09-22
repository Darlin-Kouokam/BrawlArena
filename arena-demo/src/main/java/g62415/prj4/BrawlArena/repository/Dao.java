package g62415.prj4.BrawlArena.repository;

import java.util.List;
import java.util.Optional;

public interface Dao<K, T> {

    Optional<T> findById(K id);

    List<T> findAll();

    K save(T item);

    void deleteById(K id);
}