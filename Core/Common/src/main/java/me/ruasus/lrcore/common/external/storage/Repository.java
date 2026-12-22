package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Provides typed access to values stored in a schema.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Repository<K, V> {
  /**
   * Finds a value by its key.
   *
   * @param key the key to find
   * @return the matching value, or empty if none exists
   */
  Optional<V> find(K key);

  /**
   * Finds all values in the repository.
   *
   * @return all repository values
   */
  List<V> findAll();

  /**
   * Inserts a value only if no value with the same key exists.
   *
   * @param value the value to insert
   * @return true if the value was inserted
   */
  boolean insertIfAbsent(V value);

  /**
   * Inserts or replaces a value with the same key.
   *
   * @param value the value to store
   */
  void upsert(V value);

  /**
   * Atomically checks a value against a condition and updates it.
   * The condition check and write must occur as one atomic operation.
   * The updater must not change the value's key or produce side effects.
   *
   * @param key the key of the value to update
   * @param condition the condition that must match
   * @param updater the update to apply
   * @return true if a value matched and was updated
   */
  boolean update(K key, Predicate<? super V> condition, UnaryOperator<V> updater);

  /**
   * Deletes a value by its key.
   *
   * @param key the key to delete
   * @return true if a value was deleted
   */
  boolean delete(K key);
}
