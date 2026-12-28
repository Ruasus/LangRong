package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Map;

/**
 * Defines the structure and value mapping of a repository.
 *
 * <p>The values returned by {@link #name()}, {@link #columns()}, and {@link #keyColumns()} must remain stable after registration.
 * Schema implementations should expose immutable metadata.</p>
 *
 * <p>Supported column types are {@link String}, {@link java.util.UUID}, {@link Integer}, {@link Long}, and {@link Boolean}.</p>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Schema<K, V> {
  String name();

  List<Column> columns();

  /**
   * Gets primary-key column names in the same order used by {@link #encodeKey(Object)}.
   *
   * @return the ordered primary-key column names
   */
  List<String> keyColumns();

  /**
   * Encodes a key into values ordered exactly like {@link #keyColumns()}.
   *
   * @param key the repository key
   * @return the ordered, non-null primary-key values
   */
  Key encodeKey(K key);

  Map<String, Object> encode(V value);

  V decode(Map<String, Object> row);

  record Column(String name, Class<?> type) {}

  /**
   * Holds primary-key values in the order declared by the schema.
   *
   * @param values the ordered, non-null primary-key values
   */
  record Key(List<Object> values) {
    public Key {
      values = List.copyOf(values);
    }
  }
}
