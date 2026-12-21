package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Map;

/**
 * Describes a backend-independent domain schema.
 *
 * @param name the table, collection, or section name
 * @param keyName the primary key field name
 * @param keyType the primary key type
 * @param fields the value fields
 * @param codec the codec between domain objects and data rows
 */
public record Schema<K, V>(String name, String keyName, Class<K> keyType, List<Field> fields, Codec<V> codec) {
  public Schema {
    fields = List.copyOf(fields);
  }

  /**
   * Converts between domain objects and backend-independent data rows.
   *
   * @param <V> the domain object type
   */
  public interface Codec<V> {
    /**
     * Decodes a data row into a domain object.
     *
     * @param row the data row
     * @return the decoded domain object
     */
    V decode(Map<String, Object> row);

    /**
     * Encodes a domain object into a data row.
     *
     * @param value the domain object
     * @return the encoded data row
     */
    Map<String, Object> encode(V value);
  }

  /**
   * Defines a scalar value type that each backend maps to its native type.
   */
  public enum Type {
    BOOLEAN,
    INT,
    LONG,
    STRING,
    UUID
  }

  /**
   * Describes a value field in the schema.
   *
   * @param name the field name
   * @param type the scalar field type
   */
  public record Field(String name, Type type) {}
}
