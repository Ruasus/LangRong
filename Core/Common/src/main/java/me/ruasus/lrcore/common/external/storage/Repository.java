package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Provides typed access to values stored in a schema.
 *
 * <p>Repository operations are synchronous and may perform blocking I/O. Callers must execute them off the platform main thread.</p>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Repository<K, V> {
  Optional<V> find(K key);

  List<V> findAll();

  boolean insertIfAbsent(V value);

  void upsert(V value);

  boolean update(K key, Predicate<V> condition, UnaryOperator<V> updater);

  void delete(K key);
}