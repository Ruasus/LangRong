package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Map;

public record Schema<K, V>(String name, String keyName, Class<K> keyType, List<Field> fields, Codec<V> codec) {
  public Schema {
    fields = List.copyOf(fields);
  }

  public interface Codec<V> {
    V decode(Map<String, Object> row);

    Map<String, Object> encode(V value);
  }

  public enum Type {
    BOOLEAN,
    INT,
    LONG,
    STRING,
    UUID
  }

  public record Field(String name, Type type) {
  }
}
