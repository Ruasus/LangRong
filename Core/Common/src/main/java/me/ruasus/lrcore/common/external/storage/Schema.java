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
  String name();

  List<Column> columns();

  List<String> keyColumns();

  Key encodeKey(K key);

  Map<String, Object> encode(V value);

  V decode(Map<String, Object> row);

  record Column(String name, Class<?> type) {}

  record Key(List<Object> values) {
    public Key {
      values = List.copyOf(values);
    }
  }
}
