package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Provides typed access to values stored in a schema.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Repository<K, V> {
  default <T> T use(final Function<Repository<K, V>, T> action) {
    return action.apply(this);
  }

  default Optional<V> find(final K key) {
    return use(repository -> repository.find(key));
  }

  default List<V> findAll() {
    return use(Repository::findAll);
  }

  default boolean insertIfAbsent(final V value) {
    return use(repository -> repository.insertIfAbsent(value));
  }

  default void upsert(final V value) {
    use(repository -> {
      repository.upsert(value);
      return null;
    });
  }

  default boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    return use(repository -> repository.update(key, condition, updater));
  }

  default void delete(final K key) {
    use(repository -> {
      repository.delete(key);
      return null;
    });
  }
}