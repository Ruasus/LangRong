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

  /**
   * Updates a value only while the condition holds.
   *
   * <p>The condition and updater may be invoked multiple times by concurrent SQL backends. They must be side-effect-free, and the updater must not change primary key values.</p>
   *
   * @param key the primary key
   * @param condition the condition that must hold for the current value
   * @param updater the function producing the updated value
   * @return true if the value was updated or already matched the updater result
   */
  boolean update(K key, Predicate<V> condition, UnaryOperator<V> updater);

  void delete(K key);
}