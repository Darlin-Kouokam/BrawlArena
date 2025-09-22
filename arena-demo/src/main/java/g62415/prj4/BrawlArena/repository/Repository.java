package g62415.prj4.BrawlArena.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<K, T> extends Dao<K, T>, AutoCloseable {
    Optional<T> findById(K key);
    List<T> findAll();
    K save(T item);
    void deleteById(K key);
    void close();
}