package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.UUID;

public interface Dialect {
  String quote(String identifier);

  String getType(Class<?> type);

  /**
   * Identifies supported Java types for SQL columns.
   */
  enum Type {
    STRING,
    UUID,
    INTEGER,
    LONG,
    BOOLEAN;

    public static Type from(final Class<?> type) {
      if (type == String.class)
        return STRING;
      if (type == UUID.class)
        return UUID;
      if (type == Integer.class)
        return INTEGER;
      if (type == Long.class)
        return LONG;
      if (type == Boolean.class)
        return BOOLEAN;
      throw new IllegalArgumentException("Unsupported SQL type: " + type);
    }
  }
}
