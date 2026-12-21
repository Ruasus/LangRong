package me.ruasus.lrcore.common.external.storage;

import java.util.Map;
import java.util.Optional;

public interface Repository<K, V> {
  /**
   * Deletes a record by its key.
   *
   * @param key the record key
   * @return {@code true} if a record was deleted
   */
  boolean delete(K key);

  /**
   * Finds a record by its key.
   *
   * @param key the record key
   * @return the record, or {@link Optional#empty()} if it does not exist
   */
  Optional<V> find(K key);

  /**
   * Finds all records.
   *
   * @return a map containing all records, keyed by their keys
   */
  Map<K, V> findAll();

  /**
   * Saves a record, inserting or replacing the existing record.
   *
   * @param key the record key
   * @param value the record value
   */
  void save(K key, V value);

  /**
   * Saves a record only if its key does not already exist.
   *
   * @param key the record key
   * @param value the record value
   * @return {@code true} if the record was inserted
   */
  boolean saveIfAbsent(K key, V value);
}
