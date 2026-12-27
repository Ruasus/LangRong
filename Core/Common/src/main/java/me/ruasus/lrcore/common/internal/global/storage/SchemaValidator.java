package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import me.ruasus.lrcore.common.external.storage.Schema;

public final class SchemaValidator {
  private static final Set<Class<?>> TYPES = Set.of(String.class, UUID.class, Integer.class, Long.class, Boolean.class);

  private SchemaValidator() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void validate(final Schema<?, ?> schema) {
    if (schema.name() == null || schema.name().isBlank())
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
}