package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Map;

/**
 * Defines the structure and value mapping of a repository.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Schema<K, V> {
  /**
   * Gets the schema name.
   *
   * @return the schema name
   */
  String name();

  /**
   * Gets the column names and their Java types.
   *
   * @return the schema columns
   */
  Map<String, Class<?>> columns();

  /**
   * Gets the columns that identify a repository key.
   *
   * @return the key column names
   */
  List<String> keyColumns();

  /**
   * Encodes a key into its column values.
   *
   * @param key the key to encode
   * @return the encoded key values
   */
  Map<String, Object> encodeKey(K key);

  /**
   * Encodes a value into its column values.
   *
   * @param value the value to encode
   * @return the encoded value
   */
  Map<String, Object> encode(V value);

  /**
   * Decodes column values into a repository value.
   *
   * @param row the column values
   * @return the decoded value
   */
  V decode(Map<String, Object> row);
}
