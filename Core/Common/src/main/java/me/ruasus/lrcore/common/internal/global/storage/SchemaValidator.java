package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import me.ruasus.lrcore.common.external.storage.Schema;

public final class SchemaValidator {
  private static final Set<Class<?>> TYPES = Set.of(String.class, UUID.class, Integer.class, Long.class, Boolean.class);

  private SchemaValidator() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void validate(final Schema<?, ?> schema) {
    if (schema == null || schema.name() == null || schema.name().isBlank())
      throw new IllegalArgumentException("Schema name cannot be blank.");

    final List<Schema.Column> columns = schema.columns();
    if (columns == null || columns.isEmpty())
      throw new IllegalArgumentException("Schema must define columns: " + schema.name());

    final Set<String> names = new HashSet<>();
    for (final Schema.Column column : columns) {
      if (column == null || column.name() == null || column.name().isBlank() || !names.add(column.name()))
        throw new IllegalArgumentException("Invalid or duplicate column in schema: " + schema.name());
      if (column.type() == null || !TYPES.contains(column.type()))
        throw new IllegalArgumentException("Unsupported column type in schema " + schema.name() + ": " + column.type());
    }

    final List<String> keys = schema.keyColumns();
    if (keys == null || keys.isEmpty() || new HashSet<>(keys).size() != keys.size() || !names.containsAll(keys))
      throw new IllegalArgumentException("Invalid primary key in schema: " + schema.name());
  }

  public static Map<String, Object> validateValues(final Schema<?, ?> schema, final Map<String, Object> values) {
    if (values == null || values.size() != schema.columns().size())
      throw new IllegalArgumentException("Encoded values do not match schema: " + schema.name());

    for (final Schema.Column column : schema.columns()) {
      if (!values.containsKey(column.name()))
        throw new IllegalArgumentException("Missing encoded column in schema " + schema.name() + ": " + column.name());
      final Object value = values.get(column.name());
      if (value != null && !column.type().isInstance(value))
        throw new IllegalArgumentException("Invalid value type for column " + column.name() + " in schema " + schema.name());
    }
    for (final String key : schema.keyColumns())
      if (values.get(key) == null)
        throw new IllegalArgumentException("Primary key values cannot be null: " + schema.name());
    return values;
  }

  public static Schema.Key validateKey(final Schema<?, ?> schema, final Schema.Key key) {
    if (key == null || key.values().size() != schema.keyColumns().size())
      throw new IllegalArgumentException("Key does not match schema: " + schema.name());

    final Map<String, Schema.Column> columns = new HashMap<>();
    schema.columns().forEach(column -> columns.put(column.name(), column));
    for (int i = 0; i < schema.keyColumns().size(); i++) {
      final Object value = key.values().get(i);
      final Schema.Column column = columns.get(schema.keyColumns().get(i));
      if (value == null || !column.type().isInstance(value))
        throw new IllegalArgumentException("Invalid key value for column " + column.name() + " in schema " + schema.name());
    }
    return key;
  }
}